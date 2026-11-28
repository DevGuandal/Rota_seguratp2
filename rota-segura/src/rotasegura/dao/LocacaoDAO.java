package rotasegura.dao;

import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Locacao;

public interface LocacaoDAO extends DAO<Locacao, Integer> {
    boolean existePorCliente(String cpf) throws RotaSeguraException;
    boolean existePorVeiculo(String placa) throws RotaSeguraException;
}
