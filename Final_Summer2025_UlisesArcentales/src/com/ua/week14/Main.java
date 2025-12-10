package com.ua.week14;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class Main extends Application {

    private TextField fullNameField;
    private TextField contactField;
    private ComboBox<String> educationBox;
    private DatePicker datePicker;
    private TextField salaryField;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/final_exam_db";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "password";

    @Override
    public void start(Stage stage) {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setAlignment(Pos.TOP_CENTER);

        Label title = new Label("Employment Application");
        title.setFont(Font.font(22));
        grid.add(title, 0, 0, 2, 1);

        Label nameLabel = new Label("Full Name:");
        fullNameField = new TextField();

        Label contactLabel = new Label("Contact Number:");
        contactField = new TextField();

        Label educationLabel = new Label("Highest Education:");
        educationBox = new ComboBox<>();
        educationBox.getItems().addAll("Masters", "Bachelors", "College Diploma");

        Label dateLabel = new Label("Application Date:");
        datePicker = new DatePicker();

        Label salaryLabel = new Label("Expected Salary:");
        salaryField = new TextField();

        Button submitButton = new Button("Submit");
        submitButton.setOnAction(e -> handleSubmit());

        grid.add(nameLabel, 0, 1);
        grid.add(fullNameField, 1, 1);
        grid.add(contactLabel, 0, 2);
        grid.add(contactField, 1, 2);
        grid.add(educationLabel, 0, 3);
        grid.add(educationBox, 1, 3);
        grid.add(dateLabel, 0, 4);
        grid.add(datePicker, 1, 4);
        grid.add(salaryLabel, 0, 5);
        grid.add(salaryField, 1, 5);
        grid.add(submitButton, 1, 6);

        Scene scene = new Scene(grid, 450, 390);
        stage.setScene(scene);
        stage.setTitle("Final Exam Application");
        stage.show();
    }

    private void handleSubmit() {
        String fullName = fullNameField.getText().trim();
        String contact = contactField.getText().trim();
        String education = educationBox.getValue();
        LocalDate date = datePicker.getValue();
        String salaryText = salaryField.getText().trim();

        if (fullName.isEmpty() || contact.isEmpty() || education == null || date == null || salaryText.isEmpty()) {
            alert("All fields are required.");
            return;
        }

        if (!fullName.matches("[A-Za-z ]{1,50}")) {
            alert("Full name must contain only letters and spaces, up to 50 characters.");
            return;
        }

        if (!contact.matches("\\d{10}")) {
            alert("Contact number must be exactly 10 digits.");
            return;
        }

        if (!salaryText.matches("\\d{1,8}\\.\\d{2}")) {
            alert("Salary must be up to 8 digits followed by a decimal and 2 digits.");
            return;
        }

        BigDecimal salary = new BigDecimal(salaryText);

        try {
            int applicantId = insertApplicant(fullName, contact, education, date, salary);
            if (applicantId > 0) {
                insertEmployment(applicantId);
                alert("Application submitted successfully.");
                clearForm();
            } else {
                alert("Unable to save application.");
            }
        } catch (SQLException ex) {
            alert("Database error: " + ex.getMessage());
        }
    }

    private int insertApplicant(String fullName, String contact, String education, LocalDate date, BigDecimal salary) throws SQLException {
        String sql = "INSERT INTO ApplicantTable (full_name, contact_number, highest_education, application_date, expected_salary) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, fullName);
            stmt.setString(2, contact);
            stmt.setString(3, education);
            stmt.setDate(4, java.sql.Date.valueOf(date));
            stmt.setBigDecimal(5, salary);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return 0;
    }

    private void insertEmployment(int applicantId) throws SQLException {
        String sql = "INSERT INTO EmploymentTable (applicant_id, position_title, status) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, applicantId);
            stmt.setString(2, "N/A");
            stmt.setString(3, "Pending");
            stmt.executeUpdate();
        }
    }

    private void clearForm() {
        fullNameField.clear();
        contactField.clear();
        educationBox.getSelectionModel().clearSelection();
        datePicker.setValue(null);
        salaryField.clear();
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
