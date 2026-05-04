package day13.javafx.customer_bank_relationship_system_ui.model;

import day13.javafx.customer_bank_relationship_system_ui.exception.InsufficientFundsException;

public class CurrentAccount extends Account {

    private double overdraftLimit; // how much below 0 is allowed

    public CurrentAccount(String accountNumber, String ownerId, double initialBalance, double overdraftLimit) {
        super(accountNumber, ownerId, initialBalance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() { return overdraftLimit; }

    @Override
    public String getAccountType() { return "Current"; }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new InsufficientFundsException("Withdrawal amount must be positive.");
        if (getBalance() - amount < -overdraftLimit) {
            throw new InsufficientFundsException(
                "Overdraft limit exceeded. Overdraft limit: $" + overdraftLimit
                + ". Current balance: $" + String.format("%.2f", getBalance()));
        }
        setBalance(getBalance() - amount);
        addTransaction(new Transaction("WITHDRAWAL", amount, getBalance(), "Withdrawal from " + getAccountNumber()));
    }
}
