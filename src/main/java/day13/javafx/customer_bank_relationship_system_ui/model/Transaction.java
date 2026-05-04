package day13.javafx.customer_bank_relationship_system_ui.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction implements Serializable {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String type;          // DEPOSIT, WITHDRAWAL, TRANSFER_IN, TRANSFER_OUT, INTEREST
    private double amount;
    private double balanceAfter;
    private String description;
    private String timestamp;

    public Transaction(String type, double amount, double balanceAfter, String description) {
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = LocalDateTime.now().format(FORMATTER);
    }

    public String getType()         { return type; }
    public double getAmount()       { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription()  { return description; }
    public String getTimestamp()    { return timestamp; }

    @Override
    public String toString() {
        return "[" + timestamp + "] " + type + " | Amount: $" + String.format("%.2f", amount)
                + " | Balance After: $" + String.format("%.2f", balanceAfter)
                + " | " + description;
    }
}
