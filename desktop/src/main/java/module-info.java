module com.example.workprif243rojusb {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;
    requires static lombok;
    requires mysql.connector.j;
    requires java.sql;
    requires org.hibernate.orm.core;
    requires java.naming;
    requires jakarta.persistence;
    requires jbcrypt;

    opens com.example.workprif243rojusb to javafx.fxml;
    exports com.example.workprif243rojusb;
    opens com.example.workprif243rojusb.fxcontrollers to javafx.fxml;
    exports com.example.workprif243rojusb.fxcontrollers;
    opens com.example.workprif243rojusb.model to javafx.fxml, org.hibernate.orm.core, javafx.base, jakarta.persistence;
    exports com.example.workprif243rojusb.model;
    opens com.example.workprif243rojusb.model.enums to javafx.fxml, org.hibernate.orm.core, javafx.base, jakarta.persistence;
    exports com.example.workprif243rojusb.model.enums;
}