package rotasegura.gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Locacao;
import rotasegura.servico.LocadoraService;

/**
 * Fechamento do contrato. A cada alteração de data ou km o resumo é recalculado pelo serviço
 * (multa e seguro dependem da categoria do veículo: polimorfismo) e só então o botão de confirmar é liberado.
 */
public class DialogoDevolucao extends DialogoForm {
    private static final String[] ROTULOS = { "Dias contratados:", "Dias de atraso:", "Diárias:", "Seguro:",
            "Multa por atraso:", "TOTAL:" };

    private final LocadoraService service;
    private final Locacao contrato;
    private final JFormattedTextField data = Formatos.campoData(LocalDate.now());
    private final JTextField km = new JTextField(10);
    private final JLabel[] valores = new JLabel[ROTULOS.length];
    private final JLabel aviso = new JLabel(" ");
    private Locacao resultado;

    public DialogoDevolucao(Window pai, LocadoraService service, Locacao contrato) {
        super(pai, "Devolução - contrato nº " + contrato.getId(), "Confirmar devolução");
        this.service = service;
        this.contrato = contrato;

        adicionarLinha(new JLabel("<html><b>" + contrato.getCliente().getNome() + "</b><br>"
                + contrato.getVeiculo().getCategoria() + " " + contrato.getVeiculo().getModelo()
                + " (" + contrato.getVeiculo().getPlaca() + ")<br>Período previsto: "
                + Formatos.data(contrato.getInicio()) + " a " + Formatos.data(contrato.getFimPrevisto())
                + "<br>Km de saída: " + (long) contrato.getKmSaida() + "</html>"));
        adicionar("Data da devolução:", data);
        adicionar("Km de chegada:", km);
        km.setText(String.valueOf((long) contrato.getKmSaida()));

        JPanel resumo = new JPanel(new GridLayout(0, 2, 8, 4));
        resumo.setBorder(BorderFactory.createTitledBorder("Resumo do fechamento"));
        for (int i = 0; i < ROTULOS.length; i++) {
            valores[i] = new JLabel();
            resumo.add(new JLabel(ROTULOS[i]));
            resumo.add(valores[i]);
        }
        Font negrito = valores[5].getFont().deriveFont(Font.BOLD);
        valores[5].setFont(negrito);
        adicionarLinha(resumo);
        aviso.setForeground(new Color(0xB00020));
        adicionarLinha(aviso);

        DocumentListener ouvinte = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalcular(); }
            public void removeUpdate(DocumentEvent e) { recalcular(); }
            public void changedUpdate(DocumentEvent e) { recalcular(); }
        };
        data.getDocument().addDocumentListener(ouvinte);
        km.getDocument().addDocumentListener(ouvinte);
        recalcular();
    }

    private void recalcular() {
        try {
            Locacao.Resumo r = service.simularDevolucao(contrato.getId(),
                    Formatos.lerData(data.getText(), "Data de devolução"), Formatos.lerNumero(km.getText(), "Km de chegada"));
            String[] textos = { String.valueOf(r.diasPrevistos()), String.valueOf(r.diasAtraso()), Formatos.moeda(r.diarias()),
                    Formatos.moeda(r.seguro()), Formatos.moeda(r.multa()), Formatos.moeda(r.total()) };
            for (int i = 0; i < valores.length; i++) valores[i].setText(textos[i]);
            aviso.setText(" ");
            ok.setEnabled(true);
        } catch (RotaSeguraException e) {
            for (JLabel v : valores) v.setText("-");
            aviso.setText("<html>" + e.getMessage() + "</html>");
            ok.setEnabled(false);
        }
    }

    @Override
    protected boolean confirmar() throws RotaSeguraException {
        resultado = service.devolver(contrato.getId(), Formatos.lerData(data.getText(), "Data de devolução"),
                Formatos.lerNumero(km.getText(), "Km de chegada"));
        return true;
    }

    public Locacao getResultado() { return resultado; }
}
