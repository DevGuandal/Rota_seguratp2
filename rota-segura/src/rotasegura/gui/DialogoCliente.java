package rotasegura.gui;

import java.awt.Window;

import javax.swing.JTextField;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Cliente;
import rotasegura.servico.LocadoraService;

/** Cadastro (existente == null) ou edição de cliente. O CPF não pode ser alterado na edição. */
public class DialogoCliente extends DialogoForm {
    private final LocadoraService service;
    private final Cliente existente;
    private final JTextField cpf = new JTextField(16);
    private final JTextField nome = new JTextField(24);
    private final JTextField telefone = new JTextField(16);
    private final JTextField email = new JTextField(24);

    public DialogoCliente(Window pai, LocadoraService service, Cliente existente) {
        super(pai, existente == null ? "Novo cliente" : "Editar cliente", "Salvar");
        this.service = service;
        this.existente = existente;
        adicionar("CPF:", cpf);
        adicionar("Nome:", nome);
        adicionar("Telefone (com DDD):", telefone);
        adicionar("E-mail:", email);
        if (existente != null) {
            cpf.setText(existente.getCpfFormatado());
            cpf.setEditable(false);
            nome.setText(existente.getNome());
            telefone.setText(existente.getTelefone());
            email.setText(existente.getEmail());
        }
    }

    @Override
    protected boolean confirmar() throws RotaSeguraException {
        if (existente == null) service.cadastrarCliente(cpf.getText(), nome.getText(), telefone.getText(), email.getText());
        else service.atualizarCliente(existente.getCpf(), nome.getText(), telefone.getText(), email.getText());
        return true;
    }
}
