package rotasegura.dao.jdbc;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

import rotasegura.excecoes.PersistenciaException;

/** Utilidades comuns às implementações JDBC. */
abstract class DaoJdbc {
    static PersistenciaException falha(String operacao, SQLException e) {
        return new PersistenciaException("Falha ao " + operacao + ": " + e.getMessage(), e);
    }

    /** Datas são gravadas como texto ISO (AAAA-MM-DD); null vira NULL. */
    static void data(PreparedStatement ps, int indice, LocalDate d) throws SQLException {
        if (d == null) ps.setNull(indice, Types.VARCHAR);
        else ps.setString(indice, d.toString());
    }

    static LocalDate data(String texto) {
        return texto == null ? null : LocalDate.parse(texto);
    }
}
