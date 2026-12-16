package com.expensetracker.expensetracer;

import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CSVExporter {

    public static void exportExpenses(Stage stage) {

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Export Expenses");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "CSV Files", "*.csv"
                )
        );

        fileChooser.setInitialFileName("expenses.csv");

        File file = fileChooser.showSaveDialog(stage);

        if (file == null) {
            return;
        }

        String sql =
                "SELECT id, expense_name, amount, category, expense_date " +
                        "FROM expenses ORDER BY expense_date DESC";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet result =
                        statement.executeQuery();

                FileWriter writer =
                        new FileWriter(file)
        ) {

            writer.write(
                    "ID,Expense Name,Amount,Category,Date\n"
            );

            while (result.next()) {

                writer.write(
                        result.getInt("id") + "," +
                                "\"" + result.getString("expense_name") + "\"," +
                                result.getDouble("amount") + "," +
                                "\"" + result.getString("category") + "\"," +
                                result.getDate("expense_date") + "\n"
                );
            }

            writer.flush();

            System.out.println(
                    "Expenses exported successfully."
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
