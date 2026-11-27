package rotasegura.gui;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import rotasegura.excecoes.RotaSeguraException;

/**
 * Base dos formulários modais. O conteúdo é um JPanel ({@link #getRaiz()}); o JDialog só é criado em
 * {@link #exibir()}. Ao clicar no botão principal chama {@link #confirmar()}; se a regra de negócio rejeitar
 * os dados, mostra a mensagem e mantém o formulário aberto para correção.
 */
public abstract class DialogoForm {
    private final Window pai;
    private final String titulo;
    private final JPanel raiz = new JPanel(new BorderLayout());
    private final JPanel campos = new JPanel(new GridBagLayout());
    private JDialog janela;
    private int linha = 0;
    protected final JButton ok;

    protected DialogoForm(Window pai, String titulo, String textoOk) {
        this.pai = pai;
        this.titulo = titulo;
        campos.setBorder(new EmptyBorder(14, 14, 6, 14));
        ok = new JButton(textoOk);
        JButton cancelar = new JButton("Cancelar");
        ok.addActionListener(e -> tentarConfirmar());
        cancelar.addActionListener(e -> fechar());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        botoes.add(ok);
        botoes.add(cancelar);
        raiz.add(campos, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);
    }

    /** Executa a ação do formulário; retorne true para fechar a janela. Lance RotaSeguraException para recusar. */
    protected abstract boolean confirmar() throws RotaSeguraException;

    private void tentarConfirmar() {
        try {
            if (confirmar()) fechar();
        } catch (RotaSeguraException e) {
            Mensagens.erro(raiz, e);
        }
    }

    protected void fechar() {
        if (janela != null) janela.dispose();
    }

    protected void adicionar(String rotulo, Component componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = linha++;
        g.insets = new Insets(4, 4, 4, 4);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        campos.add(new JLabel(rotulo), g);
        g.gridx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        campos.add(componente, g);
    }

    protected void adicionarLinha(Component componente) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = linha++;
        g.gridx = 0;
        g.gridwidth = 2;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);
        campos.add(componente, g);
    }

    /** Conteúdo do formulário (útil para testes e para embutir em outras janelas). */
    public JPanel getRaiz() { return raiz; }

    public void exibir() {
        janela = new JDialog(pai, titulo, Dialog.ModalityType.APPLICATION_MODAL);
        janela.setContentPane(raiz);
        janela.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        janela.getRootPane().setDefaultButton(ok);
        janela.getRootPane().registerKeyboardAction(e -> fechar(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        janela.pack();
        janela.setLocationRelativeTo(pai);
        janela.setVisible(true);
    }
}
