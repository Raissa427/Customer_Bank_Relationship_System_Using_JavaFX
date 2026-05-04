package day13.javafx.customer_bank_relationship_system_ui.controller;

import day13.javafx.customer_bank_relationship_system_ui.exception.CustomerNotFoundException;
import day13.javafx.customer_bank_relationship_system_ui.model.*;
import day13.javafx.customer_bank_relationship_system_ui.service.BankManager;
import day13.javafx.customer_bank_relationship_system_ui.util.BankLogger;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class BankDashboardController {

    // ── Customers table
    @FXML private TableView<Customer> customersTable;
    @FXML private TableColumn<Customer, String> colCustId;
    @FXML private TableColumn<Customer, String> colCustName;
    @FXML private TableColumn<Customer, String> colCustEmail;
    @FXML private TableColumn<Customer, String> colCustPhone;

    // ── Search
    @FXML private TextField searchField;
    @FXML private Label searchMsg;

    // ── Customer detail
    @FXML private Label detailLabel;
    @FXML private TableView<Account> detailAccountsTable;
    @FXML private TableColumn<Account, String> colDetAccNum;
    @FXML private TableColumn<Account, String> colDetAccType;
    @FXML private TableColumn<Account, Double> colDetAccBalance;

    // ── All transactions (bank view)
    @FXML private TableView<Transaction> allTxTable;
    @FXML private TableColumn<Transaction, String> colAllTxDate;
    @FXML private TableColumn<Transaction, String> colAllTxType;
    @FXML private TableColumn<Transaction, Double> colAllTxAmount;
    @FXML private TableColumn<Transaction, Double> colAllTxBalance;
    @FXML private TableColumn<Transaction, String> colAllTxDesc;

    @FXML private Button logoutBtn;
    @FXML private Label statsLabel;

    private final BankManager bank = BankManager.getInstance();

    @FXML
    public void initialize() {
        // Customers table
        colCustId.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colCustName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colCustEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCustPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // Detail accounts table
        colDetAccNum.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        colDetAccType.setCellValueFactory(new PropertyValueFactory<>("accountType"));
        colDetAccBalance.setCellValueFactory(new PropertyValueFactory<>("balance"));

        // All transactions table
        colAllTxDate.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colAllTxType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colAllTxAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAllTxBalance.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));
        colAllTxDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        refreshAll();

        // Click on customer row to show their accounts
        customersTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, selected) -> {
                    if (selected != null) showCustomerDetail(selected);
                });
    }

    private void refreshAll() {
        List<Customer> sorted = bank.getCustomersSortedByName();
        customersTable.setItems(FXCollections.observableArrayList(sorted));

        List<Transaction> allTx = bank.getAllTransactions();
        allTxTable.setItems(FXCollections.observableArrayList(allTx));

        long totalAccounts = sorted.stream().mapToLong(c -> c.getAccounts().size()).sum();
        double totalBalance = sorted.stream()
                .flatMap(c -> c.getAccounts().stream())
                .mapToDouble(Account::getBalance).sum();
        statsLabel.setText("Total Customers: " + sorted.size()
                + "   |   Total Accounts: " + totalAccounts
                + "   |   Total Deposits: $" + String.format("%.2f", totalBalance));
    }

    private void showCustomerDetail(Customer customer) {
        detailLabel.setText("Accounts for: " + customer.getFullName() + " (" + customer.getCustomerId() + ")");
        detailAccountsTable.setItems(FXCollections.observableArrayList(customer.getAccounts()));
    }

    @FXML
    private void handleSearch() {
        searchMsg.setVisible(false);
        String query = searchField.getText().trim();
        if (query.isEmpty()) {
            refreshAll();
            return;
        }
        try {
            // Try by ID first, then by username
            Customer found;
            try {
                found = bank.findCustomerById(query);
            } catch (CustomerNotFoundException e) {
                found = bank.findCustomerByUsername(query);
            }
            customersTable.setItems(FXCollections.observableArrayList(found));
            showCustomerDetail(found);
        } catch (CustomerNotFoundException e) {
            searchMsg.setText("No customer found for: " + query);
            searchMsg.setVisible(true);
        }
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        searchMsg.setVisible(false);
        refreshAll();
    }

    @FXML
    private void handleRefresh() {
        refreshAll();
    }

    @FXML
    private void handleLogout() {
        BankLogger.info("Bank admin logged out.");
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/day13/javafx/customer_bank_relationship_system_ui/login-view.fxml"));
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 480, 520));
            stage.setTitle("Login — Customer Bank System");
        } catch (IOException e) {
            BankLogger.error("Logout navigation failed: " + e.getMessage());
        }
    }
}
