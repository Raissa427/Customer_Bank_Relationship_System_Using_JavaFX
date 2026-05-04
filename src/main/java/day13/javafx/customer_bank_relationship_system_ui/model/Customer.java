package day13.javafx.customer_bank_relationship_system_ui.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Customer implements Serializable {

    private String customerId;
    private String fullName;
    private String email;
    private String phone;
    private String username;
    private String password;
    private List<Account> accounts;

    public Customer(String customerId, String fullName, String email, String phone,
                    String username, String password) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    public String getCustomerId()       { return customerId; }
    public String getFullName()         { return fullName; }
    public String getEmail()            { return email; }
    public String getPhone()            { return phone; }
    public String getUsername()         { return username; }
    public String getPassword()         { return password; }
    public List<Account> getAccounts()  { return accounts; }

    public void setFullName(String fullName)   { this.fullName = fullName; }
    public void setEmail(String email)         { this.email = email; }
    public void setPhone(String phone)         { this.phone = phone; }
    public void setPassword(String password)   { this.password = password; }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public void removeAccount(Account account) {
        accounts.remove(account);
    }

    @Override
    public String toString() {
        return "Customer{id=" + customerId + ", name=" + fullName + ", email=" + email + "}";
    }
}
