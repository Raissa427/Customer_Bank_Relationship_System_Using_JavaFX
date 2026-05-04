package day13.javafx.customer_bank_relationship_system_ui.service;

import day13.javafx.customer_bank_relationship_system_ui.exception.*;
import day13.javafx.customer_bank_relationship_system_ui.model.*;
import day13.javafx.customer_bank_relationship_system_ui.util.BankLogger;
import day13.javafx.customer_bank_relationship_system_ui.util.FileManager;
import day13.javafx.customer_bank_relationship_system_ui.util.Validator;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Central backend manager. All business logic lives here.
 * Controllers call this class — no logic in the UI layer.
 */
public class BankManager {

    // Singleton
    private static BankManager instance;

    private final List<Customer> customers;
    private int accountCounter = 1000;

    // Hardcoded bank admin credentials
    private static final String BANK_USERNAME = "admin";
    private static final String BANK_PASSWORD = "admin123";

    private BankManager() {
        customers = FileManager.loadCustomers();
        // Derive accountCounter from existing accounts so IDs never clash
        customers.stream()
                .flatMap(c -> c.getAccounts().stream())
                .map(Account::getAccountNumber)
                .map(n -> n.replace("ACC", ""))
                .mapToInt(n -> { try { return Integer.parseInt(n); } catch (Exception e) { return 0; } })
                .max()
                .ifPresent(max -> accountCounter = max + 1);
    }

    public static BankManager getInstance() {
        if (instance == null) instance = new BankManager();
        return instance;
    }

    // ─────────────────────────────────────────────
    //  AUTH
    // ─────────────────────────────────────────────

    /** Returns the Customer if credentials match, null otherwise. */
    public Customer loginCustomer(String username, String password) {
        if (Validator.isNullOrEmpty(username) || Validator.isNullOrEmpty(password)) return null;
        return customers.stream()
                .filter(c -> c.getUsername().equals(username) && c.getPassword().equals(password))
                .findFirst().orElse(null);
    }

    /** Returns true if bank admin credentials match. */
    public boolean loginBank(String username, String password) {
        return BANK_USERNAME.equals(username) && BANK_PASSWORD.equals(password);
    }

    // ─────────────────────────────────────────────
    //  CUSTOMER MANAGEMENT
    // ─────────────────────────────────────────────

    public Customer registerCustomer(String fullName, String email, String phone,
                                     String username, String password)
            throws DuplicateCustomerException {

        if (Validator.isNullOrEmpty(fullName))
            throw new IllegalArgumentException("Full name is required.");
        if (!Validator.isValidEmail(email))
            throw new IllegalArgumentException("Invalid email address.");
        if (!Validator.isValidPhone(phone))
            throw new IllegalArgumentException("Invalid phone number.");
        if (!Validator.isValidUsername(username))
            throw new IllegalArgumentException("Username must be 3-20 alphanumeric characters.");
        if (!Validator.isValidPassword(password))
            throw new IllegalArgumentException("Password must be at least 6 characters.");

        boolean usernameTaken = customers.stream()
                .anyMatch(c -> c.getUsername().equalsIgnoreCase(username));
        if (usernameTaken)
            throw new DuplicateCustomerException("Username '" + username + "' is already taken.");

        boolean emailTaken = customers.stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
        if (emailTaken)
            throw new DuplicateCustomerException("Email '" + email + "' is already registered.");

        String id = "CUST" + String.format("%04d", customers.size() + 1);
        Customer customer = new Customer(id, fullName, email, phone, username, password);
        customers.add(customer);
        FileManager.saveCustomers(customers);
        BankLogger.info("New customer registered: " + id + " (" + username + ")");
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return Collections.unmodifiableList(customers);
    }

    public Customer findCustomerById(String id) throws CustomerNotFoundException {
        return customers.stream()
                .filter(c -> c.getCustomerId().equals(id))
                .findFirst()
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));
    }

    public Customer findCustomerByUsername(String username) throws CustomerNotFoundException {
        return customers.stream()
                .filter(c -> c.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + username));
    }

    /** Sort customers by full name (A-Z). */
    public List<Customer> getCustomersSortedByName() {
        return customers.stream()
                .sorted(Comparator.comparing(Customer::getFullName))
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────
    //  ACCOUNT MANAGEMENT
    // ─────────────────────────────────────────────

    public SavingsAccount openSavingsAccount(String customerId, double initialDeposit)
            throws CustomerNotFoundException, InvalidAmountException {

        if (initialDeposit < SavingsAccount.getMinimumBalance())
            throw new InvalidAmountException(
                "Initial deposit must be at least $" + SavingsAccount.getMinimumBalance());

        Customer customer = findCustomerById(customerId);
        String accNum = "ACC" + (accountCounter++);
        SavingsAccount account = new SavingsAccount(accNum, customerId, initialDeposit, 0.03);
        customer.addAccount(account);
        FileManager.saveCustomers(customers);
        BankLogger.info("Savings account " + accNum + " opened for customer " + customerId);
        return account;
    }

    public CurrentAccount openCurrentAccount(String customerId, double initialDeposit)
            throws CustomerNotFoundException, InvalidAmountException {

        if (initialDeposit < 0)
            throw new InvalidAmountException("Initial deposit cannot be negative.");

        Customer customer = findCustomerById(customerId);
        String accNum = "ACC" + (accountCounter++);
        CurrentAccount account = new CurrentAccount(accNum, customerId, initialDeposit, 500.0);
        customer.addAccount(account);
        FileManager.saveCustomers(customers);
        BankLogger.info("Current account " + accNum + " opened for customer " + customerId);
        return account;
    }

    public Account findAccountByNumber(String accountNumber) throws AccountNotFoundException {
        return customers.stream()
                .flatMap(c -> c.getAccounts().stream())
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountNumber));
    }

    // ─────────────────────────────────────────────
    //  TRANSACTIONS
    // ─────────────────────────────────────────────

    public void deposit(String accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException {

        if (!Validator.isPositiveAmount(amount))
            throw new InvalidAmountException("Deposit amount must be positive.");

        Account account = findAccountByNumber(accountNumber);
        account.deposit(amount);
        FileManager.saveCustomers(customers);
        BankLogger.info("Deposit $" + amount + " to " + accountNumber);
    }

    public void withdraw(String accountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {

        if (!Validator.isPositiveAmount(amount))
            throw new InvalidAmountException("Withdrawal amount must be positive.");

        Account account = findAccountByNumber(accountNumber);
        account.withdraw(amount);
        FileManager.saveCustomers(customers);
        BankLogger.info("Withdrawal $" + amount + " from " + accountNumber);
    }

    /**
     * Transfer with rollback safety: if credit fails after debit, the debit is reversed.
     */
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount)
            throws AccountNotFoundException, InvalidAmountException, InsufficientFundsException {

        if (!Validator.isPositiveAmount(amount))
            throw new InvalidAmountException("Transfer amount must be positive.");
        if (fromAccountNumber.equals(toAccountNumber))
            throw new InvalidAmountException("Cannot transfer to the same account.");

        Account from = findAccountByNumber(fromAccountNumber);
        Account to   = findAccountByNumber(toAccountNumber);

        // Debit source
        from.withdraw(amount);

        // Credit destination — if this somehow fails, rollback
        try {
            to.deposit(amount);
            // Override last transaction description for clarity
            to.getTransactions().get(to.getTransactions().size() - 1);
            from.addTransaction(new Transaction("TRANSFER_OUT", amount, from.getBalance(),
                    "Transfer to " + toAccountNumber));
            to.addTransaction(new Transaction("TRANSFER_IN", amount, to.getBalance(),
                    "Transfer from " + fromAccountNumber));
        } catch (Exception e) {
            // Rollback: re-deposit to source
            from.deposit(amount);
            BankLogger.error("Transfer rollback triggered: " + e.getMessage());
            throw new InvalidAmountException("Transfer failed and was rolled back: " + e.getMessage());
        }

        FileManager.saveCustomers(customers);
        BankLogger.info("Transfer $" + amount + " from " + fromAccountNumber + " to " + toAccountNumber);
    }

    // ─────────────────────────────────────────────
    //  REPORTING
    // ─────────────────────────────────────────────

    /** All transactions across all accounts for a given customer. */
    public List<Transaction> getCustomerTransactions(String customerId) throws CustomerNotFoundException {
        Customer customer = findCustomerById(customerId);
        List<Transaction> all = new ArrayList<>();
        for (Account acc : customer.getAccounts()) {
            all.addAll(acc.getTransactions());
        }
        // Sort newest first
        all.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return all;
    }

    /** All transactions across every customer (bank view). */
    public List<Transaction> getAllTransactions() {
        List<Transaction> all = new ArrayList<>();
        for (Customer c : customers) {
            for (Account acc : c.getAccounts()) {
                for (Transaction t : acc.getTransactions()) {
                    all.add(t);
                }
            }
        }
        all.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return all;
    }

    /** Sort accounts of a customer by balance descending. */
    public List<Account> getAccountsSortedByBalance(String customerId) throws CustomerNotFoundException {
        Customer customer = findCustomerById(customerId);
        return customer.getAccounts().stream()
                .sorted(Comparator.comparingDouble(Account::getBalance).reversed())
                .collect(Collectors.toList());
    }

    public void save() {
        FileManager.saveCustomers(customers);
    }
}
