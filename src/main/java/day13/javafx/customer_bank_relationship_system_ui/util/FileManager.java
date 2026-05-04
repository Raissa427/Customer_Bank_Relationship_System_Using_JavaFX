package day13.javafx.customer_bank_relationship_system_ui.util;

import day13.javafx.customer_bank_relationship_system_ui.model.Customer;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading the customer list using Java serialization.
 */
public class FileManager {

    private static final String DATA_FILE = "bank_data.ser";

    private FileManager() {}

    @SuppressWarnings("unchecked")
    public static List<Customer> loadCustomers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<Customer> customers = (List<Customer>) ois.readObject();
            BankLogger.info("Data loaded from " + DATA_FILE + " — " + customers.size() + " customers.");
            return customers;
        } catch (Exception e) {
            BankLogger.error("Failed to load data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveCustomers(List<Customer> customers) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(customers);
            BankLogger.info("Data saved to " + DATA_FILE + " — " + customers.size() + " customers.");
        } catch (IOException e) {
            BankLogger.error("Failed to save data: " + e.getMessage());
        }
    }
}
