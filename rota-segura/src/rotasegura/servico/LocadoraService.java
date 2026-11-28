package rotasegura.servico;

import java.time.LocalDate;
import java.util.List;

import rotasegura.dao.Banco;
import rotasegura.dao.UnidadeDeTrabalho;
import rotasegura.excecoes.*;
import rotasegura.modelo.*;
import rotasegura.relatorio.RelatorioFechamento;
import rotasegura.util.Validacao;

/**
 * Camada de regras de negócio. A interface gráfica só fala com esta classe; o acesso a dados é feito pelos DAOs,
 * sempre dentro de {@link Banco#transacao}: cada operação é "tudo ou nada".
 */
public class LocadoraService {
    private final Banco banco;

    public LocadoraService(Banco banco) { this.banco = banco; }

    // ---------- clientes ----------
    public Cliente cadastrarCliente(String cpf, String nome, String telefone, String email) throws RotaSeguraException {
        Cliente c = new Cliente(cpf, nome, telefone, email);
        return banco.transacao(dao -> {
            if (dao.clientes().buscarPorId(c.getCpf()).isPresent())
                throw new DadosInvalidosException("Já existe cliente com o CPF " + c.getCpfFormatado() + ".");
            dao.clientes().inserir(c);
            return c;
        });
    }

    public Cliente atualizarCliente(String cpf, String nome, String telefone, String email) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Cliente c = obterCliente(dao, cpf);
            c.setNome(nome);
            c.setTelefone(telefone);
            c.setEmail(email);
            dao.clientes().atualizar(c);
            return c;
        });
    }

    public void removerCliente(String cpf) throws RotaSeguraException {
        banco.transacao(dao -> {
            Cliente c = obterCliente(dao, cpf);
            if (dao.locacoes().existePorCliente(c.getCpf()))
                throw new DadosInvalidosException("O cliente " + c.getNome() + " possui locações no histórico e não pode ser excluído.");
            dao.clientes().remover(c.getCpf());
            return null;
        });
    }

    public List<Cliente> listarClientes() throws RotaSeguraException {
        return banco.transacao(dao -> dao.clientes().listar());
    }

    // ---------- veículos ----------
    public Veiculo cadastrarVeiculo(String categoria, String placa, String modelo, int ano, double km)
            throws RotaSeguraException {
        Veiculo v = Veiculo.criar(categoria, placa, modelo, ano, km);
        return banco.transacao(dao -> {
            if (dao.veiculos().buscarPorId(v.getPlaca()).isPresent())
                throw new DadosInvalidosException("Já existe veículo com a placa " + v.getPlaca() + ".");
            dao.veiculos().inserir(v);
            return v;
        });
    }

    public Veiculo atualizarVeiculo(String placa, String modelo, int ano) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Veiculo v = obterVeiculo(dao, placa);
            v.setModelo(modelo);
            v.setAno(ano);
            dao.veiculos().atualizar(v);
            return v;
        });
    }

    public void removerVeiculo(String placa) throws RotaSeguraException {
        banco.transacao(dao -> {
            Veiculo v = obterVeiculo(dao, placa);
            if (dao.locacoes().existePorVeiculo(v.getPlaca()))
                throw new DadosInvalidosException("O veículo " + v.getPlaca() + " possui locações no histórico e não pode ser excluído.");
            dao.veiculos().remover(v.getPlaca());
            return null;
        });
    }

    /** Retorna o custo da manutenção (polimórfico, depende da categoria). */
    public double enviarParaManutencao(String placa) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Veiculo v = obterVeiculo(dao, placa);
            v.enviarParaManutencao();
            dao.veiculos().atualizar(v);
            return v.getCustoManutencao();
        });
    }

    public void concluirManutencao(String placa) throws RotaSeguraException {
        banco.transacao(dao -> {
            Veiculo v = obterVeiculo(dao, placa);
            v.concluirManutencao();
            dao.veiculos().atualizar(v);
            return null;
        });
    }

    public List<Veiculo> listarVeiculos() throws RotaSeguraException {
        return banco.transacao(dao -> dao.veiculos().listar());
    }

    public List<Veiculo> listarVeiculosDisponiveis() throws RotaSeguraException {
        return banco.transacao(dao -> dao.veiculos().listarPorStatus(StatusVeiculo.DISPONIVEL));
    }

    // ---------- locações ----------
    /** Grava o contrato E muda o veículo para ALUGADO na mesma transação. */
    public Locacao abrirLocacao(String cpf, String placa, LocalDate inicio, LocalDate fim) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Cliente c = obterCliente(dao, cpf);
            Veiculo v = obterVeiculo(dao, placa);
            Locacao l = Locacao.abrir(c, v, inicio, fim); // v passa a ALUGADO (ou lança exceção)
            dao.locacoes().inserir(l);
            dao.veiculos().atualizar(v);
            return l;
        });
    }

    /** Altera a devolução prevista de um contrato em aberto (recalcula diárias e seguro). */
    public Locacao alterarPrevisaoDevolucao(int idContrato, LocalDate novoFim) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Locacao l = obterLocacao(dao, idContrato);
            l.alterarFimPrevisto(novoFim);
            dao.locacoes().atualizar(l);
            return l;
        });
    }

    /** Cancela um contrato em aberto: remove o registro e libera o veículo, na mesma transação. */
    public void cancelarLocacao(int idContrato) throws RotaSeguraException {
        banco.transacao(dao -> {
            Locacao l = obterLocacao(dao, idContrato);
            l.cancelar();
            dao.locacoes().remover(l.getId());
            dao.veiculos().atualizar(l.getVeiculo());
            return null;
        });
    }

    /** Mostra quanto ficaria o fechamento (sem gravar nada). Usado pela tela de devolução. */
    public Locacao.Resumo simularDevolucao(int idContrato, LocalDate dataDevolucao, double kmChegada)
            throws RotaSeguraException {
        return banco.transacao(dao -> obterLocacao(dao, idContrato).simularEncerramento(dataDevolucao, kmChegada));
    }

    /** Encerra o contrato E devolve o veículo (DISPONIVEL, nova km) na mesma transação. */
    public Locacao devolver(int idContrato, LocalDate dataDevolucao, double kmChegada) throws RotaSeguraException {
        return banco.transacao(dao -> {
            Locacao l = obterLocacao(dao, idContrato);
            l.encerrar(dataDevolucao, kmChegada);
            dao.locacoes().atualizar(l);
            dao.veiculos().atualizar(l.getVeiculo());
            return l;
        });
    }

    public List<Locacao> listarLocacoes() throws RotaSeguraException {
        return banco.transacao(dao -> dao.locacoes().listar());
    }

    public RelatorioFechamento gerarRelatorio() throws RotaSeguraException {
        return banco.transacao(dao -> new RelatorioFechamento(dao.locacoes().listar(), dao.veiculos().listar()));
    }

    // ---------- auxiliares ----------
    private static Cliente obterCliente(UnidadeDeTrabalho dao, String cpf) throws RotaSeguraException {
        String chave = Validacao.cpf(cpf);
        return dao.clientes().buscarPorId(chave).orElseThrow(() -> new EntidadeNaoEncontradaException("Cliente", chave));
    }

    private static Veiculo obterVeiculo(UnidadeDeTrabalho dao, String placa) throws RotaSeguraException {
        String chave = Validacao.placa(placa);
        return dao.veiculos().buscarPorId(chave).orElseThrow(() -> new EntidadeNaoEncontradaException("Veículo", chave));
    }

    private static Locacao obterLocacao(UnidadeDeTrabalho dao, int id) throws RotaSeguraException {
        return dao.locacoes().buscarPorId(id).orElseThrow(() -> new EntidadeNaoEncontradaException("Contrato", id));
    }
}
