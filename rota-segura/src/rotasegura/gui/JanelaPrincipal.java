package rotasegura.gui;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;

import rotasegura.servico.LocadoraService;

/** Janela principal: uma aba por área. Ao trocar de aba, os dados são recarregados do banco. */
public class JanelaPrincipal extends JFrame {
    private final PainelClientes clientes;
    private final PainelVeiculos veiculos;
    private final PainelLocacoes locacoes;
    private final PainelRelatorio relatorio;

    public JanelaPrincipal(LocadoraService service) {
        super("Rota Segura - Locadora de Veículos");
        clientes = new PainelClientes(service);
        veiculos = new PainelVeiculos(service);
        locacoes = new PainelLocacoes(service);
        relatorio = new PainelRelatorio(service);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Locações", locacoes);
        abas.addTab("Clientes", clientes);
        abas.addTab("Veículos", veiculos);
        abas.addTab("Relatório", relatorio);
        abas.addChangeListener(e -> {
            switch (abas.getSelectedIndex()) {
                case 0 -> locacoes.recarregar();
                case 1 -> clientes.recarregar();
                case 2 -> veiculos.recarregar();
                default -> relatorio.recarregar();
            }
        });
        setContentPane(abas);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 520));
        setSize(1100, 620);
        setLocationRelativeTo(null);
    }
}
