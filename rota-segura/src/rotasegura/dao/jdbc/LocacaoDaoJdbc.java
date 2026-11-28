package rotasegura.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import rotasegura.dao.LocacaoDAO;
import rotasegura.excecoes.DadosInvalidosException;
import rotasegura.excecoes.EntidadeNaoEncontradaException;
import rotasegura.excecoes.PersistenciaException;
import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Locacao;

class LocacaoDaoJdbc extends DaoJdbc implements LocacaoDAO {
    private static final String SELECT = """
            SELECT l.id, l.data_inicio, l.data_fim_previsto, l.data_devolucao, l.km_saida, l.km_chegada,
                   l.valor_diarias, l.valor_seguro, l.valor_multa, l.status AS status_locacao,
                   c.cpf, c.nome, c.telefone, c.email,
                   v.placa, v.categoria, v.modelo, v.ano, v.quilometragem, v.status AS status_veiculo
              FROM locacao l
              JOIN cliente c ON c.cpf = l.cpf_cliente
              JOIN veiculo v ON v.placa = l.placa_veiculo
            """;
    private final Connection con;

    LocacaoDaoJdbc(Connection con) { this.con = con; }

    private static Locacao mapear(ResultSet rs) throws SQLException, DadosInvalidosException {
        try {
            return Locacao.restaurar(rs.getInt("id"), ClienteDaoJdbc.mapear(rs), VeiculoDaoJdbc.mapear(rs, "status_veiculo"),
                    data(rs.getString("data_inicio")), data(rs.getString("data_fim_previsto")),
                    data(rs.getString("data_devolucao")), rs.getDouble("km_saida"), rs.getDouble("km_chegada"),
                    rs.getDouble("valor_diarias"), rs.getDouble("valor_seguro"), rs.getDouble("valor_multa"),
                    Locacao.Status.valueOf(rs.getString("status_locacao")));
        } catch (RuntimeException e) {
            throw new DadosInvalidosException("Contrato inconsistente no banco: " + e.getMessage());
        }
    }

    @Override
    public void inserir(Locacao l) throws RotaSeguraException {
        String sql = """
                INSERT INTO locacao (cpf_cliente, placa_veiculo, data_inicio, data_fim_previsto, data_devolucao,
                                     km_saida, km_chegada, valor_diarias, valor_seguro, valor_multa, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, l.getCliente().getCpf());
            ps.setString(2, l.getVeiculo().getPlaca());
            data(ps, 3, l.getInicio());
            data(ps, 4, l.getFimPrevisto());
            data(ps, 5, l.getDevolucao());
            ps.setDouble(6, l.getKmSaida());
            ps.setDouble(7, l.getKmChegada());
            ps.setDouble(8, l.getValorDiarias());
            ps.setDouble(9, l.getValorSeguro());
            ps.setDouble(10, l.getValorMulta());
            ps.setString(11, l.getStatus().name());
            ps.executeUpdate();
            try (ResultSet chaves = ps.getGeneratedKeys()) {
                if (!chaves.next()) throw new PersistenciaException("O banco não devolveu o número do contrato.");
                l.atribuirId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw falha("inserir locação", e);
        }
    }

    @Override
    public void atualizar(Locacao l) throws RotaSeguraException {
        String sql = """
                UPDATE locacao SET data_fim_previsto = ?, data_devolucao = ?, km_chegada = ?,
                                   valor_diarias = ?, valor_seguro = ?, valor_multa = ?, status = ?
                 WHERE id = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            data(ps, 1, l.getFimPrevisto());
            data(ps, 2, l.getDevolucao());
            ps.setDouble(3, l.getKmChegada());
            ps.setDouble(4, l.getValorDiarias());
            ps.setDouble(5, l.getValorSeguro());
            ps.setDouble(6, l.getValorMulta());
            ps.setString(7, l.getStatus().name());
            ps.setInt(8, l.getId());
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Contrato", l.getId());
        } catch (SQLException e) {
            throw falha("atualizar locação", e);
        }
    }

    @Override
    public void remover(Integer id) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM locacao WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Contrato", id);
        } catch (SQLException e) {
            throw falha("remover locação", e);
        }
    }

    @Override
    public Optional<Locacao> buscarPorId(Integer id) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + " WHERE l.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw falha("buscar locação", e);
        }
    }

    @Override
    public List<Locacao> listar() throws RotaSeguraException {
        List<Locacao> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SELECT + " ORDER BY l.id DESC"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
            return lista;
        } catch (SQLException e) {
            throw falha("listar locações", e);
        }
    }

    @Override
    public boolean existePorCliente(String cpf) throws RotaSeguraException {
        return existe("SELECT 1 FROM locacao WHERE cpf_cliente = ?", cpf);
    }

    @Override
    public boolean existePorVeiculo(String placa) throws RotaSeguraException {
        return existe("SELECT 1 FROM locacao WHERE placa_veiculo = ?", placa);
    }

    private boolean existe(String sql, String chave) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, chave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw falha("consultar locações", e);
        }
    }
}
