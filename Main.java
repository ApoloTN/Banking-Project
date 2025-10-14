import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

// Class to represent a bank account owner
class AccountOwner {
    private String name;
    private String password;
    private BigDecimal balance; // Use BigDecimal for precise money calculations
    private int accountId;

    public AccountOwner(int accountId, String name, String password) {
        this.accountId = accountId;
        this.name = name;
        this.password = password;
        this.balance = BigDecimal.ZERO; // Start with 0 balance
    }

    // Getters
    public int getAccountId() { return accountId; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public BigDecimal getBalance() { return balance; }

    // Setters
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    // Display account overview
    public void showAccountOverview() {
        System.out.printf("%s (ID: %d), your current balance is $%s%n", name, accountId, balance.toPlainString());
    }
}

public class Main {
    static Scanner scanner = new Scanner(System.in);
    static List<AccountOwner> accounts = new ArrayList<>();
    static int nextAccountId = 1001; // unique account ID generator

    public static void main(String[] args) {
        System.out.println("Welcome to the bank program!");

        while (true) {
            System.out.println("\n1. Create Account");
            System.out.println("2. Log In");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            int choice = getValidInt(); // Safely get integer input

            if (choice == 1) {
                createAccount();
            } else if (choice == 2) {
                AccountOwner loggedIn = login();
                if (loggedIn != null) {
                    runBankMenu(loggedIn);
                }
            } else if (choice == 0) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }

        scanner.close();
    }

    // Method to create a new account
    static void createAccount() {
        String name;
        // Ensure the user enters a valid name (non-empty, no slashes)
        do {
            System.out.print("Enter your name: ");
            name = scanner.nextLine().trim();
            if (name.isEmpty() || name.contains("/") || name.contains("\\")) {
                System.out.println("Invalid name. Please avoid slashes or empty names.");
            }
        } while (name.isEmpty() || name.contains("/") || name.contains("\\"));

        System.out.print("Create a password: ");
        String password = scanner.nextLine().trim();

        AccountOwner newAccount = new AccountOwner(nextAccountId++, name, password);
        accounts.add(newAccount);

        System.out.printf("Account created successfully! Your account ID is %d%n", newAccount.getAccountId());
    }

    // Method to log in existing users
    static AccountOwner login() {
        System.out.print("Enter your account ID: ");
        int id = getValidInt();

        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        for (AccountOwner acc : accounts) {
            if (acc.getAccountId() == id && acc.getPassword().equals(password)) {
                System.out.println("Login successful! Welcome back, " + acc.getName());
                return acc;
            }
        }

        System.out.println("Invalid ID or password.");
        return null;
    }

    // Banking menu after login
    static void runBankMenu(AccountOwner owner) {
        while (true) {
            System.out.println("\n--- Banking Menu ---");
            System.out.println("Type (0) to log out, (2) to withdraw, (3) to add money, (4) account overview");
            int choice = getValidInt();

            if (choice == 0) {
                System.out.println("Logging out...");
                break;
            } else if (choice == 2) {
                BigDecimal withdrawn = withdraw(owner.getBalance());
                owner.setBalance(owner.getBalance().subtract(withdrawn));
            } else if (choice == 3) {
                BigDecimal deposit = addMoney(owner.getBalance());
                owner.setBalance(owner.getBalance().add(deposit));
            } else if (choice == 4) {
                owner.showAccountOverview();
            } else {
                System.out.println("Please choose one of the listed options!");
            }
        }
    }

    // Deposit money safely
    static BigDecimal addMoney(BigDecimal balance) {
        while (true) {
            try {
                System.out.print("Enter amount to deposit: ");
                String input = scanner.nextLine();
                BigDecimal deposit = new BigDecimal(input);

                if (deposit.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Invalid amount! Must be positive.");
                } else {
                    System.out.printf("You deposited $%s successfully!\n", deposit.toPlainString());
                    return deposit;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a numeric value.");
            }
        }
    }

    // Withdraw money safely
    static BigDecimal withdraw(BigDecimal balance) {
        while (true) {
            try {
                System.out.print("Enter amount to withdraw: ");
                String input = scanner.nextLine();
                BigDecimal withdrawal = new BigDecimal(input);

                if (withdrawal.compareTo(BigDecimal.ZERO) < 0) {
                    System.out.println("Invalid amount! Must be greater than zero.");
                } else if (withdrawal.compareTo(balance) > 0) {
                    System.out.println("Not enough funds!");
                } else {
                    System.out.printf("You withdrew $%s successfully!\n", withdrawal.toPlainString());
                    return withdrawal;
                }

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a numeric value.");
            }
        }
    }

    // Helper to get a valid integer
    static int getValidInt() {
        while (true) {
            try {
                int value = scanner.nextInt();
                scanner.nextLine(); // clear newline
                return value;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Enter a number: ");
                scanner.nextLine(); // clear invalid input
            }
        }
    }
}
