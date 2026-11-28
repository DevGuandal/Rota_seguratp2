package rotasegura.dao;

import rotasegura.excecoes.RotaSeguraException;

/**
 * Porta de entrada da persistência. Tudo o que for executado em {@link #transacao} é confirmado (commit)
 * em conjunto ou desfeito (rollback) se qualquer exceção ocorrer: é isso que mantém o status do veículo
 * e o registro da locação sempre consistentes.
 */
public interface Banco {
    @FunctionalInterface
    interface Trabalho<T> {
        T executar(UnidadeDeTrabalho dao) throws RotaSeguraException;
    }

    <T> T transacao(Trabalho<T> trabalho) throws RotaSeguraException;
}
