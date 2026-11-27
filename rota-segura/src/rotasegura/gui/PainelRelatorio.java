package rotasegura.gui;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.servico.LocadoraService;

/** Relatório de fechamento: faturamento por categoria e situação da frota. */
public class PainelRelatorio extends JPanel {
    private final LocadoraService service;
    private final JTextArea area = new JTextArea();

    public PainelRelatorio(LocadoraService service) {
        super(new BorderLayout());
        this.service = service;
        setBorder(new EmptyBorder(10, 10, 10, 10));
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(area), BorderLayout.CENTER);
        recarregar();
    }

    public void recarregar() {
        try {
            area.setText(service.gerarRelatorio().gerarDocumento());
        } catch (RotaSeguraException e) {
            Mensagens.erro(this, e);
        }
    }
}
