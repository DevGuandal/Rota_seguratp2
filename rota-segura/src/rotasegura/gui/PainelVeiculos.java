package rotasegura.gui;

import java.util.List;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Veiculo;
import rotasegura.servico.LocadoraService;

public class PainelVeiculos extends PainelBase<Veiculo> {
    private final LocadoraService service;

    public PainelVeiculos(LocadoraService service) {
        super("Categoria", "Placa", "Modelo", "Ano", "Km", "Situação", "Diária");
        this.service = service;
        botao("Novo", () -> abrir(null));
        botao("Editar", () -> {
            Veiculo v = selecionado();
            if (v != null) abrir(v);
        });
        botao("Excluir", () -> {
            Veiculo v = selecionado();
            if (v != null && Mensagens.confirmar(this, "Excluir o veículo " + v.getPlaca() + "?"))
                executar(() -> service.removerVeiculo(v.getPlaca()));
        });
        botao("Enviar p/ manutenção", () -> {
            Veiculo v = selecionado();
            if (v != null) executar(() -> {
                double custo = service.enviarParaManutencao(v.getPlaca());
                Mensagens.info(this, "Custo estimado da manutenção (" + v.getCategoria() + "): " + Formatos.moeda(custo));
            });
        });
        botao("Concluir manutenção", () -> {
            Veiculo v = selecionado();
            if (v != null) executar(() -> service.concluirManutencao(v.getPlaca()));
        });
        recarregar();
    }

    private void abrir(Veiculo v) {
        new DialogoVeiculo(janela(), service, v).exibir();
        recarregar();
    }

    @Override protected List<Veiculo> carregar() throws RotaSeguraException { return service.listarVeiculos(); }

    @Override protected Object[] linha(Veiculo v) {
        return new Object[] { v.getCategoria(), v.getPlaca(), v.getModelo(), v.getAno(),
                Math.round(v.getQuilometragem()), v.getStatus(), Formatos.moeda(v.getDiariaBase()) };
    }
}
