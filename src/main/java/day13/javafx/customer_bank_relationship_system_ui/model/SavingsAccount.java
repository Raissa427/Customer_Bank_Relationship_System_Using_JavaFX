package day13.javafx.customer_bank_relationship_system_ui.model;

import day13.javafx.customer_bank_relationship_system_ui.exception.InsufficientFundsException;

public class SavingsAccount extends Account {

    private static final double MINIMUM_BALANCE = 100.0;
    private double interestRate; // e.g. 0.03 = 3%

    public SavingsAccount(String accountNumber, String ownerId, double initialBalance, double interestRate) {
        super(accountNumber, ownerId, initialBalance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() { return interestRate; }

    @Override
    public String getAccountType() { return "Savings"; }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new InsufficientFundsException("Withdrawal amount must be positive.");
        if (getBalance() - amount < MINIMUM_BALANCE) {
            throw new InsufficientFundsException(
                "Insufficient funds. Savings account must maintain a minimum balance of $"
                + MINIMUM_BALANCE + ". Current balance: $" + String.format("%.2f", getBalance()));
        }
        setBalance(getBalance() - amount);
        addTransaction(new Transaction("WITHDRAWAL", amount, getBalance(), "Withdrawal from " + getAccountNumber()));
    }

    /** Apply monthly interest to the account. */
    public void applyInterest() {
        double interest = getBalance() * interestRate;
        setBalance(getBalance() + interest);
        addTransaction(new Transaction("INTEREST", interest, getBalance(),
                "Interest applied at rate " + (interestRate * 100) + "%"));
    }

    public static double getMinimumBalance() { return MINIMUM_BALANCE; }
}
