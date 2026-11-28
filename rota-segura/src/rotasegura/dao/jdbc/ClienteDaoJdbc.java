package rotasegura.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import rotasegura.dao.ClienteDAO;
import rotasegura.excecoes.DadosInvalidosException;
import rotasegura.excecoes.EntidadeNaoEncontradaException;
import rotasegura.excecoes.RotaSeguraException;
import rotasegura.modelo.Cliente;

class ClienteDaoJdbc extends DaoJdbc implements ClienteDAO {
    private final Connection con;

    ClienteDaoJdbc(Connection con) { this.con = con; }

    static Cliente mapear(ResultSet rs) throws SQLException, DadosInvalidosException {
        return new Cliente(rs.getString("cpf"), rs.getString("nome"), rs.getString("telefone"), rs.getString("email"));
    }

    @Override
    public void inserir(Cliente c) throws RotaSeguraException {
        String sql = "INSERT INTO cliente (cpf, nome, telefone, email) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCpf());
            ps.setString(2, c.getNome());
            ps.setString(3, c.getTelefone());
            ps.setString(4, c.getEmail());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw falha("inserir cliente", e);
        }
    }

    @Override
    public void atualizar(Cliente c) throws RotaSeguraException {
        String sql = "UPDATE cliente SET nome = ?, telefone = ?, email = ? WHERE cpf = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getTelefone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getCpf());
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Cliente", c.getCpf());
        } catch (SQLException e) {
            throw falha("atualizar cliente", e);
        }
    }

    @Override
    public void remover(String cpf) throws RotaSeguraException {
        try (PreparedStatement ps = con.prepareStatement("DELETE FROM cliente WHERE cpf = ?")) {
            ps.setString(1, cpf);
            if (ps.executeUpdate() == 0) throw new EntidadeNaoEncontradaException("Cliente", cpf);
        } catch (SQLException e) {
            throw falha("remover cliente", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(String cpf) throws RotaSeguraException {
        String sql = "SELECT cpf, nome, telefone, email FROM cliente WHERE cpf = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cpf);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw falha("buscar cliente", e);
        }
    }

    @Override
    public List<Cliente> listar() throws RotaSeguraException {
        String sql = "SELECT cpf, nome, telefone, email FROM cliente ORDER BY nome";
        List<Cliente> lista = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
            return lista;
        } catch (SQLException e) {
            throw falha("listar clientes", e);
        }
    }
}
