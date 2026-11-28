package dao;

import exception.RegraQuizException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Questao;
import model.QuestaoMultiplaEscolha;
import model.QuestaoVerdadeiroFalso;

public class QuestaoDAO implements GenericDAO<Questao> {

    @Override
    public void inserir(Questao q) {
        String sql = "INSERT INTO questao (tipo, enunciado, pontos_base, alternativa_a, alternativa_b, alternativa_c, gabarito_me, nivel_dificuldade, gabarito_vf) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            preencherParametros(stmt, q);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao inserir questão: " + e.getMessage());
        }
    }

    @Override
    public void atualizar(Questao q) {
        String sql = "UPDATE questao SET tipo=?, enunciado=?, pontos_base=?, alternativa_a=?, alternativa_b=?, alternativa_c=?, gabarito_me=?, nivel_dificuldade=?, gabarito_vf=? "
                   + "WHERE id=?";

        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            preencherParametros(stmt, q);
            stmt.setInt(10, q.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao atualizar questão: " + e.getMessage());
        }
    }

    private void preencherParametros(PreparedStatement stmt, Questao q) throws SQLException {
        stmt.setString(2, q.getEnunciado());
        stmt.setInt(3, q.getPontosBase());

        if (q instanceof QuestaoMultiplaEscolha me) {
            stmt.setString(1, "ME");
            stmt.setString(4, me.getAlternativaA());
            stmt.setString(5, me.getAlternativaB());
            stmt.setString(6, me.getAlternativaC());
            stmt.setString(7, String.valueOf(me.getGabarito()));
            stmt.setInt(8, me.getNivelDificuldade());
            stmt.setNull(9, Types.BOOLEAN);
        } else if (q instanceof QuestaoVerdadeiroFalso vf) {
            stmt.setString(1, "VF");
            stmt.setNull(4, Types.VARCHAR);
            stmt.setNull(5, Types.VARCHAR);
            stmt.setNull(6, Types.VARCHAR);
            stmt.setNull(7, Types.CHAR);
            stmt.setNull(8, Types.INTEGER);
            stmt.setBoolean(9, vf.isGabaritoCorreto());
        }
    }

    @Override
    public void excluir(int id) {
        String sql = "DELETE FROM questao WHERE id = ?";
        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao excluir questão: " + e.getMessage());
        }
    }

    @Override
    public List<Questao> listarTodos() {
        List<Questao> lista = new ArrayList<>();
        String sql = "SELECT * FROM questao ORDER BY id";

        try (Connection conn = ConexaoBD.obterConexao();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                String tipo = rs.getString("tipo");
                if ("ME".equalsIgnoreCase(tipo)) {
                    lista.add(new QuestaoMultiplaEscolha(
                        rs.getInt("id"),
                        rs.getString("enunciado"),
                        rs.getInt("pontos_base"),
                        rs.getString("alternativa_a"),
                        rs.getString("alternativa_b"),
                        rs.getString("alternativa_c"),
                        rs.getString("gabarito_me").charAt(0),
                        rs.getInt("nivel_dificuldade")
                    ));
                } else {
                    lista.add(new QuestaoVerdadeiroFalso(
                        rs.getInt("id"),
                        rs.getString("enunciado"),
                        rs.getInt("pontos_base"),
                        rs.getBoolean("gabarito_vf")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RegraQuizException("Erro ao listar questões: " + e.getMessage());
        }
        return lista;
    }
}
