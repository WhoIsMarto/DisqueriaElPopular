module com.disqueria {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.disqueria.controller to javafx.fxml;
    exports com.disqueria;

}
