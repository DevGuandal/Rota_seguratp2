package rotasegura.gui;

import java.awt.Component;
import java.awt.Font;
import java.awt.print.PrinterException;

import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import rotasegura.excecoes.*;
import rotasegura.relatorio.Imprimivel;

/** Caixas de diálogo padronizadas: toda falha vira uma mensagem clara, nunca um encerramento abrupto. */
public final class Mensagens {
    private Mensagens() { }

    public static void erro(Component pai, Throwable e) {
        String titulo;
        int tipo = JOptionPane.WARNING_MESSAGE;
        if (e instanceof DadosInvalidosException || e instanceof PeriodoInvalidoException) titulo = "Dados inválidos";
        else if (e instanceof VeiculoIndisponivelException) titulo = "Veículo indisponível";
        else if (e instanceof EntidadeNaoEncontradaException) titulo = "Não encontrado";
        else if (e instanceof PersistenciaException) { titulo = "Erro no banco de dados"; tipo = JOptionPane.ERROR_MESSAGE; }
        else { titulo = "Erro inesperado"; tipo = JOptionPane.ERROR_MESSAGE; }
        String texto = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        JOptionPane.showMessageDialog(pai, texto, titulo, tipo);
    }

    public static void aviso(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Atenção", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component pai, String texto) {
        JOptionPane.showMessageDialog(pai, texto, "Rota Segura", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmar(Component pai, String texto) {
        return JOptionPane.showConfirmDialog(pai, texto, "Confirmação", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /** Mostra um documento (contrato, comprovante) em fonte monoespaçada, com opção de imprimir. */
    public static void documento(Component pai, String titulo, Imprimivel doc) {
        JTextArea area = new JTextArea(doc.gerarDocumento(), 14, 62);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        Object[] opcoes = { "Imprimir", "Fechar" };
        int escolha = JOptionPane.showOptionDialog(pai, new JScrollPane(area), titulo, JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[1]);
        if (escolha == 0) {
            try {
                area.print();
            } catch (PrinterException e) {
                erro(pai, e);
            }
        }
    }
}
