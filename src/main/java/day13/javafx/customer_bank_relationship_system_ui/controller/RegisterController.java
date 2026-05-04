package day13.javafx.customer_bank_relationship_system_ui.controller;

import day13.javafx.customer_bank_relationship_system_ui.exception.DuplicateCustomerException;
import day13.javafx.customer_bank_relationship_system_ui.model.Customer;
import day13.javafx.customer_bank_relationship_system_ui.service.BankManager;
import day13.javafx.customer_bank_relationship_system_ui.util.BankLogger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;
    @FXML private Button registerBtn;
    @FXML private Button goToLoginBtn;
    @FXML private Button backToLoginBtn;

    private final BankManager bank = BankManager.getInstance();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);
        goToLoginBtn.setVisible(false);
        goToLoginBtn.setManaged(false);
    }

    @FXML
    private void handleRegister() {
        errorLabel.setVisible(false);
        successLabel.setVisible(false);

        String fullName = fullNameField.getText().trim();
        String email    = emailField.getText().trim();
        String phone    = phoneField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField.getText();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            showError("All fields are required.");
            return;
        }

        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        try {
            Customer customer = bank.registerCustomer(fullName, email, phone, username, password);
            successLabel.setText("✔ Account created! Welcome, " + customer.getFullName() + ". You can now log in.");
            successLabel.setVisible(true);
            // Show the prominent login button, hide the register button
            goToLoginBtn.setVisible(true);
            goToLoginBtn.setManaged(true);
            registerBtn.setVisible(false);
            registerBtn.setManaged(false);
            clearFields();
        } catch (DuplicateCustomerException | IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/day13/javafx/customer_bank_relationship_system_ui/login-view.fxml"));
            Stage stage = (Stage) backToLoginBtn.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 480, 520));
            stage.setTitle("Login — Customer Bank System");
        } catch (IOException e) {
            showError("Cannot return to login.");
            BankLogger.error("Failed to load login view: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void clearFields() {
        fullNameField.clear();
        emailField.clear();
        phoneField.clear();
        usernameField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }
}
