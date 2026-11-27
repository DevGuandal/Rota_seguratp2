package rotasegura.gui;

import java.awt.Window;

import javax.swing.JComboBox;
import javax.swing.JTextField;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Veiculo;
import rotasegura.servico.LocadoraService;

/** Cadastro ou edição de veículo. Placa e categoria só podem ser definidas no cadastro. */
public class DialogoVeiculo extends DialogoForm {
    private final LocadoraService service;
    private final Veiculo existente;
    private final JComboBox<String> categoria = new JComboBox<>(new String[] { "POPULAR", "SEDAN", "SUV" });
    private final JTextField placa = new JTextField(12);
    private final JTextField modelo = new JTextField(20);
    private final JTextField ano = new JTextField(6);
    private final JTextField km = new JTextField(10);

    public DialogoVeiculo(Window pai, LocadoraService service, Veiculo existente) {
        super(pai, existente == null ? "Novo veículo" : "Editar veículo", "Salvar");
        this.service = service;
        this.existente = existente;
        adicionar("Categoria:", categoria);
        adicionar("Placa:", placa);
        adicionar("Modelo:", modelo);
        adicionar("Ano:", ano);
        adicionar("Quilometragem:", km);
        if (existente != null) {
            categoria.setSelectedItem(existente.getCategoria());
            categoria.setEnabled(false);
            placa.setText(existente.getPlaca());
            placa.setEditable(false);
            modelo.setText(existente.getModelo());
            ano.setText(String.valueOf(existente.getAno()));
            km.setText(String.valueOf((long) existente.getQuilometragem()));
            km.setEditable(false); // a km só muda na devolução
        }
    }

    @Override
    protected boolean confirmar() throws RotaSeguraException {
        int anoLido = Formatos.lerInteiro(ano.getText(), "Ano");
        if (existente == null) {
            service.cadastrarVeiculo((String) categoria.getSelectedItem(), placa.getText(), modelo.getText(), anoLido,
                    Formatos.lerNumero(km.getText(), "Quilometragem"));
        } else {
            service.atualizarVeiculo(existente.getPlaca(), modelo.getText(), anoLido);
        }
        return true;
    }
}
