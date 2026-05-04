package day13.javafx.customer_bank_relationship_system_ui.controller;

import day13.javafx.customer_bank_relationship_system_ui.model.Customer;
import day13.javafx.customer_bank_relationship_system_ui.service.BankManager;
import day13.javafx.customer_bank_relationship_system_ui.util.BankLogger;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginBtn;
    @FXML private Button goRegisterBtn;

    private final BankManager bank = BankManager.getInstance();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter username and password.");
            return;
        }

        // Check bank admin first
        if (bank.loginBank(username, password)) {
            BankLogger.info("Bank admin logged in.");
            openBankDashboard();
            return;
        }

        // Check customer
        Customer customer = bank.loginCustomer(username, password);
        if (customer != null) {
            BankLogger.info("Customer logged in: " + customer.getCustomerId());
            openCustomerDashboard(customer);
        } else {
            showError("Invalid username or password.");
            BankLogger.warn("Failed login attempt for username: " + username);
        }
    }

    @FXML
    private void handleGoRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/day13/javafx/customer_bank_relationship_system_ui/register-view.fxml"));
            Stage stage = (Stage) goRegisterBtn.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 520, 620));
            stage.setTitle("Register — Customer Bank System");
        } catch (IOException e) {
            showError("Cannot open registration page.");
            BankLogger.error("Failed to load register view: " + e.getMessage());
        }
    }

    private void openCustomerDashboard(Customer customer) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/day13/javafx/customer_bank_relationship_system_ui/customer-dashboard.fxml"));
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            Scene scene = new Scene(loader.load(), 900, 650);
            CustomerDashboardController ctrl = loader.getController();
            ctrl.setCustomer(customer);
            stage.setScene(scene);
            stage.setTitle("Customer Dashboard — " + customer.getFullName());
        } catch (IOException e) {
            showError("Cannot open customer dashboard.");
            BankLogger.error("Failed to load customer dashboard: " + e.getMessage());
        }
    }

    private void openBankDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/day13/javafx/customer_bank_relationship_system_ui/bank-dashboard.fxml"));
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 700));
            stage.setTitle("Bank Admin Dashboard");
        } catch (IOException e) {
            showError("Cannot open bank dashboard.");
            BankLogger.error("Failed to load bank dashboard: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
