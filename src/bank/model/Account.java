package bank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a bank account.
 */
public class Account {

    private final String accountNumber;
    private final String accountHolderName;
    private final AccountType accountType;
    private double balance;
    private final LocalDateTime createdAt;
    private final List<Transaction> transactions;
    private boolean active;

    public Account(String accountNumber, String accountHolderName, AccountType accountType, double initialDeposit) {
        if (accountNumber == null || accountNumber.isBlank())
            throw new IllegalArgumentException("Account number cannot be empty.");
        if (accountHolderName == null || accountHolderName.isBlank())
            throw new IllegalArgumentException("Account holder name cannot be empty.");
        if (initialDeposit < 0)
            throw new IllegalArgumentException("Initial deposit cannot be negative.");

        this.accountNumber      = accountNumber;
        this.accountHolderName  = accountHolderName.trim();
        this.accountType        = accountType;
        this.balance            = initialDeposit;
        this.createdAt          = LocalDateTime.now();
        this.transactions       = new ArrayList<>();
        this.active             = true;

        if (initialDeposit > 0) {
            transactions.add(new Transaction(TransactionType.DEPOSIT, initialDeposit, balance, "Initial deposit"));
        }
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String getAccountNumber()     { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public AccountType getAccountType()  { return accountType; }
    public double getBalance()           { return balance; }
    public boolean isActive()            { return active; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    /** Returns an unmodifiable view of the transaction history. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // ── Operations ───────────────────────────────────────────────────────────

    public void deposit(double amount, String description) {
        ensureActive();
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");
        balance += amount;
        transactions.add(new Transaction(TransactionType.DEPOSIT, amount, balance, description));
    }

    public void withdraw(double amount, String description) {
        ensureActive();
        if (amount <= 0)    throw new IllegalArgumentException("Withdrawal amount must be positive.");
        if (amount > balance) throw new IllegalStateException(
                String.format("Insufficient funds. Available: PKR %.2f, Requested: PKR %.2f", balance, amount));
        balance -= amount;
        transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance, description));
    }

    public void deactivate() {
        this.active = false;
    }

    // ── Internal helpers ─────────────────────────────────────────────────────

    private void ensureActive() {
        if (!active) throw new IllegalStateException("Account " + accountNumber + " is deactivated.");
    }

    // ── Display ──────────────────────────────────────────────────────────────

    public String getSummary() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return String.format(
                "┌─────────────────────────────────────────┐%n" +
                "│           ACCOUNT SUMMARY               │%n" +
                "├─────────────────────────────────────────┤%n" +
                "│ Account No   : %-25s│%n" +
                "│ Holder       : %-25s│%n" +
                "│ Type         : %-25s│%n" +
                "│ Balance      : PKR %-21.2f│%n" +
                "│ Status       : %-25s│%n" +
                "│ Created On   : %-25s│%n" +
                "└─────────────────────────────────────────┘",
                accountNumber,
                accountHolderName,
                accountType,
                balance,
                active ? "ACTIVE" : "INACTIVE",
                createdAt.format(fmt)
        );
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Balance: PKR %.2f | %s",
                accountNumber, accountHolderName, accountType, balance, active ? "ACTIVE" : "INACTIVE");
    }
}
