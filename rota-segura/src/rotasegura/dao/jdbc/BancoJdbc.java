package rotasegura.dao.jdbc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import rotasegura.dao.Banco;
import rotasegura.dao.ClienteDAO;
import rotasegura.dao.LocacaoDAO;
import rotasegura.dao.UnidadeDeTrabalho;
import rotasegura.dao.VeiculoDAO;
import rotasegura.excecoes.PersistenciaException;
import rotasegura.excecoes.RotaSeguraException;

/** Banco SQLite (arquivo local). Cada {@link #transacao} usa uma conexão própria com commit/rollback. */
public class BancoJdbc implements Banco {
    private final String url;

    public BancoJdbc(Path arquivo) throws PersistenciaException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new PersistenciaException("Driver JDBC do SQLite não encontrado. Coloque o arquivo sqlite-jdbc-*.jar "
                    + "na pasta lib/ (veja o README).", e);
        }
        try {
            Path abs = arquivo.toAbsolutePath();
            if (abs.getParent() != null) Files.createDirectories(abs.getParent());
            this.url = "jdbc:sqlite:" + abs;
        } catch (IOException e) {
            throw new PersistenciaException("Não foi possível criar a pasta do banco de dados: " + e.getMessage(), e);
        }
    }

    Connection abrirConexao() throws PersistenciaException {
        try {
            Connection con = DriverManager.getConnection(url);
            try (Statement st = con.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON"); // SQLite só respeita chaves estrangeiras se ligado por conexão
            }
            return con;
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao conectar ao banco de dados: " + e.getMessage(), e);
        }
    }

    @Override
    public <T> T transacao(Trabalho<T> trabalho) throws RotaSeguraException {
        try (Connection con = abrirConexao()) {
            con.setAutoCommit(false);
            try {
                T resultado = trabalho.executar(new UnidadeJdbc(con));
                con.commit();
                return resultado;
            } catch (RotaSeguraException | RuntimeException | SQLException e) {
                desfazer(con);
                if (e instanceof SQLException sql) throw new PersistenciaException("Falha na transação: " + sql.getMessage(), sql);
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Falha no banco de dados: " + e.getMessage(), e);
        }
    }

    private static void desfazer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException ignorada) {
            // a conexão será fechada em seguida; nada mais a fazer
        }
    }

    private static final class UnidadeJdbc implements UnidadeDeTrabalho {
        private final ClienteDAO clientes;
        private final VeiculoDAO veiculos;
        private final LocacaoDAO locacoes;

        UnidadeJdbc(Connection con) {
            clientes = new ClienteDaoJdbc(con);
            veiculos = new VeiculoDaoJdbc(con);
            locacoes = new LocacaoDaoJdbc(con);
        }

        @Override public ClienteDAO clientes() { return clientes; }
        @Override public VeiculoDAO veiculos() { return veiculos; }
        @Override public LocacaoDAO locacoes() { return locacoes; }
    }
}
