package br.com.listadetarefas.dao;

import br.com.listadetarefas.model.Tarefa;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TarefaDAOTest {

    @TempDir
    Path tempDir;

    private TarefaDAO dao;

    @BeforeEach
    void setUp() {
        Path dbFile = tempDir.resolve("test-tasks.db");
        System.setProperty("tarefas.db.url", "jdbc:sqlite:" + dbFile.toAbsolutePath());
        dao = new TarefaDAO();
    }

    @AfterEach
    void tearDown() {
        System.clearProperty("tarefas.db.url");
    }

    @Test
    void shouldInsertListFilterToggleAndDeleteTasks() {
        assertTrue(dao.inserir(new Tarefa("Implement SQLite DAO")));
        assertTrue(dao.inserir(new Tarefa("Write JUnit 5 tests")));

        List<Tarefa> todas = dao.listarTodas();
        assertEquals(2, todas.size());
        assertEquals(2, dao.listarPendentes().size());
        assertEquals(0, dao.listarConcluidas().size());

        int firstId = todas.get(0).getId();
        assertTrue(dao.alterarStatus(firstId, true));
        assertEquals(1, dao.listarPendentes().size());
        assertEquals(1, dao.listarConcluidas().size());

        assertTrue(dao.remover(firstId));
        assertEquals(1, dao.listarTodas().size());
    }
}
