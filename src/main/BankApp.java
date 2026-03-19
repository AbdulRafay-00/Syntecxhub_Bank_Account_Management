package main;

import bank.model.Account;
import bank.model.AccountType;
import bank.service.BankService;
import bank.util.InputValidator;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point — interactive console menu for the Bank Account Management System.
 */
public class BankApp {

    private static final BankService bankService = new BankService();
    private static final Scanner     scanner     = new Scanner(System.in);

    public static void main(String[] args) {
        printWelcomeBanner();
        seedDemoData();         // Pre-load a few sample accounts

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = InputValidator.readInt(scanner, "  Enter your choice: ", 0, 9);
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> handleCreateAccount();
                    case 2 -> handleDeposit();
                    case 3 -> handleWithdraw();
                    case 4 -> handleTransfer();
                    case 5 -> handleViewBalance();
                    case 6 -> handleTransactionHistory();
                    case 7 -> handleListAccounts();
                    case 8 -> handleSearchAccounts();
                    case 9 -> handleStatistics();
                    case 0 -> running = false;
                }
            } catch (NoSuchElementException | IllegalArgumentException | IllegalStateException e) {
                System.out.println("\n  ✖ Error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n  ✖ Unexpected error: " + e.getMessage());
            }

            if (running) {
                System.out.print("\n  Press ENTER to continue...");
                scanner.nextLine();
            }
        }

        System.out.println("\n  Thank you for using the Bank Account Management System. Goodbye!\n");
        scanner.close();
    }

    // ── Menu handlers ─────────────────────────────────────────────────────────

    private static void handleCreateAccount() {
        System.out.println("  ─── Create New Account ───");
        String name = InputValidator.readString(scanner, "  Account Holder Name : ");

        System.out.println("  Account Types:");
        AccountType[] types = AccountType.values();
        for (int i = 0; i < types.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, types[i]);
        }
        int typeChoice = InputValidator.readInt(scanner, "  Select Account Type : ", 1, types.length);
        AccountType type = types[typeChoice - 1];

        double initial = InputValidator.readNonNegativeDouble(scanner, "  Initial Deposit (PKR) [0 for none]: ");
        bankService.createAccount(name, type, initial);
    }

    private static void handleDeposit() {
        System.out.println("  ─── Deposit Funds ───");
        String accNo  = InputValidator.readString(scanner, "  Account Number : ");
        double amount = InputValidator.readPositiveDouble(scanner, "  Amount (PKR)   : ");
        String desc   = readOptionalDescription();
        bankService.deposit(accNo, amount, desc);
    }

    private static void handleWithdraw() {
        System.out.println("  ─── Withdraw Funds ───");
        String accNo  = InputValidator.readString(scanner, "  Account Number : ");
        double amount = InputValidator.readPositiveDouble(scanner, "  Amount (PKR)   : ");
        String desc   = readOptionalDescription();
        bankService.withdraw(accNo, amount, desc);
    }

    private static void handleTransfer() {
        System.out.println("  ─── Transfer Funds ───");
        String from   = InputValidator.readString(scanner, "  From Account Number : ");
        String to     = InputValidator.readString(scanner, "  To   Account Number : ");
        double amount = InputValidator.readPositiveDouble(scanner, "  Amount (PKR)        : ");
        bankService.transfer(from, to, amount);
    }

    private static void handleViewBalance() {
        System.out.println("  ─── View Balance ───");
        String accNo = InputValidator.readString(scanner, "  Account Number : ");
        bankService.viewBalance(accNo);
    }

    private static void handleTransactionHistory() {
        System.out.println("  ─── Transaction History ───");
        String accNo = InputValidator.readString(scanner, "  Account Number : ");
        bankService.viewTransactionHistory(accNo);
    }

    private static void handleListAccounts() {
        System.out.println("  ─── All Accounts ───");
        bankService.listAllAccounts();
    }

    private static void handleSearchAccounts() {
        System.out.println("  ─── Search Accounts by Name ───");
        String query = InputValidator.readString(scanner, "  Enter name to search : ");
        List<Account> results = bankService.searchByName(query);

        if (results.isEmpty()) {
            System.out.println("  No accounts found matching \"" + query + "\".");
        } else {
            System.out.printf("  Found %d account(s):%n%n", results.size());
            results.forEach(a -> System.out.println("  " + a));
        }
    }

    private static void handleStatistics() {
        bankService.printStatistics();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static String readOptionalDescription() {
        System.out.print("  Description (optional, press ENTER to skip): ");
        return scanner.nextLine().trim();
    }

    // ── UI ────────────────────────────────────────────────────────────────────

    private static void printWelcomeBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║      BANK ACCOUNT MANAGEMENT SYSTEM              ║");
        System.out.println("  ║         Powered by Java Collections              ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │           MAIN MENU             │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. Create Account              │");
        System.out.println("  │  2. Deposit Funds               │");
        System.out.println("  │  3. Withdraw Funds              │");
        System.out.println("  │  4. Transfer Funds              │");
        System.out.println("  │  5. View Balance                │");
        System.out.println("  │  6. Transaction History         │");
        System.out.println("  │  7. List All Accounts           │");
        System.out.println("  │  8. Search Accounts by Name     │");
        System.out.println("  │  9. Bank Statistics             │");
        System.out.println("  │  0. Exit                        │");
        System.out.println("  └─────────────────────────────────┘");
    }

    // ── Demo data ─────────────────────────────────────────────────────────────

    private static void seedDemoData() {
        System.out.println("  Loading demo accounts...");
        bankService.createAccount("Ali Hassan",    AccountType.SAVINGS,       50000.00);
        bankService.createAccount("Sara Khan",     AccountType.CURRENT,       120000.00);
        bankService.createAccount("Ahmed Raza",    AccountType.FIXED_DEPOSIT, 250000.00);
        bankService.createAccount("Fatima Malik",  AccountType.SAVINGS,       30000.00);

        // Some transactions on demo accounts
        bankService.deposit  ("ACC1001", 10000, "Monthly salary");
        bankService.withdraw ("ACC1001",  5000, "Utility bills");
        bankService.deposit  ("ACC1002", 25000, "Business revenue");
        bankService.transfer ("ACC1002", "ACC1004", 15000);

        System.out.println("\n  Demo data loaded. Use account numbers ACC1001–ACC1004 to explore.\n");
    }
}
