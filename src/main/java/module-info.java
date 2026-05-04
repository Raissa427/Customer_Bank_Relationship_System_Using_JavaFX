module day13.javafx.customer_bank_relationship_system_ui {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;

    opens day13.javafx.customer_bank_relationship_system_ui to javafx.fxml;
    opens day13.javafx.customer_bank_relationship_system_ui.controller to javafx.fxml;
    opens day13.javafx.customer_bank_relationship_system_ui.model to javafx.base;

    exports day13.javafx.customer_bank_relationship_system_ui;
    exports day13.javafx.customer_bank_relationship_system_ui.controller;
    exports day13.javafx.customer_bank_relationship_system_ui.model;
    exports day13.javafx.customer_bank_relationship_system_ui.service;
    exports day13.javafx.customer_bank_relationship_system_ui.exception;
    exports day13.javafx.customer_bank_relationship_system_ui.util;
}
