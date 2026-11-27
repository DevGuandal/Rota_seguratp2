package rotasegura.dao;

import java.util.List;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.StatusVeiculo;
import rotasegura.modelo.Veiculo;

public interface VeiculoDAO extends DAO<Veiculo, String> {
    List<Veiculo> listarPorStatus(StatusVeiculo status) throws RotaSeguraException;
}
