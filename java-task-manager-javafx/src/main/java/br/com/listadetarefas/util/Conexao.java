package br.com.listadetarefas.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    private static final String DEFAULT_URL = "jdbc:sqlite:tarefas.db";

    public static String getUrl() {
        return System.getProperty("tarefas.db.url", DEFAULT_URL);
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(getUrl());
    }
}
