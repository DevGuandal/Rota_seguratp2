package rotasegura.gui;

import java.util.List;

import javax.swing.JOptionPane;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Locacao;
import rotasegura.servico.LocadoraService;

public class PainelLocacoes extends PainelBase<Locacao> {
    private final LocadoraService service;

    public PainelLocacoes(LocadoraService service) {
        super("Nº", "Cliente", "Veículo", "Retirada", "Prev. devolução", "Devolvido em", "Valor", "Situação");
        this.service = service;
        largura(0, 40);
        largura(2, 260);
        botao("Nova locação", this::nova);
        botao("Devolução / fechar contrato", this::devolver);
        botao("Alterar devolução prevista", this::alterarPrevisao);
        botao("Cancelar contrato", () -> {
            Locacao l = selecionado();
            if (l != null && Mensagens.confirmar(this, "Cancelar o contrato nº " + l.getId() + "? O veículo será liberado."))
                executar(() -> service.cancelarLocacao(l.getId()));
        });
        botao("Ver contrato", () -> {
            Locacao l = selecionado();
            if (l != null) Mensagens.documento(this, "Contrato nº " + l.getId(), l);
        });
        recarregar();
    }

    private void nova() {
        executar(() -> {
            var dialogo = new DialogoNovaLocacao(janela(), service, service.listarClientes(), service.listarVeiculosDisponiveis());
            dialogo.exibir();
            if (dialogo.getContrato() != null)
                Mensagens.documento(this, "Contrato nº " + dialogo.getContrato().getId(), dialogo.getContrato());
        });
    }

    private void devolver() {
        Locacao l = selecionado();
        if (l == null) return;
        if (l.isFinalizada()) {
            Mensagens.aviso(this, "O contrato nº " + l.getId() + " já foi encerrado.");
            return;
        }
        var dialogo = new DialogoDevolucao(janela(), service, l);
        dialogo.exibir();
        recarregar();
        if (dialogo.getResultado() != null)
            Mensagens.documento(this, "Comprovante - contrato nº " + l.getId(), dialogo.getResultado());
    }

    private void alterarPrevisao() {
        Locacao l = selecionado();
        if (l == null) return;
        String texto = (String) JOptionPane.showInputDialog(this, "Nova devolução prevista (dd/mm/aaaa):",
                "Contrato nº " + l.getId(), JOptionPane.QUESTION_MESSAGE, null, null, Formatos.data(l.getFimPrevisto()));
        if (texto != null)
            executar(() -> service.alterarPrevisaoDevolucao(l.getId(), Formatos.lerData(texto, "Data de devolução prevista")));
    }

    @Override protected List<Locacao> carregar() throws RotaSeguraException { return service.listarLocacoes(); }

    @Override protected Object[] linha(Locacao l) {
        return new Object[] { l.getId(), l.getCliente().getNome(),
                l.getVeiculo().getPlaca() + " - " + l.getVeiculo().getModelo(),
                Formatos.data(l.getInicio()), Formatos.data(l.getFimPrevisto()), Formatos.data(l.getDevolucao()),
                Formatos.moeda(l.getValorTotal()), l.getStatus() };
    }
}
