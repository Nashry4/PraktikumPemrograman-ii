module com.example.module07 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires jdk.jshell;

    opens com.example.module07.controller to javafx.fxml;
    opens com.example.module07.model to javafx.base;
    opens com.example.module07 to javafx.fxml;
    exports com.example.module07;
}