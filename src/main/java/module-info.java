module com.expensetracker.expensetracer {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.expensetracker.expensetracer to javafx.fxml;
    exports com.expensetracker.expensetracer;
}