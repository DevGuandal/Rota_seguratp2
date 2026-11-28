package rotasegura.gui;

import java.awt.BorderLayout;
import java.awt.Window;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import rotasegura.excecoes.RotaSeguraException;

/** Base das telas de listagem: barra de botões + tabela. As subclasses dizem quais dados e quais colunas. */
public abstract class PainelBase<T> extends JPanel {
    /** Ação que pode ser recusada pela regra de negócio. */
    protected interface Acao {
        void executar() throws RotaSeguraException;
    }

    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JToolBar barra = new JToolBar();
    private List<T> itens = List.of();

    protected PainelBase(String... colunas) {
        super(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int linha, int coluna) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setRowHeight(26);
        tabela.setFillsViewportHeight(true);
        barra.setFloatable(false);
        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    /** Busca os dados na camada de serviço. */
    protected abstract List<T> carregar() throws RotaSeguraException;

    /** Valores de uma linha da tabela, na ordem das colunas. */
    protected abstract Object[] linha(T item);

    public void recarregar() {
        try {
            itens = carregar();
            modelo.setRowCount(0);
            for (T item : itens) modelo.addRow(linha(item));
        } catch (RotaSeguraException e) {
            Mensagens.erro(this, e);
        }
    }

    /** Item selecionado; se não houver, avisa o usuário e devolve null. */
    protected T selecionado() {
        int i = tabela.getSelectedRow();
        if (i < 0) Mensagens.aviso(this, "Selecione um item na tabela.");
        return i < 0 ? null : itens.get(i);
    }

    /** Executa a ação, mostra o erro (se houver) e atualiza a tabela. */
    protected void executar(Acao acao) {
        try {
            acao.executar();
        } catch (RotaSeguraException e) {
            Mensagens.erro(this, e);
        }
        recarregar();
    }

    protected void largura(int coluna, int pixels) {
        tabela.getColumnModel().getColumn(coluna).setPreferredWidth(pixels);
    }

    protected void botao(String texto, Runnable acao) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> acao.run());
        barra.add(b);
        barra.addSeparator();
    }

    protected Window janela() { return SwingUtilities.getWindowAncestor(this); }
}
