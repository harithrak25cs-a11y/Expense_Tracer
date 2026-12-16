package com.expensetracker.expensetracer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class ExpenseDAO {

    public static void addExpense(
            String name,
            double amount,
            String category,
            LocalDate date) {

        String sql = """
                INSERT INTO expenses
                (expense_name, amount, category, expense_date)
                VALUES (?, ?, ?, ?)
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setDouble(2, amount);
            statement.setString(3, category);
            statement.setDate(
                    4,
                    java.sql.Date.valueOf(date)
            );

            statement.executeUpdate();

            System.out.println(
                    "Expense saved to database!"
            );

        } catch (SQLException e) {

            System.out.println(
                    "Failed to save expense."
            );

            e.printStackTrace();
        }
    }

    // =========================
    // UPDATE EXPENSE
    // =========================

    public static void updateExpense(
            int id,
            String name,
            double amount,
            String category,
            LocalDate date) {

        String sql = """
                UPDATE expenses
                SET expense_name = ?,
                    amount = ?,
                    category = ?,
                    expense_date = ?
                WHERE id = ?
                """;

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(1, name);
            statement.setDouble(2, amount);
            statement.setString(3, category);
            statement.setDate(
                    4,
                    java.sql.Date.valueOf(date)
            );
            statement.setInt(5, id);

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // =========================
    // DELETE EXPENSE
    // =========================

    public static void deleteExpense(int id) {

        String sql =
                "DELETE FROM expenses WHERE id = ?";

        try (
                Connection connection =
                        DatabaseConnection.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}