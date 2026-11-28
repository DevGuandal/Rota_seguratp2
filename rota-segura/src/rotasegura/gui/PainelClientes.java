package rotasegura.gui;

import java.util.List;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Cliente;
import rotasegura.servico.LocadoraService;

public class PainelClientes extends PainelBase<Cliente> {
    private final LocadoraService service;

    public PainelClientes(LocadoraService service) {
        super("CPF", "Nome", "Telefone", "E-mail");
        this.service = service;
        botao("Novo", () -> abrir(null));
        botao("Editar", () -> {
            Cliente c = selecionado();
            if (c != null) abrir(c);
        });
        botao("Excluir", () -> {
            Cliente c = selecionado();
            if (c != null && Mensagens.confirmar(this, "Excluir o cliente " + c.getNome() + "?"))
                executar(() -> service.removerCliente(c.getCpf()));
        });
        recarregar();
    }

    private void abrir(Cliente c) {
        new DialogoCliente(janela(), service, c).exibir();
        recarregar();
    }

    @Override protected List<Cliente> carregar() throws RotaSeguraException { return service.listarClientes(); }

    @Override protected Object[] linha(Cliente c) {
        return new Object[] { c.getCpfFormatado(), c.getNome(), c.getTelefone(), c.getEmail() };
    }
}
