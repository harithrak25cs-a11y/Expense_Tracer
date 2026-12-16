package com.expensetracker.expensetracer;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Categories {

    public void show() {

        Stage stage = new Stage();
        stage.setTitle("Categories");

        Label title = new Label("Expense Categories");

        ListView<String> categoryList = new ListView<>();

        categoryList.getItems().addAll(
                "Food",
                "Transport",
                "Education",
                "Shopping",
                "Other"
        );

        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(title, categoryList);

        Scene scene = new Scene(root, 400, 350);
        scene.getStylesheets().add(
                getClass().getResource("/style.css").toExternalForm()
        );

        stage.setScene(scene);
        stage.show();
    }
}