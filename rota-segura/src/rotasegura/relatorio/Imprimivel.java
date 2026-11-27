package rotasegura.relatorio;

/** Qualquer documento do sistema (contrato, comprovante, relatório). Quem exibe não precisa saber o tipo concreto. */
public interface Imprimivel {
    String gerarDocumento();
}
