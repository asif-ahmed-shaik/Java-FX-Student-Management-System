import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Optional;

public class StudentManagementApp extends Application {

    private static final String FILE_NAME = "students.csv";
    private static final String REPORT_FILE = "student_report.txt";
    private static final double LOW_CGPA = 5.0;

    private final ObservableList<Student> masterData = FXCollections.observableArrayList();
    private final Label summaryLabel = new Label();
    private final Label statusLabel = new Label("Ready");

    private TextField rollField, nameField, emailField, cgpaField, searchField;
    private ComboBox<String> deptBox, yearBox, filterBox;
    private TableView<Student> table;
    private FilteredList<Student> filteredData;

    @Override
    public void start(Stage stage) {
        loadFromFile();

        // --- Title ---
        Label title = new Label("Student Management System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a3c6e;");

        // --- Input Form ---
        rollField = new TextField();
        rollField.setPromptText("e.g., 24A91A0501");
        nameField = new TextField();
        nameField.setPromptText("Full name");
        emailField = new TextField();
        emailField.setPromptText("name@example.com");
        cgpaField = new TextField();
        cgpaField.setPromptText("0.00 - 10.00");

        deptBox = new ComboBox<>(FXCollections.observableArrayList(
                "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"));
        deptBox.setValue("CSE");
        yearBox = new ComboBox<>(FXCollections.observableArrayList("I", "II", "III", "IV"));
        yearBox.setValue("II");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.addRow(0, new Label("Roll No:"), rollField, new Label("Name:"), nameField,
                new Label("Email:"), emailField);
        form.addRow(1, new Label("Department:"), deptBox, new Label("Year:"), yearBox,
                new Label("CGPA:"), cgpaField);

        // --- Action Buttons ---
        Button addBtn = new Button("Add Student");
        Button updateBtn = new Button("Update Selected");
        Button deleteBtn = new Button("Delete Selected");
        Button clearBtn = new Button("Clear Form");
        Button exportBtn = new Button("Export Report");
        addBtn.setOnAction(e -> handleAdd());
        updateBtn.setOnAction(e -> handleUpdate());
        deleteBtn.setOnAction(e -> handleDelete());
        clearBtn.setOnAction(e -> clearForm());
        exportBtn.setOnAction(e -> exportReport());
        HBox buttonBar = new HBox(10, addBtn, updateBtn, deleteBtn, clearBtn, exportBtn);
        buttonBar.setPadding(new Insets(0, 10, 10, 10));

        // --- Search + Department Filter ---
        searchField = new TextField();
        searchField.setPromptText("Search by name or roll no");
        searchField.setPrefWidth(260);
        filterBox = new ComboBox<>(FXCollections.observableArrayList(
                "All", "CSE", "IT", "ECE", "EEE", "MECH", "CIVIL"));
        filterBox.setValue("All");
        HBox searchBar = new HBox(10, new Label("Search:"), searchField,
                new Label("Department:"), filterBox);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(5, 10, 5, 10));

        // --- TableView (Filtered + Sortable) ---
        filteredData = new FilteredList<>(masterData, s -> true);
        SortedList<Student> sortedData = new SortedList<>(filteredData);
        table = new TableView<>(sortedData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());

        TableColumn<Student, String> rollCol = new TableColumn<>("Roll No");
        rollCol.setCellValueFactory(new PropertyValueFactory<>("rollNo"));
        rollCol.setPrefWidth(140);
        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(230);
        TableColumn<Student, String> deptCol = new TableColumn<>("Department");
        deptCol.setCellValueFactory(new PropertyValueFactory<>("department"));
        deptCol.setPrefWidth(120);
        TableColumn<Student, String> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));
        yearCol.setPrefWidth(70);
        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(310);
        TableColumn<Student, Double> cgpaCol = new TableColumn<>("CGPA");
        cgpaCol.setCellValueFactory(new PropertyValueFactory<>("cgpa"));
        cgpaCol.setPrefWidth(100);
        table.getColumns().addAll(rollCol, nameCol, deptCol, yearCol, emailCol, cgpaCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Selecting a row loads it into the form for editing
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldS, newS) -> {
            if (newS != null) fillForm(newS);
        });

        // Live search and department filter (does not touch the file)
        searchField.textProperty().addListener((obs, oldV, newV) -> applyFilter());
        filterBox.setOnAction(e -> applyFilter());

        // --- Bottom Summary Bar ---
        updateSummary();
        statusLabel.setStyle("-fx-text-fill: #555555;");
        VBox bottomBar = new VBox(4, summaryLabel, statusLabel);
        bottomBar.setPadding(new Insets(8, 10, 5, 10));

        VBox root = new VBox(8, title, form, buttonBar, searchBar, table, bottomBar);
        root.setPadding(new Insets(12));

        stage.setTitle("Student Management System");
        stage.setScene(new Scene(root, 1000, 640));
        stage.show();
    }

    // ---------------------- Button handlers ----------------------

    private void handleAdd() {
        Student s = readForm(null);
        if (s == null) return;
        masterData.add(s);
        appendToFile(s);
        updateSummary();
        clearForm();
        setStatus("Added: " + s.getName() + " (" + s.getRollNo() + ")");
    }

    private void handleUpdate() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a student from the table to update.");
            return;
        }
        Student updated = readForm(selected);
        if (updated == null) return;
        masterData.set(masterData.indexOf(selected), updated);
        saveAllToFile();
        updateSummary();
        clearForm();
        setStatus("Updated: " + updated.getName() + " (" + updated.getRollNo() + ")");
    }

    private void handleDelete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a student from the table to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + selected.getName() + " (" + selected.getRollNo() + ")?",
                ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            masterData.remove(selected);
            saveAllToFile();
            updateSummary();
            clearForm();
            setStatus("Deleted: " + selected.getName());
        }
    }

    // ---------------------- Form helpers ----------------------

    // Validates the form; returns a Student or null (after showing an error)
    // 'editing' is the record being updated (so its own roll no is not a duplicate)
    private Student readForm(Student editing) {
        String roll = rollField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String cgpaText = cgpaField.getText().trim();

        if (roll.isEmpty() || name.isEmpty() || email.isEmpty() || cgpaText.isEmpty()) {
            showError("All fields are required.");
            return null;
        }
        if (!roll.matches("[A-Z0-9]+")) {
            showError("Roll No may contain only letters and digits.");
            return null;
        }
        if (!name.matches("[A-Za-z .]+")) {
            showError("Name may contain only letters, spaces and dots.");
            return null;
        }
        if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            showError("Enter a valid email address.");
            return null;
        }
        double cgpa;
        try {
            cgpa = Double.parseDouble(cgpaText);
        } catch (NumberFormatException ex) {
            showError("Enter a valid numeric CGPA.");
            return null;
        }
        if (cgpa < 0.0 || cgpa > 10.0) {
            showError("CGPA must be between 0 and 10.");
            return null;
        }
        for (Student s : masterData) {
            if (s != editing && s.getRollNo().equals(roll)) {
                showError("A student with Roll No " + roll + " already exists.");
                return null;
            }
        }
        return new Student(roll, name, deptBox.getValue(), yearBox.getValue(), email, cgpa);
    }

    private void fillForm(Student s) {
        rollField.setText(s.getRollNo());
        nameField.setText(s.getName());
        emailField.setText(s.getEmail());
        cgpaField.setText(String.valueOf(s.getCgpa()));
        deptBox.setValue(s.getDepartment());
        yearBox.setValue(s.getYear());
    }

    private void clearForm() {
        rollField.clear();
        nameField.clear();
        emailField.clear();
        cgpaField.clear();
        deptBox.setValue("CSE");
        yearBox.setValue("II");
        table.getSelectionModel().clearSelection();
    }

    private void applyFilter() {
        String query = searchField.getText().trim().toLowerCase();
        String dept = filterBox.getValue();
        filteredData.setPredicate(s ->
                (dept.equals("All") || s.getDepartment().equals(dept))
                && (query.isEmpty()
                    || s.getName().toLowerCase().contains(query)
                    || s.getRollNo().toLowerCase().contains(query)));
    }

    // ---------------------- File Handling ----------------------

    // Read all records at startup (malformed lines are skipped)
    private void loadFromFile() {
        Path path = Paths.get(FILE_NAME);
        if (!Files.exists(path)) return;
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    masterData.add(Student.fromCSV(line));
                } catch (IllegalArgumentException ex) {
                    System.err.println("Skipping bad line: " + line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading file: " + e.getMessage());
        }
    }

    // Append one new record
    private void appendToFile(Student s) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_NAME),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(s.toCSV());
            writer.newLine();
        } catch (IOException e) {
            showError("Could not write to " + FILE_NAME + ": " + e.getMessage());
        }
    }

    // Rewrite the whole file after an update or delete
    private void saveAllToFile() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(FILE_NAME))) {
            for (Student s : masterData) {
                writer.write(s.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            showError("Could not update " + FILE_NAME + ": " + e.getMessage());
        }
    }

    // Export a readable text report
    private void exportReport() {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(REPORT_FILE))) {
            writer.write("STUDENT REPORT  -  Generated on " + LocalDate.now());
            writer.newLine();
            writer.write("=".repeat(86));
            writer.newLine();
            writer.write(String.format("%-14s %-22s %-8s %-5s %-6s %s",
                    "Roll No", "Name", "Dept", "Year", "CGPA", "Email"));
            writer.newLine();
            for (Student s : masterData) {
                writer.write(String.format("%-14s %-22s %-8s %-5s %-6.2f %s",
                        s.getRollNo(), s.getName(), s.getDepartment(),
                        s.getYear(), s.getCgpa(), s.getEmail()));
                writer.newLine();
            }
            writer.write("=".repeat(86));
            writer.newLine();
            writer.write(summaryLabel.getText());
            writer.newLine();
            setStatus("Report exported to " + REPORT_FILE);
        } catch (IOException e) {
            showError("Could not export report: " + e.getMessage());
        }
    }

    // ---------------------- Summary & dialogs ----------------------

    private void updateSummary() {
        int total = masterData.size();
        if (total == 0) {
            summaryLabel.setText("Total Students: 0 | Average CGPA: -- | Topper: --");
            summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #1a3c6e;");
            return;
        }
        double avg = masterData.stream().mapToDouble(Student::getCgpa).average().orElse(0);
        Student top = masterData.stream()
                .max(Comparator.comparingDouble(Student::getCgpa)).get();
        long low = masterData.stream().filter(s -> s.getCgpa() < LOW_CGPA).count();

        String text = String.format("Total Students: %d | Average CGPA: %.2f | Topper: %s (%.2f)",
                total, avg, top.getName(), top.getCgpa());
        if (low > 0) {
            text += String.format(" | [ALERT: %d below %.1f CGPA]", low, LOW_CGPA);
            summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: red;");
        } else {
            summaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: green;");
        }
        summaryLabel.setText(text);
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
