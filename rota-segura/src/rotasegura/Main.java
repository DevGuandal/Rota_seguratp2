package rotasegura;

import java.nio.file.Path;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import rotasegura.dao.jdbc.BancoJdbc;
import rotasegura.dao.jdbc.EsquemaBanco;
import rotasegura.excecoes.PersistenciaException;
import rotasegura.gui.JanelaPrincipal;
import rotasegura.gui.Mensagens;
import rotasegura.servico.LocadoraService;

/** Ponto de entrada: prepara o banco (SQLite em dados/rotasegura.db) e abre a interface gráfica. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        // Qualquer erro inesperado na interface vira uma mensagem, em vez de fechar o programa.
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            e.printStackTrace();
            SwingUtilities.invokeLater(() -> Mensagens.erro(null, e));
        });
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) {
            // mantém o visual padrão do Swing
        }
        try {
            BancoJdbc banco = new BancoJdbc(Path.of(args.length > 0 ? args[0] : "dados/rotasegura.db"));
            EsquemaBanco.inicializar(banco);
            LocadoraService service = new LocadoraService(banco);
            SwingUtilities.invokeLater(() -> new JanelaPrincipal(service).setVisible(true));
        } catch (PersistenciaException e) {
            System.err.println("ERRO: " + e.getMessage());
            JOptionPane.showMessageDialog(null, e.getMessage(), "Não foi possível iniciar", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
