package day13.javafx.customer_bank_relationship_system_ui.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Account implements Serializable {

    private String accountNumber;
    private String ownerId;       // customer ID
    private double balance;
    private List<Transaction> transactions;

    public Account(String accountNumber, String ownerId, double initialBalance) {
        this.accountNumber = accountNumber;
        this.ownerId = ownerId;
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
    }

    public String getAccountNumber()          { return accountNumber; }
    public String getOwnerId()                { return ownerId; }
    public double getBalance()                { return balance; }
    public List<Transaction> getTransactions(){ return transactions; }

    protected void setBalance(double balance) { this.balance = balance; }

    public abstract String getAccountType();

    /** Deposit money into this account. */
    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, balance, "Deposit to " + accountNumber));
    }

    /** Withdraw money from this account. Subclasses may override to add rules. */
    public abstract void withdraw(double amount)
            throws day13.javafx.customer_bank_relationship_system_ui.exception.InsufficientFundsException;

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    @Override
    public String toString() {
        return getAccountType() + " [" + accountNumber + "] Balance: $" + String.format("%.2f", balance);
    }
}
