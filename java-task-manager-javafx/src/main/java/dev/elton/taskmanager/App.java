package dev.elton.taskmanager;

import dev.elton.taskmanager.controller.MainController;
import dev.elton.taskmanager.dao.SqliteTaskDAO;
import dev.elton.taskmanager.dao.TaskRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.FileNotFoundException;
import java.net.URL;

/**
 * JavaFX 17 application entrypoint wiring {@link SqliteTaskDAO} into {@link MainController}.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource("/MainView.fxml");
        if (fxmlUrl == null) {
            throw new FileNotFoundException("CRITICAL: 'MainView.fxml' not found in src/main/resources/.");
        }

        TaskRepository repository = new SqliteTaskDAO();
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        loader.setControllerFactory(controllerType -> {
            if (controllerType == MainController.class) {
                return new MainController(repository);
            }
            try {
                return controllerType.getDeclaredConstructor().newInstance();
            } catch (Exception ex) {
                throw new IllegalStateException("Failed to instantiate controller: " + controllerType, ex);
            }
        });

        Parent root = loader.load();
        primaryStage.setTitle("Task Manager — JavaFX 17 + SQLite");
        primaryStage.setScene(new Scene(root, 650, 500));
        primaryStage.setMinWidth(550);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
