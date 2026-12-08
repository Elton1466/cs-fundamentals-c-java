package br.com.listadetarefas.controller;

import br.com.listadetarefas.dao.TarefaDAO;
import br.com.listadetarefas.model.Tarefa;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Controller principal da interface FXML JavaFX.
 */
public class TelaPrincipalController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @FXML private TextField textoTarefaTextField;
    @FXML private ListView<Tarefa> tarefasListView;
    @FXML private ToggleButton todasToggle, pendentesToggle, concluidasToggle;

    private final TarefaDAO tarefaDAO = new TarefaDAO();
    private final ToggleGroup filtroToggleGroup = new ToggleGroup();

    @FXML
    public void initialize() {
        todasToggle.setToggleGroup(filtroToggleGroup);
        pendentesToggle.setToggleGroup(filtroToggleGroup);
        concluidasToggle.setToggleGroup(filtroToggleGroup);
        pendentesToggle.setSelected(true);

        tarefasListView.setCellFactory(param -> new TarefaCell());
        filtrar();
    }

    @FXML
    private void adicionarTarefa() {
        String texto = textoTarefaTextField.getText();
        if (texto != null && !texto.trim().isEmpty()) {
            if (tarefaDAO.inserir(new Tarefa(texto.trim()))) {
                textoTarefaTextField.clear();
                filtrar();
            } else {
                exibirAlertaErro("Erro ao Inserir", "Não foi possível salvar a tarefa no banco de dados.");
            }
        } else {
            exibirAlertaAviso("Campo Vazio", "Por favor, digite a descrição da tarefa antes de adicionar.");
        }
    }

    @FXML
    private void filtrar() {
        List<Tarefa> tarefas;
        if (concluidasToggle.isSelected()) {
            tarefas = tarefaDAO.listarConcluidas();
        } else if (todasToggle.isSelected()) {
            tarefas = tarefaDAO.listarTodas();
        } else {
            tarefas = tarefaDAO.listarPendentes();
        }
        tarefasListView.getItems().setAll(tarefas);
    }

    private void exibirAlertaAviso(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void exibirAlertaErro(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * Célula customizada para renderizar cada tarefa na ListView com botões e formatador.
     */
    private class TarefaCell extends ListCell<Tarefa> {
        private final HBox mainHBox = new HBox(12);
        private final VBox textVBox = new VBox(2);
        private final CheckBox checkBox = new CheckBox();
        private final Label labelTexto = new Label();
        private final Label labelData = new Label();
        private final Button removerButton = new Button("Remover 🗑️");
        private Tarefa tarefaAtual;

        public TarefaCell() {
            super();
            removerButton.getStyleClass().add("btn-remove");
            labelData.getStyleClass().add("task-date");

            textVBox.getChildren().addAll(labelTexto, labelData);
            mainHBox.getChildren().addAll(checkBox, textVBox, removerButton);
            HBox.setHgrow(textVBox, Priority.ALWAYS);
            mainHBox.setAlignment(Pos.CENTER_LEFT);

            checkBox.setOnAction(event -> {
                if (tarefaAtual != null) {
                    tarefaDAO.alterarStatus(tarefaAtual.getId(), checkBox.isSelected());
                    filtrar();
                }
            });

            removerButton.setOnAction(event -> {
                if (tarefaAtual != null) {
                    tarefaDAO.remover(tarefaAtual.getId());
                    filtrar();
                }
            });
        }

        @Override
        protected void updateItem(Tarefa tarefa, boolean empty) {
            super.updateItem(tarefa, empty);
            tarefaAtual = tarefa;

            if (empty || tarefa == null) {
                setGraphic(null);
            } else {
                labelTexto.setText(tarefa.getTexto());
                checkBox.setSelected(tarefa.isConcluido());
                
                if (tarefa.getDataAlteracao() != null) {
                    labelData.setText("Última alteração: " + tarefa.getDataAlteracao().format(DATE_FORMATTER));
                } else {
                    labelData.setText("");
                }

                if (tarefa.isConcluido()) {
                    labelTexto.setStyle("-fx-strikethrough: true; -fx-opacity: 0.6;");
                } else {
                    labelTexto.setStyle("-fx-strikethrough: false; -fx-opacity: 1.0;");
                }

                setGraphic(mainHBox);
            }
        }
    }
}
