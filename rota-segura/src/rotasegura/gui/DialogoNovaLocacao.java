package rotasegura.gui;

import java.awt.Window;
import java.time.LocalDate;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;

import rotasegura.excecoes.DadosInvalidosException;
import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Cliente;
import rotasegura.modelo.Locacao;
import rotasegura.modelo.Veiculo;
import rotasegura.servico.LocadoraService;

/** Abertura de contrato: só recebe veículos DISPONÍVEIS. O resultado fica em {@link #getContrato()}. */
public class DialogoNovaLocacao extends DialogoForm {
    private final LocadoraService service;
    private final List<Cliente> clientes;
    private final List<Veiculo> veiculos;
    private final JComboBox<String> cliente;
    private final JComboBox<String> veiculo;
    private final JFormattedTextField inicio = Formatos.campoData(LocalDate.now());
    private final JFormattedTextField fim = Formatos.campoData(LocalDate.now().plusDays(1));
    private Locacao contrato;

    public DialogoNovaLocacao(Window pai, LocadoraService service, List<Cliente> clientes, List<Veiculo> disponiveis) {
        super(pai, "Nova locação", "Abrir contrato");
        this.service = service;
        this.clientes = clientes;
        this.veiculos = disponiveis;
        cliente = new JComboBox<>(clientes.stream().map(c -> c.getNome() + " - " + c.getCpfFormatado()).toArray(String[]::new));
        veiculo = new JComboBox<>(disponiveis.stream().map(v -> v.getCategoria() + " | " + v.getPlaca() + " | "
                + v.getModelo() + " | diária " + Formatos.moeda(v.getDiariaBase())).toArray(String[]::new));
        adicionar("Cliente:", cliente);
        adicionar("Veículo:", veiculo);
        adicionar("Retirada (dd/mm/aaaa):", inicio);
        adicionar("Devolução prevista:", fim);
    }

    @Override
    protected boolean confirmar() throws RotaSeguraException {
        if (cliente.getSelectedIndex() < 0) throw new DadosInvalidosException("Cadastre e selecione um cliente.");
        if (veiculo.getSelectedIndex() < 0) throw new DadosInvalidosException("Não há veículos disponíveis no momento.");
        contrato = service.abrirLocacao(clientes.get(cliente.getSelectedIndex()).getCpf(),
                veiculos.get(veiculo.getSelectedIndex()).getPlaca(),
                Formatos.lerData(inicio.getText(), "Data de retirada"),
                Formatos.lerData(fim.getText(), "Data de devolução prevista"));
        return true;
    }

    public Locacao getContrato() { return contrato; }
}
