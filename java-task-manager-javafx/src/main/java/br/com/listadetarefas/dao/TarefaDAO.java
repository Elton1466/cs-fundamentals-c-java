package br.com.listadetarefas.dao;

import br.com.listadetarefas.model.Tarefa;
import br.com.listadetarefas.util.Conexao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object (DAO) responsável pela persistência de tarefas no banco de dados SQLite.
 */
public class TarefaDAO {
    private static final Logger LOGGER = Logger.getLogger(TarefaDAO.class.getName());

    public TarefaDAO() {
        criarTabela();
    }

    private void criarTabela() {
        String sql = "CREATE TABLE IF NOT EXISTS tarefas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "texto TEXT NOT NULL," +
                "concluido BOOLEAN NOT NULL," +
                "data_alteracao TEXT NOT NULL)";

        try (Connection conn = Conexao.conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao criar tabela 'tarefas' no SQLite.", e);
        }
    }

    public boolean inserir(Tarefa tarefa) {
        String sql = "INSERT INTO tarefas(texto, concluido, data_alteracao) VALUES(?, ?, ?)";

        try (Connection conn = Conexao.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, tarefa.getTexto());
            pstmt.setBoolean(2, tarefa.isConcluido());
            pstmt.setString(3, tarefa.getDataAlteracao().toString());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao inserir nova tarefa.", e);
            return false;
        }
    }

    public boolean alterarStatus(int id, boolean status) {
        String sql = "UPDATE tarefas SET concluido = ?, data_alteracao = ? WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, status);
            pstmt.setString(2, LocalDateTime.now().toString());
            pstmt.setInt(3, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao alterar status da tarefa ID: " + id, e);
            return false;
        }
    }

    public boolean remover(int id) {
        String sql = "DELETE FROM tarefas WHERE id = ?";

        try (Connection conn = Conexao.conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao remover tarefa ID: " + id, e);
            return false;
        }
    }

    private List<Tarefa> listarPorFiltro(String filtro) {
        List<Tarefa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tarefas " + filtro + " ORDER BY id DESC";

        try (Connection conn = Conexao.conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Tarefa t = new Tarefa(
                        rs.getInt("id"),
                        rs.getString("texto"),
                        rs.getBoolean("concluido"),
                        LocalDateTime.parse(rs.getString("data_alteracao"))
                );
                lista.add(t);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Erro ao listar tarefas com filtro: " + filtro, e);
        }
        return lista;
    }

    public List<Tarefa> listarTodas() {
        return listarPorFiltro("");
    }

    public List<Tarefa> listarPendentes() {
        return listarPorFiltro("WHERE concluido = 0");
    }

    public List<Tarefa> listarConcluidas() {
        return listarPorFiltro("WHERE concluido = 1");
    }
}