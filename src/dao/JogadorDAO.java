package dao;

import exception.RegraQuizException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Jogador;

public class JogadorDAO implements GenericDAO<Jogador> {

    @Override
    public void inserir(Jogador jogador) {
        String sql = "INSERT INTO jogador (nome, apelido) VALUES (?, ?)";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, jogador.getNome());
            stmt.setString(2, jogador.getApelido());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao inserir jogador (verifique se o apelido já existe): " + e.getMessage());
        }
    }

    @Override
    public void atualizar(Jogador jogador) {
        String sql = "UPDATE jogador SET nome = ?, apelido = ? WHERE id = ?";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, jogador.getNome());
            stmt.setString(2, jogador.getApelido());
            stmt.setInt(3, jogador.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao atualizar jogador: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM jogador WHERE id = ?";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao excluir jogador: " + e.getMessage());
        }
    }

    @Override
    public List<Jogador> listarTodos() {
        List<Jogador> lista = new ArrayList<>();
        String sql = "SELECT id, nome, apelido FROM jogador ORDER BY id";

        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Jogador(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("apelido")
                ));
            }
        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao listar jogadores: " + e.getMessage());
        }
        return lista;
    }
}
