package rotasegura.dao;

import java.util.List;
import java.util.Optional;

import rotasegura.excecoes.RotaSeguraException;

/**
 * Contrato genérico de acesso a dados (DAO). T = entidade, ID = tipo da chave.
 * Reaproveitado para Cliente (String/CPF), Veículo (String/placa) e Locação (Integer/número).
 */
public interface DAO<T, ID> {
    void inserir(T entidade) throws RotaSeguraException;
    void atualizar(T entidade) throws RotaSeguraException;
    void remover(ID id) throws RotaSeguraException;
    Optional<T> buscarPorId(ID id) throws RotaSeguraException;
    List<T> listar() throws RotaSeguraException;
}
