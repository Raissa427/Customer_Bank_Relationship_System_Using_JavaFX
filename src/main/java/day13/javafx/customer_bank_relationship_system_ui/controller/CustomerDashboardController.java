package day13.javafx.customer_bank_relationship_system_ui.controller;

import day13.javafx.customer_bank_relationship_system_ui.exception.*;
import day13.javafx.customer_bank_relationship_system_ui.model.*;
import day13.javafx.customer_bank_relationship_system_ui.service.BankManager;
import day13.javafx.customer_bank_relationship_system_ui.util.BankLogger;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class CustomerDashboardController {

    // ── Header
    @FXML private Label welcomeLabel;

    // ── Account info
    @FXML private TableView<Account> accountsTable;
    @FXML private TableColumn<Account, String> colAccNumber;
    @FXML private TableColumn<Account, String> colAccType;
    @FXML private TableColumn<Account, Double> colAccBalance;

    // ── Open account
    @FXML private ComboBox<String> accountTypeCombo;
    @FXML private TextField initialDepositField;
    @FXML private Label openAccMsg;

    // ── Deposit
    @FXML private ComboBox<String> depositAccCombo;
    @FXML private TextField depositAmountField;
    @FXML private Label depositMsg;

    // ── Withdraw
    @FXML private ComboBox<String> withdrawAccCombo;
    @FXML private TextField withdrawAmountField;
    @FXML private Label withdrawMsg;

    // ── Transfer
    @FXML private ComboBox<String> transferFromCombo;
    @FXML private TextField transferToField;
    @FXML private TextField transferAmountField;
    @FXML private Label transferMsg;

    // ── Transactions
    @FXML private TableView<Transaction> txTable;
    @FXML private TableColumn<Transaction, String> colTxDate;
    @FXML private TableColumn<Transaction, String> colTxType;
    @FXML private TableColumn<Transaction, Double> colTxAmount;
    @FXML private TableColumn<Transaction, Double> colTxBalance;
    @FXML private TableColumn<Transaction, String> colTxDesc;

    @FXML private Button logoutBtn;

    private Customer customer;
    private final BankManager bank = BankManager.getInstance();

    public void setCustomer(Customer customer) {
        this.customer = customer;
        Platform.runLater(this::refreshAll);
    }

    @FXML
    public void initialize() {
        // Account table columns
        colAccNumber.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        colAccType.setCellValueFactory(new PropertyValueFactory<>("accountType"));
        colAccBalance.setCellValueFactory(new PropertyValueFactory<>("balance"));

        // Transaction table columns
        colTxDate.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colTxType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colTxAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colTxBalance.setCellValueFactory(new PropertyValueFactory<>("balanceAfter"));
        colTxDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        accountTypeCombo.setItems(FXCollections.observableArrayList("Savings", "Current"));
        accountTypeCombo.getSelectionModel().selectFirst();
    }

    private void refreshAll() {
        if (customer == null) return;
        welcomeLabel.setText("Welcome, " + customer.getFullName() + "  |  ID: " + customer.getCustomerId());
        refreshAccounts();
        refreshTransactions();
    }

    private void refreshAccounts() {
        List<Account> accounts = customer.getAccounts();
        accountsTable.setItems(FXCollections.observableArrayList(accounts));

        List<String> accNums = accounts.stream()
                .map(Account::getAccountNumber)
                .toList();
        depositAccCombo.setItems(FXCollections.observableArrayList(accNums));
        withdrawAccCombo.setItems(FXCollections.observableArrayList(accNums));
        transferFromCombo.setItems(FXCollections.observableArrayList(accNums));
    }

    private void refreshTransactions() {
        try {
            List<Transaction> txs = bank.getCustomerTransactions(customer.getCustomerId());
            txTable.setItems(FXCollections.observableArrayList(txs));
        } catch (CustomerNotFoundException e) {
            BankLogger.error(e.getMessage());
        }
    }

    // ── Open Account ──────────────────────────────────────────────────────────

    @FXML
    private void handleOpenAccount() {
        openAccMsg.setVisible(false);
        String type = accountTypeCombo.getValue();
        String depositStr = initialDepositField.getText().trim();

        if (depositStr.isEmpty()) { showMsg(openAccMsg, "Enter initial deposit.", true); return; }

        double amount;
        try { amount = Double.parseDouble(depositStr); }
        catch (NumberFormatException e) { showMsg(openAccMsg, "Invalid amount.", true); return; }

        try {
            Account acc;
            if ("Savings".equals(type)) {
                acc = bank.openSavingsAccount(customer.getCustomerId(), amount);
            } else {
                acc = bank.openCurrentAccount(customer.getCustomerId(), amount);
            }
            showMsg(openAccMsg, type + " account opened: " + acc.getAccountNumber(), false);
            initialDepositField.clear();
            refreshAccounts();
        } catch (CustomerNotFoundException | InvalidAmountException e) {
            showMsg(openAccMsg, e.getMessage(), true);
        }
    }

    // ── Deposit ───────────────────────────────────────────────────────────────

    @FXML
    private void handleDeposit() {
        depositMsg.setVisible(false);
        String accNum = depositAccCombo.getValue();
        String amtStr = depositAmountField.getText().trim();

        if (accNum == null) { showMsg(depositMsg, "Select an account.", true); return; }
        if (amtStr.isEmpty()) { showMsg(depositMsg, "Enter amount.", true); return; }

        double amount;
        try { amount = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) { showMsg(depositMsg, "Invalid amount.", true); return; }

        try {
            bank.deposit(accNum, amount);
            showMsg(depositMsg, "Deposited $" + String.format("%.2f", amount) + " to " + accNum, false);
            depositAmountField.clear();
            refreshAll();
        } catch (AccountNotFoundException | InvalidAmountException e) {
            showMsg(depositMsg, e.getMessage(), true);
        }
    }

    // ── Withdraw ──────────────────────────────────────────────────────────────

    @FXML
    private void handleWithdraw() {
        withdrawMsg.setVisible(false);
        String accNum = withdrawAccCombo.getValue();
        String amtStr = withdrawAmountField.getText().trim();

        if (accNum == null) { showMsg(withdrawMsg, "Select an account.", true); return; }
        if (amtStr.isEmpty()) { showMsg(withdrawMsg, "Enter amount.", true); return; }

        double amount;
        try { amount = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) { showMsg(withdrawMsg, "Invalid amount.", true); return; }

        try {
            bank.withdraw(accNum, amount);
            showMsg(withdrawMsg, "Withdrew $" + String.format("%.2f", amount) + " from " + accNum, false);
            withdrawAmountField.clear();
            refreshAll();
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientFundsException e) {
            showMsg(withdrawMsg, e.getMessage(), true);
        }
    }

    // ── Transfer ──────────────────────────────────────────────────────────────

    @FXML
    private void handleTransfer() {
        transferMsg.setVisible(false);
        String fromAcc = transferFromCombo.getValue();
        String toAcc   = transferToField.getText().trim();
        String amtStr  = transferAmountField.getText().trim();

        if (fromAcc == null) { showMsg(transferMsg, "Select source account.", true); return; }
        if (toAcc.isEmpty()) { showMsg(transferMsg, "Enter destination account number.", true); return; }
        if (amtStr.isEmpty()) { showMsg(transferMsg, "Enter amount.", true); return; }

        double amount;
        try { amount = Double.parseDouble(amtStr); }
        catch (NumberFormatException e) { showMsg(transferMsg, "Invalid amount.", true); return; }

        try {
            bank.transfer(fromAcc, toAcc, amount);
            showMsg(transferMsg, "Transferred $" + String.format("%.2f", amount)
                    + " from " + fromAcc + " to " + toAcc, false);
            transferToField.clear();
            transferAmountField.clear();
            refreshAll();
        } catch (AccountNotFoundException | InvalidAmountException | InsufficientFundsException e) {
            showMsg(transferMsg, e.getMessage(), true);
        }
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @FXML
    private void handleLogout() {
        BankLogger.info("Customer logged out: " + customer.getCustomerId());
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

    // ── Helper ────────────────────────────────────────────────────────────────

    private void showMsg(Label label, String msg, boolean isError) {
        label.setText(msg);
        label.setStyle(isError ? "-fx-text-fill: #e74c3c;" : "-fx-text-fill: #27ae60;");
        label.setVisible(true);
    }
}
