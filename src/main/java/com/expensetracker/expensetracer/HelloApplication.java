package com.expensetracker.expensetracer;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class HelloApplication extends Application {

    public static double totalExpense = 0;

    public static List<String> expenseList =
            new ArrayList<>();

    @Override
    public void start(Stage stage) {

        // =========================
        // MENU BAR
        // =========================

        MenuBar menuBar = new MenuBar();

        Menu fileMenu = new Menu("File");
        MenuItem exportItem = new MenuItem("Export Expenses");

        exportItem.setOnAction(e ->
                CSVExporter.exportExpenses(stage)
        );

        fileMenu.getItems().add(exportItem);

        MenuItem addExpenseMenu =
                new MenuItem("Add Expense");

        MenuItem exitMenu =
                new MenuItem("Exit");

        fileMenu.getItems().addAll(
                addExpenseMenu,
                new SeparatorMenuItem(),
                exitMenu
        );

        Menu viewMenu = new Menu("View");

        MenuItem dashboardMenu =
                new MenuItem("Dashboard");

        MenuItem allExpensesMenu =
                new MenuItem("All Expenses");

        MenuItem categoriesMenu =
                new MenuItem("Categories");

        viewMenu.getItems().addAll(
                dashboardMenu,
                allExpensesMenu,
                categoriesMenu
        );

        Menu reportsMenu = new Menu("Reports");

        MenuItem expenseReportsMenu =
                new MenuItem("Expense Reports");

        reportsMenu.getItems().add(
                expenseReportsMenu
        );

        Menu helpMenu = new Menu("Help");

        MenuItem aboutMenu =
                new MenuItem("About");

        helpMenu.getItems().add(
                aboutMenu
        );

        menuBar.getMenus().addAll(
                fileMenu,
                viewMenu,
                reportsMenu,
                helpMenu
        );

        // =========================
        // HEADER
        // =========================

        Label title =
                new Label("Expense Tracker");

        title.getStyleClass().add("title");

        Label subtitle =
                new Label("Track and manage your expenses easily");

        subtitle.getStyleClass().add("subtitle");

        VBox header =
                new VBox(8);

        header.setAlignment(Pos.CENTER);

        header.getChildren().addAll(
                title,
                subtitle
        );

        // =========================
        // DATABASE VALUES
        // =========================

        double total =
                getTotalExpense();

        int count =
                getExpenseCount();

        double thisMonth =
                getCurrentMonthExpense();

        // =========================
        // CARD 1
        // =========================

        Label totalHeading =
                new Label("TOTAL EXPENSE");

        totalHeading.getStyleClass().add(
                "card-heading"
        );

        Label totalValue =
                new Label(
                        String.format(
                                "₹%.2f",
                                total
                        )
                );

        totalValue.getStyleClass().add(
                "card-value"
        );

        VBox totalCard =
                new VBox(12);

        totalCard.getStyleClass().add(
                "summary-card"
        );

        totalCard.setAlignment(
                Pos.CENTER
        );

        totalCard.getChildren().addAll(
                totalHeading,
                totalValue
        );

        // =========================
        // CARD 2
        // =========================

        Label countHeading =
                new Label("NUMBER OF EXPENSES");

        countHeading.getStyleClass().add(
                "card-heading"
        );

        Label countValue =
                new Label(
                        String.valueOf(count)
                );

        countValue.getStyleClass().add(
                "card-value"
        );

        VBox countCard =
                new VBox(12);

        countCard.getStyleClass().add(
                "summary-card"
        );

        countCard.setAlignment(
                Pos.CENTER
        );

        countCard.getChildren().addAll(
                countHeading,
                countValue
        );

        // =========================
        // CARD 3
        // =========================

        Label monthHeading =
                new Label("THIS MONTH");

        monthHeading.getStyleClass().add(
                "card-heading"
        );

        Label monthValue =
                new Label(
                        String.format(
                                "₹%.2f",
                                thisMonth
                        )
                );

        monthValue.getStyleClass().add(
                "card-value"
        );

        VBox monthCard =
                new VBox(12);

        monthCard.getStyleClass().add(
                "summary-card"
        );

        monthCard.setAlignment(
                Pos.CENTER
        );

        monthCard.getChildren().addAll(
                monthHeading,
                monthValue
        );

        // =========================
        // SUMMARY AREA
        // =========================

        HBox summaryBox =
                new HBox(20);

        summaryBox.setAlignment(
                Pos.CENTER
        );

        summaryBox.getChildren().addAll(
                totalCard,
                countCard,
                monthCard
        );

        // =========================
        // BUTTONS
        // =========================

        Button addExpenseButton =
                new Button("＋  Add Expense");

        addExpenseButton.getStyleClass().add(
                "primary-button"
        );

        Button viewExpensesButton =
                new Button("▣  View Expenses");

        viewExpensesButton.getStyleClass().add(
                "secondary-button"
        );

        HBox buttonBox =
                new HBox(15);

        buttonBox.setAlignment(
                Pos.CENTER
        );

        buttonBox.getChildren().addAll(
                addExpenseButton,
                viewExpensesButton
        );

        // =========================
        // BUTTON ACTIONS
        // =========================

        addExpenseButton.setOnAction(e -> {

            AddExpense addExpenseScreen =
                    new AddExpense(totalValue);

            addExpenseScreen.show();
        });

        viewExpensesButton.setOnAction(e -> {

            ViewExpenses viewExpensesScreen =
                    new ViewExpenses();

            viewExpensesScreen.show();
        });

        // =========================
        // DASHBOARD
        // =========================

        VBox dashboard =
                new VBox(30);

        dashboard.setPadding(
                new Insets(45, 50, 45, 50)
        );

        dashboard.setAlignment(
                Pos.TOP_CENTER
        );

        dashboard.getChildren().addAll(
                header,
                summaryBox,
                buttonBox
        );

        // =========================
        // MAIN LAYOUT
        // =========================

        BorderPane root =
                new BorderPane();

        root.getStyleClass().add(
                "dashboard-root"
        );

        root.setTop(menuBar);
        root.setCenter(dashboard);

        // =========================
        // MENU ACTIONS
        // =========================

        addExpenseMenu.setOnAction(e -> {

            AddExpense addExpenseScreen =
                    new AddExpense(totalValue);

            addExpenseScreen.show();
        });

        exitMenu.setOnAction(e ->
                stage.close()
        );

        dashboardMenu.setOnAction(e ->
                root.setCenter(dashboard)
        );

        allExpensesMenu.setOnAction(e -> {

            ViewExpenses viewExpensesScreen =
                    new ViewExpenses();

            viewExpensesScreen.show();
        });

        categoriesMenu.setOnAction(e -> {

            Categories categoriesScreen =
                    new Categories();

            categoriesScreen.show();
        });

        expenseReportsMenu.setOnAction(e -> {

            Reports reportsScreen =
                    new Reports();

            reportsScreen.show();
        });

        aboutMenu.setOnAction(e -> {

            Alert alert =
                    new Alert(
                            Alert.AlertType.INFORMATION
                    );

            alert.setTitle("About");
            alert.setHeaderText(
                    "Expense Tracker"
            );

            alert.setContentText(
                    "Expense Tracker\n"
                            + "JavaFX + JDBC + MySQL"
            );

            alert.showAndWait();
        });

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

        stage.setTitle(
                "Expense Tracker"
        );

        stage.setScene(scene);
        stage.show();
    }

    // =========================
    // TOTAL EXPENSE
    // =========================

    private double getTotalExpense() {

        String sql =
                "SELECT COALESCE(SUM(amount), 0) "
                        + "AS total FROM expenses";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getDouble("total");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =========================
    // EXPENSE COUNT
    // =========================

    private int getExpenseCount() {

        String sql =
                "SELECT COUNT(*) AS total_count "
                        + "FROM expenses";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getInt(
                        "total_count"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // =========================
    // CURRENT MONTH
    // =========================

    private double getCurrentMonthExpense() {

        String sql =
                "SELECT COALESCE(SUM(amount), 0) "
                        + "AS total "
                        + "FROM expenses "
                        + "WHERE MONTH(expense_date) = "
                        + "MONTH(CURRENT_DATE()) "
                        + "AND YEAR(expense_date) = "
                        + "YEAR(CURRENT_DATE())";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getDouble(
                        "total"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    public static void main(String[] args) {
        launch();
    }
}