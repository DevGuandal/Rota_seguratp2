package rotasegura.dao;

/** Conjunto de DAOs que compartilham a MESMA transação (mesma conexão). */
public interface UnidadeDeTrabalho {
    ClienteDAO clientes();
    VeiculoDAO veiculos();
    LocacaoDAO locacoes();
}
