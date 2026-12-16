package com.expensetracker.expensetracer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AddExpense {

    private Label totalLabel;

    public AddExpense(Label totalLabel) {
        this.totalLabel = totalLabel;
    }

    public void show() {

        Stage stage = new Stage();
        stage.setTitle("Add Expense");

        // =========================
        // TITLE
        // =========================

        Label title =
                new Label("Add New Expense");

        title.getStyleClass().add(
                "form-title"
        );

        Label subtitle =
                new Label(
                        "Enter the details of your expense"
                );

        subtitle.getStyleClass().add(
                "form-subtitle"
        );

        VBox header =
                new VBox(6);

        header.setAlignment(
                Pos.CENTER
        );

        header.getChildren().addAll(
                title,
                subtitle
        );

        // =========================
        // EXPENSE NAME
        // =========================

        Label nameLabel =
                new Label("Expense Name");

        nameLabel.getStyleClass().add(
                "form-label"
        );

        TextField nameField =
                new TextField();

        nameField.setPromptText(
                "Example: Lunch"
        );

        // =========================
        // AMOUNT
        // =========================

        Label amountLabel =
                new Label("Amount");

        amountLabel.getStyleClass().add(
                "form-label"
        );

        TextField amountField =
                new TextField();

        amountField.setPromptText(
                "Example: 250.00"
        );

        // =========================
        // CATEGORY
        // =========================

        Label categoryLabel =
                new Label("Category");

        categoryLabel.getStyleClass().add(
                "form-label"
        );

        ComboBox<String> categoryBox =
                new ComboBox<>();

        categoryBox.getItems().addAll(
                "Food",
                "Transport",
                "Education",
                "Shopping",
                "Other"
        );

        categoryBox.setPromptText(
                "Select category"
        );

        // =========================
        // DATE
        // =========================

        Label dateLabel =
                new Label("Date");

        dateLabel.getStyleClass().add(
                "form-label"
        );

        DatePicker datePicker =
                new DatePicker();

        datePicker.setPromptText(
                "Select date"
        );

        // =========================
        // FORM GRID
        // =========================

        GridPane form =
                new GridPane();

        form.setHgap(15);
        form.setVgap(15);

        form.setAlignment(
                Pos.CENTER
        );

        form.add(
                nameLabel,
                0,
                0
        );

        form.add(
                nameField,
                1,
                0
        );

        form.add(
                amountLabel,
                0,
                1
        );

        form.add(
                amountField,
                1,
                1
        );

        form.add(
                categoryLabel,
                0,
                2
        );

        form.add(
                categoryBox,
                1,
                2
        );

        form.add(
                dateLabel,
                0,
                3
        );

        form.add(
                datePicker,
                1,
                3
        );

        // =========================
        // BUTTONS
        // =========================

        Button saveButton =
                new Button("Save Expense");

        saveButton.getStyleClass().add(
                "primary-button"
        );

        Button clearButton =
                new Button("Clear");

        clearButton.getStyleClass().add(
                "secondary-button"
        );

        HBox buttons =
                new HBox(15);

        buttons.setAlignment(
                Pos.CENTER
        );

        buttons.getChildren().addAll(
                saveButton,
                clearButton
        );

        // =========================
        // CLEAR ACTION
        // =========================

        clearButton.setOnAction(e -> {

            nameField.clear();
            amountField.clear();

            categoryBox.setValue(null);

            datePicker.setValue(null);
        });

        // =========================
        // SAVE ACTION
        // =========================

        saveButton.setOnAction(e -> {

            String name =
                    nameField.getText().trim();

            String amountText =
                    amountField.getText().trim();

            // Check empty fields
            if (name.isEmpty()
                    || amountText.isEmpty()
                    || categoryBox.getValue() == null
                    || datePicker.getValue() == null) {

                showAlert(
                        "Missing Information",
                        "Please fill in all fields."
                );

                return;
            }

            double amount;

            try {

                amount =
                        Double.parseDouble(
                                amountText
                        );

            } catch (NumberFormatException ex) {

                showAlert(
                        "Invalid Amount",
                        "Please enter a valid number."
                );

                return;
            }

            // Check positive amount
            if (amount <= 0) {

                showAlert(
                        "Invalid Amount",
                        "Amount must be greater than zero."
                );

                return;
            }

            String category =
                    categoryBox.getValue();

            String date =
                    String.valueOf(
                            datePicker.getValue()
                    );

            // =========================
            // SAVE TO MYSQL
            // =========================

            ExpenseDAO.addExpense(
                    name,
                    amount,
                    category,
                    datePicker.getValue()
            );

            // Temporary list
            HelloApplication.expenseList.add(
                    name
                            + " | ₹"
                            + amount
                            + " | "
                            + category
                            + " | "
                            + date
            );

            // Update local total
            HelloApplication.totalExpense += amount;

            // Update dashboard amount
            totalLabel.setText(
                    String.format(
                            "₹%.2f",
                            HelloApplication.totalExpense
                    )
            );

            showAlert(
                    "Success",
                    "Expense saved successfully!"
            );

            stage.close();
        });

        // =========================
        // FORM CONTAINER
        // =========================

        VBox formCard =
                new VBox(25);

        formCard.getStyleClass().add(
                "form-card"
        );

        formCard.setAlignment(
                Pos.CENTER
        );

        formCard.getChildren().addAll(
                header,
                form,
                buttons
        );

        // =========================
        // ROOT
        // =========================

        BorderPane root =
                new BorderPane();

        root.getStyleClass().add(
                "form-root"
        );

        root.setCenter(
                formCard
        );

        BorderPane.setMargin(
                formCard,
                new Insets(35)
        );

        // =========================
        // SCENE
        // =========================

        Scene scene =
                new Scene(
                        root,
                        600,
                        520
                );

        scene.getStylesheets().add(
                getClass()
                        .getResource("/style.css")
                        .toExternalForm()
        );

        stage.setScene(scene);
        stage.show();
    }

    // =========================
    // ALERT
    // =========================

    private void showAlert(
            String title,
            String message) {

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}