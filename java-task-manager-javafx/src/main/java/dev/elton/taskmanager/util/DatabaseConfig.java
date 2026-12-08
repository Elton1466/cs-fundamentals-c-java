package dev.elton.taskmanager.util;

/**
 * Resolves SQLite JDBC URL from JVM property, environment variable, or default path.
 */
public final class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:sqlite:tasks.db";

    private DatabaseConfig() {
    }

    public static String getJdbcUrl() {
        String sysProp = System.getProperty("tasks.db.url");
        if (sysProp != null && !sysProp.trim().isEmpty()) {
            return sysProp.trim();
        }
        String envUrl = System.getenv("TASKS_DB_URL");
        if (envUrl != null && !envUrl.trim().isEmpty()) {
            return envUrl.trim();
        }
        return DEFAULT_URL;
    }
}
