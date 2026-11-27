package rotasegura.modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import rotasegura.excecoes.DadosInvalidosException;
import rotasegura.excecoes.PeriodoInvalidoException;
import rotasegura.excecoes.RotaSeguraException;
import rotasegura.relatorio.Imprimivel;

/**
 * Contrato de locação. Também é um documento imprimível (contrato / comprovante).
 * Toda a regra de cálculo fica aqui e na hierarquia de Veiculo: a GUI apenas exibe os resultados.
 */
public class Locacao implements Imprimivel {
    public enum Status { ABERTA, FINALIZADA }

    /** Valores de um encerramento (simulado ou efetivo). Total = diárias + seguro + multa. */
    public record Resumo(int diasPrevistos, int diasAtraso, double diarias, double seguro, double multa) {
        public double total() { return diarias + seguro + multa; }
    }

    private static final Locale BR = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id; // 0 = ainda não gravado; o banco gera o número do contrato
    private final Cliente cliente;
    private final Veiculo veiculo;
    private final LocalDate inicio;
    private LocalDate fimPrevisto;
    private final double kmSaida;
    private LocalDate devolucao;
    private double kmChegada;
    private double valorDiarias;
    private double valorSeguro;
    private double valorMulta;
    private Status status = Status.ABERTA;

    private Locacao(int id, Cliente cliente, Veiculo veiculo, LocalDate inicio, LocalDate fimPrevisto, double kmSaida) {
        this.id = id;
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.inicio = inicio;
        this.fimPrevisto = fimPrevisto;
        this.kmSaida = kmSaida;
    }

    /** Abre um contrato: valida datas, reserva o veículo e calcula diárias e seguro (polimorfismo). */
    public static Locacao abrir(Cliente cliente, Veiculo veiculo, LocalDate inicio, LocalDate fimPrevisto)
            throws RotaSeguraException {
        if (cliente == null || veiculo == null) throw new DadosInvalidosException("Cliente e veículo são obrigatórios.");
        if (inicio == null || fimPrevisto == null) throw new PeriodoInvalidoException("Datas de início e fim são obrigatórias.");
        if (inicio.isBefore(LocalDate.now())) throw new PeriodoInvalidoException("A data de início não pode estar no passado.");
        if (!fimPrevisto.isAfter(inicio))
            throw new PeriodoInvalidoException("A devolução prevista deve ser posterior à data de início.");
        veiculo.alugar(); // lança VeiculoIndisponivelException se ocupado/em manutenção
        Locacao l = new Locacao(0, cliente, veiculo, inicio, fimPrevisto, veiculo.getQuilometragem());
        l.recalcularPrevisto();
        return l;
    }

    /** Reconstrói um contrato já existente (ex.: lido do banco). */
    public static Locacao restaurar(int id, Cliente cliente, Veiculo veiculo, LocalDate inicio, LocalDate fimPrevisto,
            LocalDate devolucao, double kmSaida, double kmChegada, double valorDiarias, double valorSeguro,
            double valorMulta, Status status) {
        Locacao l = new Locacao(id, cliente, veiculo, inicio, fimPrevisto, kmSaida);
        l.devolucao = devolucao;
        l.kmChegada = kmChegada;
        l.valorDiarias = valorDiarias;
        l.valorSeguro = valorSeguro;
        l.valorMulta = valorMulta;
        l.status = status;
        return l;
    }

    private void recalcularPrevisto() {
        int dias = (int) ChronoUnit.DAYS.between(inicio, fimPrevisto);
        valorDiarias = veiculo.calcularDiarias(dias);
        valorSeguro = veiculo.calcularSeguro(dias);
    }

    /** Usado pela camada de persistência quando o banco gera o número do contrato (uma única vez). */
    public void atribuirId(int novoId) {
        if (id != 0) throw new IllegalStateException("Contrato já possui número: " + id);
        id = novoId;
    }

    /** Edição de um contrato em aberto: nova data de devolução prevista (recalcula diárias e seguro). */
    public void alterarFimPrevisto(LocalDate novoFim) throws RotaSeguraException {
        if (status != Status.ABERTA) throw new DadosInvalidosException("Só é possível alterar contratos em aberto.");
        if (novoFim == null) throw new PeriodoInvalidoException("Informe a nova data de devolução prevista.");
        if (!novoFim.isAfter(inicio))
            throw new PeriodoInvalidoException("A devolução prevista deve ser posterior à data de início.");
        fimPrevisto = novoFim;
        recalcularPrevisto();
    }

    /** Cancela um contrato em aberto, devolvendo o veículo à frota sem alterar a quilometragem. */
    public void cancelar() throws RotaSeguraException {
        if (status != Status.ABERTA) throw new DadosInvalidosException("Só é possível cancelar contratos em aberto.");
        veiculo.devolver(veiculo.getQuilometragem());
    }

    /** Calcula (sem alterar nada) quanto custaria encerrar o contrato nesta data e com esta quilometragem. */
    public Resumo simularEncerramento(LocalDate dataDevolucao, double kmChegada) throws RotaSeguraException {
        if (status != Status.ABERTA) throw new DadosInvalidosException("A locação #" + id + " já foi encerrada.");
        if (dataDevolucao == null || dataDevolucao.isBefore(inicio))
            throw new PeriodoInvalidoException("A data de devolução não pode ser anterior ao início da locação.");
        if (Double.isNaN(kmChegada) || kmChegada < kmSaida)
            throw new DadosInvalidosException("Km de chegada não pode ser menor que o de saída (" + (long) kmSaida + ").");
        int previstos = (int) ChronoUnit.DAYS.between(inicio, fimPrevisto);
        int atraso = (int) Math.max(0, ChronoUnit.DAYS.between(fimPrevisto, dataDevolucao));
        return new Resumo(previstos, atraso, valorDiarias, valorSeguro, veiculo.calcularMultaAtraso(atraso));
    }

    /** Fecha o contrato: cobra multa se houve atraso e libera o veículo. */
    public void encerrar(LocalDate dataDevolucao, double kmChegada) throws RotaSeguraException {
        Resumo r = simularEncerramento(dataDevolucao, kmChegada);
        veiculo.devolver(kmChegada);
        this.valorMulta = r.multa();
        this.devolucao = dataDevolucao;
        this.kmChegada = kmChegada;
        this.status = Status.FINALIZADA;
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Veiculo getVeiculo() { return veiculo; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFimPrevisto() { return fimPrevisto; }
    public LocalDate getDevolucao() { return devolucao; }
    public double getKmSaida() { return kmSaida; }
    public double getKmChegada() { return kmChegada; }
    public double getValorDiarias() { return valorDiarias; }
    public double getValorSeguro() { return valorSeguro; }
    public double getValorMulta() { return valorMulta; }
    public Status getStatus() { return status; }
    public boolean isFinalizada() { return status == Status.FINALIZADA; }
    public double getValorTotal() { return valorDiarias + valorSeguro + valorMulta; }

    @Override
    public String gerarDocumento() {
        StringBuilder sb = new StringBuilder();
        sb.append("=============== ROTA SEGURA - ").append(isFinalizada() ? "COMPROVANTE DE LOCAÇÃO" : "CONTRATO DE LOCAÇÃO")
                .append(" ===============\n");
        sb.append(String.format("Contrato nº %d  |  Situação: %s%n", id, status));
        sb.append(String.format("Cliente : %s (CPF %s)%n", cliente.getNome(), cliente.getCpfFormatado()));
        sb.append(String.format("Veículo : %s %s - placa %s (%s)%n", veiculo.getCategoria(), veiculo.getModelo(),
                veiculo.getPlaca(), veiculo.getAno()));
        sb.append(String.format("Período : %s a %s (previsto)%n", inicio.format(FMT), fimPrevisto.format(FMT)));
        if (isFinalizada()) {
            sb.append(String.format(BR, "Devolução: %s | Km: %,.0f -> %,.0f%n", devolucao.format(FMT), kmSaida, kmChegada));
        }
        sb.append(String.format(BR, "  Diárias ........ R$ %,10.2f%n", valorDiarias));
        sb.append(String.format(BR, "  Seguro ......... R$ %,10.2f%n", valorSeguro));
        if (isFinalizada()) sb.append(String.format(BR, "  Multa atraso ... R$ %,10.2f%n", valorMulta));
        sb.append(String.format(BR, "  TOTAL%s R$ %,10.2f%n", isFinalizada() ? " .......... " : " (previsto) ", getValorTotal()));
        sb.append("==========================================================");
        return sb.toString();
    }
}
