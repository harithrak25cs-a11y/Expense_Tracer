package com.expensetracker.expensetracer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewExpenses {

    private TableView<ExpenseRecord> table;

    private ObservableList<ExpenseRecord> expenseList =
            FXCollections.observableArrayList();

    public void show() {

        Stage stage = new Stage();

        stage.setTitle("All Expenses");

        // =========================
        // TITLE
        // =========================

        Label title =
                new Label("All Expenses");

        title.getStyleClass().add("title");

        Label subtitle =
                new Label(
                        "Search, filter and manage your expenses"
                );

        subtitle.getStyleClass().add(
                "subtitle"
        );

        VBox header =
                new VBox(5);

        header.getChildren().addAll(
                title,
                subtitle
        );

        // =========================
        // SEARCH
        // =========================

        TextField searchField =
                new TextField();

        searchField.setPromptText(
                "Search expense name..."
        );

        searchField.getStyleClass().add(
                "search-field"
        );

        // =========================
        // CATEGORY FILTER
        // =========================

        ComboBox<String> categoryFilter =
                new ComboBox<>();

        categoryFilter.getItems().addAll(
                "All Categories",
                "Food",
                "Transport",
                "Education",
                "Shopping",
                "Other"
        );

        categoryFilter.setValue(
                "All Categories"
        );

        categoryFilter.getStyleClass().add(
                "filter-box"
        );

        HBox filterBox =
                new HBox(15);

        filterBox.setAlignment(
                Pos.CENTER_LEFT
        );

        filterBox.getChildren().addAll(
                searchField,
                categoryFilter
        );

        // =========================
        // TABLE
        // =========================

        table =
                new TableView<>();

        TableColumn<ExpenseRecord, Integer> idColumn =
                new TableColumn<>("ID");

        idColumn.setCellValueFactory(
                new PropertyValueFactory<>("id")
        );

        TableColumn<ExpenseRecord, String> nameColumn =
                new TableColumn<>("Expense Name");

        nameColumn.setCellValueFactory(
                new PropertyValueFactory<>("name")
        );

        TableColumn<ExpenseRecord, Double> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(
                new PropertyValueFactory<>("amount")
        );

        TableColumn<ExpenseRecord, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(
                new PropertyValueFactory<>("category")
        );

        TableColumn<ExpenseRecord, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(
                new PropertyValueFactory<>("date")
        );

        table.getColumns().addAll(
                idColumn,
                nameColumn,
                amountColumn,
                categoryColumn,
                dateColumn
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );

        // =========================
        // LOAD DATA
        // =========================

        loadExpenses();

        // =========================
        // SEARCH
        // =========================

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) ->
                        filterExpenses(
                                newValue,
                                categoryFilter.getValue()
                        )
        );

        categoryFilter.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        filterExpenses(
                                searchField.getText(),
                                newValue
                        )
        );

        // =========================
        // EDIT BUTTON
        // =========================

        Button editButton =
                new Button("Edit");

        editButton.getStyleClass().add(
                "primary-button"
        );

        editButton.setOnAction(e -> {

            ExpenseRecord selected =
                    table.getSelectionModel()
                            .getSelectedItem();

            if (selected == null) {

                showAlert(
                        "Select Expense",
                        "Please select an expense to edit."
                );

                return;
            }

            showEditDialog(
                    selected,
                    stage
            );
        });

        // =========================
        // DELETE BUTTON
        // =========================

        Button deleteButton =
                new Button("Delete");

        deleteButton.getStyleClass().add(
                "delete-button"
        );

        deleteButton.setOnAction(e -> {

            ExpenseRecord selected =
                    table.getSelectionModel()
                            .getSelectedItem();

            if (selected == null) {

                showAlert(
                        "Select Expense",
                        "Please select an expense to delete."
                );

                return;
            }

            Alert confirmation =
                    new Alert(
                            Alert.AlertType.CONFIRMATION
                    );

            confirmation.setTitle(
                    "Delete Expense"
            );

            confirmation.setHeaderText(
                    "Delete selected expense?"
            );

            confirmation.setContentText(
                    selected.getName()
                            + " - ₹"
                            + selected.getAmount()
            );

            confirmation.showAndWait()
                    .ifPresent(response -> {

                        if (response ==
                                ButtonType.OK) {

                            ExpenseDAO.deleteExpense(
                                    selected.getId()
                            );

                            loadExpenses();

                            showAlert(
                                    "Deleted",
                                    "Expense deleted successfully."
                            );
                        }
                    });
        });

        // =========================
        // CLOSE BUTTON
        // =========================

        Button closeButton =
                new Button("Close");

        closeButton.getStyleClass().add(
                "secondary-button"
        );

        closeButton.setOnAction(
                e -> stage.close()
        );

        HBox buttons =
                new HBox(12);

        buttons.setAlignment(
                Pos.CENTER_RIGHT
        );

        buttons.getChildren().addAll(
                editButton,
                deleteButton,
                closeButton
        );

        // =========================
        // ROOT
        // =========================

        VBox content =
                new VBox(20);

        content.setPadding(
                new Insets(25)
        );

        content.getChildren().addAll(
                header,
                filterBox,
                table,
                buttons
        );

        BorderPane root =
                new BorderPane();

        root.getStyleClass().add(
                "dashboard-root"
        );

        root.setCenter(content);

        // =========================
        // SCENE
        // =========================

        Scene scene =
                new Scene(
                        root,
                        900,
                        600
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
    // LOAD EXPENSES
    // =========================

    private void loadExpenses() {

        expenseList.clear();

        String sql =
                "SELECT id, expense_name, amount, "
                        + "category, expense_date "
                        + "FROM expenses "
                        + "ORDER BY expense_date DESC";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            while (resultSet.next()) {

                ExpenseRecord expense =
                        new ExpenseRecord(
                                resultSet.getInt("id"),
                                resultSet.getString(
                                        "expense_name"
                                ),
                                resultSet.getDouble(
                                        "amount"
                                ),
                                resultSet.getString(
                                        "category"
                                ),
                                resultSet.getDate(
                                        "expense_date"
                                ).toString()
                        );

                expenseList.add(expense);
            }

            table.setItems(
                    FXCollections.observableArrayList(
                            expenseList
                    )
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // FILTER
    // =========================

    private void filterExpenses(
            String search,
            String category) {

        ObservableList<ExpenseRecord> filtered =
                FXCollections.observableArrayList();

        String searchText =
                search == null
                        ? ""
                        : search.toLowerCase().trim();

        for (ExpenseRecord expense :
                expenseList) {

            boolean matchesSearch =
                    expense.getName()
                            .toLowerCase()
                            .contains(searchText);

            boolean matchesCategory =
                    category == null
                            || category.equals(
                            "All Categories"
                    )
                            || expense.getCategory()
                            .equals(category);

            if (matchesSearch
                    && matchesCategory) {

                filtered.add(expense);
            }
        }

        table.setItems(filtered);
    }

    // =========================
    // EDIT DIALOG
    // =========================

    private void showEditDialog(
            ExpenseRecord expense,
            Stage parentStage) {

        Dialog<ButtonType> dialog =
                new Dialog<>();

        dialog.setTitle("Edit Expense");

        TextField nameField =
                new TextField(
                        expense.getName()
                );

        TextField amountField =
                new TextField(
                        String.valueOf(
                                expense.getAmount()
                        )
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

        categoryBox.setValue(
                expense.getCategory()
        );

        DatePicker datePicker =
                new DatePicker(
                        java.time.LocalDate.parse(
                                expense.getDate()
                        )
                );

        VBox form =
                new VBox(12);

        form.setPadding(
                new Insets(20)
        );

        form.getChildren().addAll(
                new Label("Expense Name"),
                nameField,
                new Label("Amount"),
                amountField,
                new Label("Category"),
                categoryBox,
                new Label("Date"),
                datePicker
        );

        dialog.getDialogPane()
                .setContent(form);

        ButtonType updateButton =
                new ButtonType(
                        "Update",
                        ButtonBar.ButtonData.OK_DONE
                );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        updateButton,
                        ButtonType.CANCEL
                );

        dialog.showAndWait()
                .ifPresent(result -> {

                    if (result == updateButton) {

                        try {

                            double amount =
                                    Double.parseDouble(
                                            amountField
                                                    .getText()
                                                    .trim()
                                    );

                            if (amount <= 0) {

                                showAlert(
                                        "Invalid Amount",
                                        "Amount must be greater than zero."
                                );

                                return;
                            }

                            ExpenseDAO.updateExpense(
                                    expense.getId(),
                                    nameField
                                            .getText()
                                            .trim(),
                                    amount,
                                    categoryBox
                                            .getValue(),
                                    datePicker
                                            .getValue()
                            );

                            loadExpenses();

                            showAlert(
                                    "Updated",
                                    "Expense updated successfully."
                            );

                        } catch (
                                NumberFormatException ex) {

                            showAlert(
                                    "Invalid Amount",
                                    "Please enter a valid amount."
                            );
                        }
                    }
                });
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