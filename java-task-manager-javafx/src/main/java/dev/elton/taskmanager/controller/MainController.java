package dev.elton.taskmanager.controller;

import dev.elton.taskmanager.dao.SqliteTaskDAO;
import dev.elton.taskmanager.dao.TaskRepository;
import dev.elton.taskmanager.exception.DataAccessException;
import dev.elton.taskmanager.model.Task;
import dev.elton.taskmanager.model.TaskFilter;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Primary JavaFX MVC controller with constructor-injected {@link TaskRepository}.
 */
public class MainController {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TextField taskTitleTextField;
    @FXML private ListView<Task> tasksListView;
    @FXML private ToggleButton allToggle;
    @FXML private ToggleButton pendingToggle;
    @FXML private ToggleButton completedToggle;

    private final TaskRepository taskRepository;
    private final ToggleGroup filterToggleGroup = new ToggleGroup();

    public MainController() {
        this(new SqliteTaskDAO());
    }

    public MainController(TaskRepository taskRepository) {
        this.taskRepository = Objects.requireNonNull(taskRepository, "TaskRepository must not be null.");
    }

    @FXML
    public void initialize() {
        allToggle.setToggleGroup(filterToggleGroup);
        pendingToggle.setToggleGroup(filterToggleGroup);
        completedToggle.setToggleGroup(filterToggleGroup);
        pendingToggle.setSelected(true);

        tasksListView.setCellFactory(param -> new TaskCell());
        applyFilter();
    }

    @FXML
    private void addTask() {
        String rawText = taskTitleTextField.getText();
        if (rawText == null || rawText.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Empty Field", "Please enter a task description before adding.");
            return;
        }
        try {
            taskRepository.insert(new Task(rawText.trim()));
            taskTitleTextField.clear();
            applyFilter();
        } catch (DataAccessException | IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not save task: " + ex.getMessage());
        }
    }

    @FXML
    private void applyFilter() {
        TaskFilter activeFilter = TaskFilter.PENDING;
        if (completedToggle.isSelected()) {
            activeFilter = TaskFilter.COMPLETED;
        } else if (allToggle.isSelected()) {
            activeFilter = TaskFilter.ALL;
        }
        try {
            List<Task> tasks = taskRepository.findByFilter(activeFilter);
            tasksListView.getItems().setAll(tasks);
        } catch (DataAccessException ex) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load tasks: " + ex.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private class TaskCell extends ListCell<Task> {
        private final HBox mainHBox = new HBox(12);
        private final VBox textVBox = new VBox(2);
        private final CheckBox checkBox = new CheckBox();
        private final Label titleLabel = new Label();
        private final Label dateLabel = new Label();
        private final Button deleteButton = new Button("Delete");
        private Task currentTask;

        TaskCell() {
            super();
            deleteButton.getStyleClass().add("btn-remove");
            titleLabel.getStyleClass().add("task-title");
            dateLabel.getStyleClass().add("task-date");

            textVBox.getChildren().addAll(titleLabel, dateLabel);
            mainHBox.getChildren().addAll(checkBox, textVBox, deleteButton);
            HBox.setHgrow(textVBox, Priority.ALWAYS);
            mainHBox.setAlignment(Pos.CENTER_LEFT);

            checkBox.setOnAction(event -> {
                if (currentTask != null) {
                    try {
                        if (!taskRepository.updateStatus(currentTask.getId(), checkBox.isSelected())) {
                            showAlert(Alert.AlertType.WARNING, "Not Found", "Task no longer exists in database.");
                        }
                        applyFilter();
                    } catch (DataAccessException ex) {
                        showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
                    }
                }
            });

            deleteButton.setOnAction(event -> {
                if (currentTask != null) {
                    try {
                        if (!taskRepository.delete(currentTask.getId())) {
                            showAlert(Alert.AlertType.WARNING, "Not Found", "Task could not be deleted.");
                        }
                        applyFilter();
                    } catch (DataAccessException ex) {
                        showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
                    }
                }
            });
        }

        @Override
        protected void updateItem(Task task, boolean empty) {
            super.updateItem(task, empty);
            currentTask = task;

            if (empty || task == null) {
                setGraphic(null);
            } else {
                titleLabel.setText(task.getTitle());
                checkBox.setSelected(task.isCompleted());
                dateLabel.setText("Updated: " + task.getUpdatedAt().format(DATE_FORMATTER));

                if (task.isCompleted()) {
                    titleLabel.setStyle("-fx-strikethrough: true; -fx-opacity: 0.6;");
                } else {
                    titleLabel.setStyle("-fx-strikethrough: false; -fx-opacity: 1.0;");
                }
                setGraphic(mainHBox);
            }
        }
    }
}
