module com.lassocias {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.lassocias.controller to javafx.fxml;

    exports com.lassocias;
}
