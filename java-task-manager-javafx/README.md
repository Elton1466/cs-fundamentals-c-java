# JavaFX 17 SQLite Task Manager (MVC + Repository DI)

Desktop task management application built with Java 17, JavaFX 17 (`MainView.fxml` + dark-mode CSS), SQLite JDBC `3.46.1.3`, `TaskRepository` dependency injection, parameterized `PreparedStatement` queries, generated key retrieval, and isolated JUnit 5 + JaCoCo tests (`TaskTest`, `SqliteTaskDAOTest`).

```bash
# Run model and SQLite DAO tests (isolated @TempDir database)
mvn test

# Launch JavaFX desktop application
mvn javafx:run
```
