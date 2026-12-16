package com.expensetracker.expensetracer;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Reports {

    private ComboBox<String> monthBox;
    private ComboBox<Integer> yearBox;

    private Label totalLabel;
    private Label countLabel;

    private TextArea categoryArea;
    private PieChart categoryChart;

    public void show() {

        Stage stage = new Stage();

        Label title = new Label("Expense Reports");
        title.getStyleClass().add("title");

        Label subtitle = new Label(
                "View monthly expenses and category-wise spending"
        );
        subtitle.getStyleClass().add("subtitle");

        monthBox = new ComboBox<>();
        monthBox.getItems().addAll(
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        );

        yearBox = new ComboBox<>();
        for (int year = 2024; year <= 2035; year++) {
            yearBox.getItems().add(year);
        }

        monthBox.setValue("October");
        yearBox.setValue(2026);

        monthBox.setOnAction(e -> loadReport());
        yearBox.setOnAction(e -> loadReport());

        HBox filters = new HBox(15, monthBox, yearBox);
        filters.setAlignment(Pos.CENTER);

        totalLabel = new Label("₹0.00");
        totalLabel.getStyleClass().add("report-value");

        countLabel = new Label("0 expenses");
        countLabel.getStyleClass().add("report-value-small");

        VBox totalCard = new VBox(
                8,
                new Label("Total Expense"),
                totalLabel
        );
        totalCard.getStyleClass().add("report-card");

        VBox countCard = new VBox(
                8,
                new Label("Number of Expenses"),
                countLabel
        );
        countCard.getStyleClass().add("report-card");

        HBox summaryCards = new HBox(20, totalCard, countCard);
        summaryCards.setAlignment(Pos.CENTER);

        Label categoryTitle = new Label("Category Summary");
        categoryTitle.getStyleClass().add("report-section-title");

        categoryArea = new TextArea();
        categoryArea.setEditable(false);
        categoryArea.setPrefHeight(180);

        categoryChart = new PieChart();
        categoryChart.setTitle("Spending by Category");
        categoryChart.setPrefHeight(300);

        HBox categorySection = new HBox(
                30,
                categoryArea,
                categoryChart
        );

        categorySection.setAlignment(Pos.CENTER);

        VBox root = new VBox(
                20,
                title,
                subtitle,
                filters,
                summaryCards,
                categoryTitle,
                categorySection
        );

        root.setPadding(new Insets(30));
        root.getStyleClass().add("form-root");

        loadReport();

        Scene scene = new Scene(root, 950, 650);

        scene.getStylesheets().add(
                getClass()
                        .getResource("/style.css")
                        .toExternalForm()
        );

        stage.setTitle("Expense Reports");
        stage.setScene(scene);
        stage.show();
    }

    private void loadReport() {

        int month = monthBox.getSelectionModel().getSelectedIndex() + 1;
        int year = yearBox.getValue();

        loadSummary(month, year);
        loadCategories(month, year);
    }

    private void loadSummary(int month, int year) {

        String totalSql =
                "SELECT COALESCE(SUM(amount),0) " +
                        "FROM expenses " +
                        "WHERE MONTH(expense_date)=? " +
                        "AND YEAR(expense_date)=?";

        String countSql =
                "SELECT COUNT(*) " +
                        "FROM expenses " +
                        "WHERE MONTH(expense_date)=? " +
                        "AND YEAR(expense_date)=?";

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            PreparedStatement totalStatement =
                    connection.prepareStatement(totalSql);

            totalStatement.setInt(1, month);
            totalStatement.setInt(2, year);

            ResultSet totalResult =
                    totalStatement.executeQuery();

            if (totalResult.next()) {
                totalLabel.setText(
                        String.format(
                                "₹%.2f",
                                totalResult.getDouble(1)
                        )
                );
            }

            PreparedStatement countStatement =
                    connection.prepareStatement(countSql);

            countStatement.setInt(1, month);
            countStatement.setInt(2, year);

            ResultSet countResult =
                    countStatement.executeQuery();

            if (countResult.next()) {
                countLabel.setText(
                        countResult.getInt(1) + " expenses"
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadCategories(int month, int year) {

        categoryArea.clear();
        categoryChart.getData().clear();

        String sql =
                "SELECT category, SUM(amount) " +
                        "FROM expenses " +
                        "WHERE MONTH(expense_date)=? " +
                        "AND YEAR(expense_date)=? " +
                        "GROUP BY category " +
                        "ORDER BY SUM(amount) DESC";

        ObservableList<PieChart.Data> chartData =
                FXCollections.observableArrayList();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, month);
            statement.setInt(2, year);

            ResultSet result = statement.executeQuery();

            while (result.next()) {

                String category = result.getString(1);
                double amount = result.getDouble(2);

                categoryArea.appendText(
                        category + " : ₹" +
                                String.format("%.2f", amount) +
                                "\n"
                );

                chartData.add(
                        new PieChart.Data(
                                category,
                                amount
                        )
                );
            }

            categoryChart.setData(chartData);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}