package dao;

import exception.RegraQuizException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Jogador;
import model.Partida;

public class PartidaDAO implements GenericDAO<Partida> {

    @Override
    public void inserir(Partida partida) {
        String sql = "INSERT INTO partida (id_jogador, pontuacao_obtida) VALUES (?, ?)";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, partida.getJogador().getId());
            stmt.setInt(2, partida.obterPontos());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao registrar partida: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(Partida partida) {
        String sql = "UPDATE partida SET id_jogador = ?, pontuacao_obtida = ? WHERE id = ?";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, partida.getJogador().getId());
            stmt.setInt(2, partida.obterPontos());
            stmt.setInt(3, partida.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao atualizar partida: " + e.getMessage());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM partida WHERE id = ?";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao excluir partida: " + e.getMessage());
        }
    }

    @Override
    public List<Partida> listarTodos() {
        List<Partida> ranking = new ArrayList<>();
        String sql = "SELECT p.id AS partida_id, p.pontuacao_obtida, "
                   + "j.id AS jogador_id, j.nome, j.apelido "
                   + "FROM partida p "
                   + "INNER JOIN jogador j ON p.id_jogador = j.id "
                   + "ORDER BY p.pontuacao_obtida DESC";

        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Jogador j = new Jogador(
                    rs.getInt("jogador_id"),
                    rs.getString("nome"),
                    rs.getString("apelido")
                );
                Partida p = new Partida(rs.getInt("partida_id"), j);
                p.registrarPontos(rs.getInt("pontuacao_obtida"));
                ranking.add(p);
            }
        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao carregar o ranking (JOIN): " + e.getMessage());
        }
        return ranking;
    }

    public void cadastrarJogadorComPartidaTransacional(Jogador novoJogador, int pontuacaoInicial) {
        String sqlJogador = "INSERT INTO jogador (nome, apelido) VALUES (?, ?) RETURNING id";
        String sqlPartida = "INSERT INTO partida (id_jogador, pontuacao_obtida) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = ConexaoBD.obterConexao();
            conn.setAutoCommit(false);

            int idJogadorGerado;
            try (PreparedStatement stmtJog = conn.prepareStatement(sqlJogador)) {
                stmtJog.setString(1, novoJogador.getNome());
                stmtJog.setString(2, novoJogador.getApelido());
                try (ResultSet rs = stmtJog.executeQuery()) {
                    if (rs.next()) {
                        idJogadorGerado = rs.getInt(1);
                    } else {
                        throw new SQLException("Falha ao obter ID do jogador.");
                    }
                }
            }

            try (PreparedStatement stmtPart = conn.prepareStatement(sqlPartida)) {
                stmtPart.setInt(1, idJogadorGerado);
                stmtPart.setInt(2, pontuacaoInicial);
                stmtPart.executeUpdate();
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RegraQuizException("Erro no rollback: " + ex.getMessage());
                }
            }
            throw new RegraQuizException("Transação desfeita (Rollback executado): " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
    }
}
