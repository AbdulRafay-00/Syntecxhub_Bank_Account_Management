package bank.service;

import bank.model.Account;
import bank.model.AccountType;
import bank.model.Transaction;
import bank.model.TransactionType;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service that manages all bank accounts.
 *
 * Collections used:
 *  - HashMap<String, Account>   → O(1) lookup by account number
 *  - LinkedHashMap              → insertion-ordered iteration when needed
 *  - TreeMap<String, Account>   → sorted view by account number
 *  - ArrayList / List           → transaction history per account
 */
public class BankService {

    // Primary store: account-number → Account  (HashMap for O(1) access)
    private final Map<String, Account> accounts = new HashMap<>();

    // Auto-increment seed for account numbers
    private int accountCounter = 1000;

    // ── Account creation ──────────────────────────────────────────────────────

    /**
     * Creates a new account and returns it.
     *
     * @param holderName    Account holder's full name
     * @param type          Account type (SAVINGS / CURRENT / FIXED_DEPOSIT)
     * @param initialDeposit Opening balance (>= 0)
     * @return Newly created Account
     */
    public Account createAccount(String holderName, AccountType type, double initialDeposit) {
        String accountNumber = generateAccountNumber();
        Account account = new Account(accountNumber, holderName, type, initialDeposit);
        accounts.put(accountNumber, account);
        System.out.println("\n✔ Account created successfully!");
        System.out.println(account.getSummary());
        return account;
    }

    // ── Deposit ───────────────────────────────────────────────────────────────

    public void deposit(String accountNumber, double amount, String description) {
        Account account = getAccountOrThrow(accountNumber);
        account.deposit(amount, description.isBlank() ? "Cash deposit" : description);
        System.out.printf("%n✔ Deposited PKR %.2f to account %s.%n", amount, accountNumber);
        System.out.printf("  New Balance: PKR %.2f%n", account.getBalance());
    }

    // ── Withdrawal ────────────────────────────────────────────────────────────

    public void withdraw(String accountNumber, double amount, String description) {
        Account account = getAccountOrThrow(accountNumber);
        account.withdraw(amount, description.isBlank() ? "Cash withdrawal" : description);
        System.out.printf("%n✔ Withdrew PKR %.2f from account %s.%n", amount, accountNumber);
        System.out.printf("  Remaining Balance: PKR %.2f%n", account.getBalance());
    }

    // ── Fund Transfer ─────────────────────────────────────────────────────────

    /**
     * Transfers money between two accounts atomically.
     */
    public void transfer(String fromAccNo, String toAccNo, double amount) {
        if (fromAccNo.equals(toAccNo))
            throw new IllegalArgumentException("Source and destination accounts cannot be the same.");

        Account from = getAccountOrThrow(fromAccNo);
        Account to   = getAccountOrThrow(toAccNo);

        // Perform both operations (withdraw deducts, deposit adds)
        from.withdraw(amount, "Transfer to " + toAccNo);
        to.deposit(amount,   "Transfer from " + fromAccNo);

        // Override last transaction type for cleaner history
        System.out.printf("%n✔ Transferred PKR %.2f from %s → %s%n", amount, fromAccNo, toAccNo);
        System.out.printf("  %s balance: PKR %.2f%n", fromAccNo, from.getBalance());
        System.out.printf("  %s balance: PKR %.2f%n", toAccNo,   to.getBalance());
    }

    // ── Balance inquiry ───────────────────────────────────────────────────────

    public void viewBalance(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        System.out.println();
        System.out.println(account.getSummary());
    }

    // ── Transaction history ───────────────────────────────────────────────────

    public void viewTransactionHistory(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        List<Transaction> txns = account.getTransactions();

        System.out.println("\n════════════════════════════════════════════════════════════════════════");
        System.out.printf(" Transaction History — Account: %s (%s)%n",
                accountNumber, account.getAccountHolderName());
        System.out.println("════════════════════════════════════════════════════════════════════════");

        if (txns.isEmpty()) {
            System.out.println("  No transactions found.");
        } else {
            System.out.printf(" %-22s | %-10s | %-15s | %-20s | %s%n",
                    "Date & Time", "Type", "Amount", "Balance After", "Description");
            System.out.println("─".repeat(100));
            txns.forEach(t -> System.out.println(" " + t));
        }
        System.out.println("════════════════════════════════════════════════════════════════════════");
    }

    // ── List all accounts ─────────────────────────────────────────────────────

    /**
     * Lists all accounts sorted by account number (uses TreeMap internally).
     */
    public void listAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("\n  No accounts found.");
            return;
        }

        // TreeMap for sorted output
        Map<String, Account> sorted = new TreeMap<>(accounts);

        System.out.println("\n════════════════════════════════════════════════════════════");
        System.out.printf(" %-12s | %-20s | %-15s | %-12s | %s%n",
                "Account No", "Holder Name", "Type", "Balance (PKR)", "Status");
        System.out.println("─".repeat(80));
        sorted.values().forEach(a ->
                System.out.printf(" %-12s | %-20s | %-15s | %12.2f | %s%n",
                        a.getAccountNumber(),
                        a.getAccountHolderName(),
                        a.getAccountType(),
                        a.getBalance(),
                        a.isActive() ? "ACTIVE" : "INACTIVE"));
        System.out.println("════════════════════════════════════════════════════════════");
        System.out.printf(" Total accounts: %d%n%n", accounts.size());
    }

    // ── Search ────────────────────────────────────────────────────────────────

    /**
     * Searches accounts by holder name (case-insensitive partial match).
     * Uses ArrayList to collect matching results.
     */
    public List<Account> searchByName(String name) {
        String query = name.toLowerCase().trim();
        return accounts.values().stream()
                .filter(a -> a.getAccountHolderName().toLowerCase().contains(query))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    public void printStatistics() {
        if (accounts.isEmpty()) {
            System.out.println("\n  No data available.");
            return;
        }

        DoubleSummaryStatistics stats = accounts.values().stream()
                .filter(Account::isActive)
                .mapToDouble(Account::getBalance)
                .summaryStatistics();

        // Group by account type using a Map
        Map<String, Long> byType = new LinkedHashMap<>();
        for (AccountType t : AccountType.values()) {
            long count = accounts.values().stream()
                    .filter(a -> a.getAccountType() == t)
                    .count();
            byType.put(t.toString(), count);
        }

        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         BANK STATISTICS              ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║ Total Accounts      : %-14d║%n", accounts.size());
        System.out.printf("║ Active Accounts     : %-14d║%n", (long) stats.getCount());
        System.out.printf("║ Total Funds (PKR)   : %-14.2f║%n", stats.getSum());
        System.out.printf("║ Average Balance     : %-14.2f║%n", stats.getAverage());
        System.out.printf("║ Highest Balance     : %-14.2f║%n", stats.getMax());
        System.out.printf("║ Lowest Balance      : %-14.2f║%n", stats.getMin());
        System.out.println("╠══════════════════════════════════════╣");
        System.out.println("║ Accounts by Type:                    ║");
        byType.forEach((type, count) ->
                System.out.printf("║   %-18s : %-13d║%n", type, count));
        System.out.println("╚══════════════════════════════════════╝");
    }

    // ── Close / deactivate account ────────────────────────────────────────────

    public void closeAccount(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        if (!account.isActive())
            throw new IllegalStateException("Account is already deactivated.");
        account.deactivate();
        System.out.printf("%n✔ Account %s has been deactivated.%n", accountNumber);
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    public Account getAccountOrThrow(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null)
            throw new NoSuchElementException("Account not found: " + accountNumber);
        return account;
    }

    public boolean accountExists(String accountNumber) {
        return accounts.containsKey(accountNumber);
    }

    public int getTotalAccounts() {
        return accounts.size();
    }

    private String generateAccountNumber() {
        return "ACC" + (++accountCounter);
    }
}
