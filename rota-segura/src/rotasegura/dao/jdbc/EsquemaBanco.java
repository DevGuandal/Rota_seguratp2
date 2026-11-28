package rotasegura.dao.jdbc;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import rotasegura.excecoes.PersistenciaException;

/**
 * Cria as tabelas (schema.sql) e, na primeira execução, carrega dados de exemplo (dados_iniciais.sql).
 * A versão do esquema fica em PRAGMA user_version (0 = banco novo), então a carga inicial roda uma única vez.
 */
public final class EsquemaBanco {
    private EsquemaBanco() { }

    public static void inicializar(BancoJdbc banco) throws PersistenciaException {
        try (Connection con = banco.abrirConexao()) {
            executar(con, lerScript("/schema.sql"));
            if (versao(con) == 0) {
                con.setAutoCommit(false);
                try {
                    executar(con, lerScript("/dados_iniciais.sql"));
                    con.commit();
                } catch (SQLException | PersistenciaException e) {
                    con.rollback();
                    throw e;
                }
                con.setAutoCommit(true);
                try (Statement st = con.createStatement()) {
                    st.execute("PRAGMA user_version = 1");
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Falha ao preparar o banco de dados: " + e.getMessage(), e);
        }
    }

    private static int versao(Connection con) throws SQLException {
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("PRAGMA user_version")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void executar(Connection con, List<String> comandos) throws SQLException {
        try (Statement st = con.createStatement()) {
            for (String comando : comandos) st.execute(comando);
        }
    }

    /** Lê um script do classpath e o separa em comandos (ignora linhas de comentário "--"). */
    static List<String> lerScript(String recurso) throws PersistenciaException {
        try (InputStream in = EsquemaBanco.class.getResourceAsStream(recurso)) {
            if (in == null) throw new PersistenciaException("Script " + recurso + " não encontrado. "
                    + "A pasta 'sql' precisa estar no classpath (veja o README).");
            StringBuilder sb = new StringBuilder();
            for (String linha : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R")) {
                if (!linha.strip().startsWith("--")) sb.append(linha).append('\n');
            }
            List<String> comandos = new ArrayList<>();
            for (String parte : sb.toString().split(";")) {
                if (!parte.isBlank()) comandos.add(parte.strip());
            }
            return comandos;
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao ler " + recurso + ": " + e.getMessage(), e);
        }
    }
}
