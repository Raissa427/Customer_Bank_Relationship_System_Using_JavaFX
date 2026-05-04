module day13.javafx.customer_bank_relationship_system_ui {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    opens day13.javafx.customer_bank_relationship_system_ui to javafx.fxml;
    exports day13.javafx.customer_bank_relationship_system_ui;
}