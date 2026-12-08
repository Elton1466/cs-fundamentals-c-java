package br.com.listadetarefas;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.FileNotFoundException;
import java.net.URL;

/**
 * Ponto de entrada da aplicação JavaFX Lista de Tarefas.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getResource("/TelaPrincipal.fxml");

        if (fxmlUrl == null) {
            throw new FileNotFoundException("ERRO CRÍTICO: 'TelaPrincipal.fxml' não foi encontrado na pasta 'src/main/resources/'.");
        }

        Parent root = FXMLLoader.load(fxmlUrl);
        primaryStage.setTitle("📝 Gerenciador de Tarefas - JavaFX");
        primaryStage.setScene(new Scene(root, 650, 500));
        primaryStage.setMinWidth(550);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}