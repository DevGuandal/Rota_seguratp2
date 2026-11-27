package rotasegura.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import rotasegura.dao.VeiculoDAO;
import rotasegura.excecoes.DadosInvalidosException;
import rotasegura.excecoes.EntidadeNaoEncontradaException;
import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.StatusVeiculo;
import rotasegura.modelo.Veiculo;

/**
 * Hierarquia de veículos em UMA tabela (coluna "categoria" como discriminador): ao ler,
 * Veiculo.restaurar escolhe a subclasse concreta (Popular, Sedan ou SUV).
 */
class VeiculoDaoJdbc extends DaoJdbc implements VeiculoDAO {
    private static final String SELECT = "SELECT placa, categoria, modelo, ano, quilometragem, status FROM veiculo";
    private final Connection con;

    VeiculoDaoJdbc(Connection con) { this.con = con; }

    /** colunaStatus permite reaproveitar o mapeamento em consultas com JOIN (onde o status é renomeado). */
    static Veiculo mapear(ResultSet rs, String colunaStatus) throws SQLException, DadosInvalidosException {
        try {
            return Veiculo.restaurar(rs.getString("categoria"), rs.getString("placa"), rs.getString("modelo"),
                    rs.getInt("ano"), rs.getDouble("quilometragem"), StatusVeiculo.valueOf(rs.getString(colunaStatus)));
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException("Situação de veículo inválida no banco: " + e.getMessage());
        }
    }

    @Override
    public void inserir(Veiculo v) throws RotaSeguraException {
        String sql = "INSERT INTO veiculo (placa, categoria, modelo, ano, quilometragem, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getCategoria());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAno());
            ps.setDouble(5, v.getQuilometragem());
            ps.setString(6, v.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw falha("inserir veículo", e);
        }
    }

    @Override
    public void atualizar(Veiculo v) throws RotaSeguraException {
        String sql = "UPDATE veiculo SET modelo = ?, ano = ?, quilometragem = ?, status = ? WHERE placa = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getModelo());
            ps.setInt(2, v.getAno());
            ps.setDouble(3, v.getQuilometragem());
            ps.setString(4, v.getStatus().name());
            ps.setString(5, v.getPlaca());
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Veículo", v.getPlaca());
        } catch (SQLException e) {
            throw falha("atualizar veículo", e);
        }
    }

    @Override
    public void remover(String placa) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM veiculo WHERE placa = ?")) {
            ps.setString(1, placa);
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Veículo", placa);
        } catch (SQLException e) {
            throw falha("remover veículo", e);
        }
    }

    @Override
    public Optional<Veiculo> buscarPorId(String placa) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement(SELECT + " WHERE placa = ?")) {
            ps.setString(1, placa);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs, "status")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw falha("buscar veículo", e);
        }
    }

    @Override
    public List<Veiculo> listar() throws RotaSeguraException {
        return consultar(SELECT + " ORDER BY categoria, modelo", null);
    }

    @Override
    public List<Veiculo> listarPorStatus(StatusVeiculo status) throws RotaSeguraException {
        return consultar(SELECT + " WHERE status = ? ORDER BY categoria, modelo", status.name());
    }

    private List<Veiculo> consultar(String sql, String parametro) throws RotaSeguraException {
        List<Veiculo> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (parametro != null) ps.setString(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs, "status"));
            }
            return lista;
        } catch (SQLException e) {
            throw falha("listar veículos", e);
        }
    }
}
