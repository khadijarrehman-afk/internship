import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

// Custom Exception 1
class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}

// Custom Exception 2
class InvalidPINException extends Exception {

    public InvalidPINException(String message) {
        super(message);
    }
}

// Transaction Log Class
class TransactionLog {

    private LocalDateTime timestamp;
    private String type;
    private double amount;
    private double balance;

    public TransactionLog(String type, double amount, double balance) {

        timestamp = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.balance = balance;
    }

    public void display() {

        DateTimeFormatter format =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

        System.out.printf(
            "%-22s %-15s %-12.2f %-12.2f%n",
            timestamp.format(format),
            type,
            amount,
            balance
        );
    }
}

// Abstract Account Class
abstract class Account {

    private String accountNumber;
    private double balance;
    private String pin;

    private ArrayList<TransactionLog> transactions;

    public Account(String accountNumber, double balance, String pin) {

        if (accountNumber == null || accountNumber.trim().isEmpty()
                || balance < 0 || pin == null
                || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("Invalid account details!");
        }

        this.accountNumber = accountNumber;
        this.balance = balance;
        this.pin = pin;

        transactions = new ArrayList<>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public void verifyPIN(String enteredPIN)
            throws InvalidPINException {

        if (!pin.equals(enteredPIN)) {
            throw new InvalidPINException("Incorrect PIN!");
        }
    }

    public void deposit(String enteredPIN, double amount)
            throws InvalidPINException {

        verifyPIN(enteredPIN);

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive!"
            );
        }

        balance += amount;

        recordTransaction("DEPOSIT", amount);
    }

    public abstract void withdraw(String pin, double amount)
            throws InvalidPINException, InsufficientFundsException;

    protected void updateBalance(double amount) {
        balance += amount;
    }

    protected void recordTransaction(String type, double amount) {

        transactions.add(
            new TransactionLog(type, amount, balance)
        );
    }

    public ArrayList<TransactionLog> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public abstract String getAccountType();
}

// Savings Account Class
class SavingsAccount extends Account {

    private double interestRate;

    public SavingsAccount(
            String number, double balance,
            String pin, double interestRate) {

        super(number, balance, pin);

        if (interestRate < 0) {
            throw new IllegalArgumentException("Invalid interest rate!");
        }

        this.interestRate = interestRate;
    }

    public double calculateInterest() {

        return getBalance() * interestRate / 100;
    }

    public void applyInterest(String enteredPIN)
            throws InvalidPINException {

        verifyPIN(enteredPIN);

        double interest = calculateInterest();

        updateBalance(interest);

        recordTransaction("INTEREST", interest);
    }

    @Override
    public void withdraw(String enteredPIN, double amount)
            throws InvalidPINException, InsufficientFundsException {

        verifyPIN(enteredPIN);

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive!"
            );
        }

        if (amount > getBalance()) {
            throw new InsufficientFundsException(
                "Insufficient savings balance!"
            );
        }

        updateBalance(-amount);

        recordTransaction("WITHDRAWAL", amount);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}

// Checking Account Class
class CheckingAccount extends Account {

    private double overdraftLimit;

    public CheckingAccount(
            String number, double balance,
            String pin, double overdraftLimit) {

        super(number, balance, pin);

        if (overdraftLimit < 0) {
            throw new IllegalArgumentException(
                "Invalid overdraft limit!"
            );
        }

        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(String enteredPIN, double amount)
            throws InvalidPINException, InsufficientFundsException {

        verifyPIN(enteredPIN);

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Amount must be positive!"
            );
        }

        if (amount > getBalance() + overdraftLimit) {
            throw new InsufficientFundsException(
                "Overdraft limit exceeded!"
            );
        }

        updateBalance(-amount);

        recordTransaction("WITHDRAWAL", amount);
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }
}

// Customer Class
class Customer {

    private String customerId;
    private String name;

    private ArrayList<Account> accounts;

    public Customer(String customerId, String name) {

        this.customerId = customerId;
        this.name = name;

        accounts = new ArrayList<>();
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    public Account findAccount(String number) {

        for (Account account : accounts) {

            if (account.getAccountNumber().equals(number)) {
                return account;
            }
        }

        return null;
    }

    public void displayAccounts() {

        System.out.println("\nCustomer: " + name);

        System.out.printf(
            "%-15s %-15s %-15s%n",
            "Account No.", "Type", "Balance"
        );

        System.out.println("---------------------------------------------");

        for (Account account : accounts) {

            System.out.printf(
                "%-15s %-15s Rs. %-12.2f%n",
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance()
            );
        }
    }
}

// Main ATM Class
public class ATM {

    static Scanner input = new Scanner(System.in);

    static Customer customer =
        new Customer("C101", "Khadija");

    // Create sample accounts
    public static void initializeAccounts() {

        customer.addAccount(
            new SavingsAccount("S1001", 10000, "1234", 5.0)
        );

        customer.addAccount(
            new CheckingAccount("C1001", 5000, "5678", 2000)
        );
    }

    // Authenticate Account
    public static Account authenticate() {

        System.out.print("Enter Account Number: ");
        String number = input.nextLine();

        Account account = customer.findAccount(number);

        if (account == null) {
            System.out.println("Account not found!");
            return null;
        }

        System.out.print("Enter PIN: ");
        String pin = input.nextLine();

        try {

            account.verifyPIN(pin);

            System.out.println("PIN verified successfully!");

            return account;

        } catch (InvalidPINException e) {

            System.out.println(e.getMessage());

            return null;
        }
    }

    // Deposit Money
    public static void deposit() {

        Account account = authenticate();

        if (account == null) return;

        try {

            System.out.print("Enter amount: ");
            double amount = Double.parseDouble(input.nextLine());

            // PIN is verified again before deposit
            System.out.print("Re-enter PIN: ");
            String pin = input.nextLine();

            account.deposit(pin, amount);

            System.out.println("Deposit successful!");

            System.out.printf(
                "New Balance: Rs. %.2f%n",
                account.getBalance()
            );

        } catch (NumberFormatException e) {

            System.out.println("Invalid amount!");

        } catch (InvalidPINException | IllegalArgumentException e) {

            System.out.println(e.getMessage());
        }
    }

    // Withdraw Money
    public static void withdraw() {

        Account account = authenticate();

        if (account == null) return;

        try {

            System.out.print("Enter withdrawal amount: ");
            double amount = Double.parseDouble(input.nextLine());

            System.out.print("Re-enter PIN: ");
            String pin = input.nextLine();

            account.withdraw(pin, amount);

            System.out.println("Withdrawal successful!");

            System.out.printf(
                "Remaining Balance: Rs. %.2f%n",
                account.getBalance()
            );

        } catch (NumberFormatException e) {

            System.out.println("Invalid amount!");

        } catch (InvalidPINException |
                 InsufficientFundsException |
                 IllegalArgumentException e) {

            System.out.println(e.getMessage());
        }
    }

    // Apply Interest
    public static void applyInterest() {

        Account account = authenticate();

        if (account == null) return;

        if (account instanceof SavingsAccount) {

            SavingsAccount savings = (SavingsAccount) account;

            try {

                double interest = savings.calculateInterest();

                savings.applyInterest(
                    getPINAgain()
                );

                System.out.printf(
                    "Interest added: Rs. %.2f%n", interest
                );

                System.out.printf(
                    "New Balance: Rs. %.2f%n",
                    savings.getBalance()
                );

            } catch (InvalidPINException e) {

                System.out.println(e.getMessage());
            }

        } else {

            System.out.println(
                "Interest is only available on savings accounts!"
            );
        }
    }

    // Ask PIN again
    public static String getPINAgain() {

        System.out.print("Re-enter PIN: ");

        return input.nextLine();
    }

    // Display Transaction History
    public static void showHistory() {

        Account account = authenticate();

        if (account == null) return;

        System.out.println("\n----------- TRANSACTION HISTORY -----------");

        System.out.printf(
            "%-22s %-15s %-12s %-12s%n",
            "Date & Time", "Type", "Amount", "Balance"
        );

        for (TransactionLog t : account.getTransactions()) {
            t.display();
        }

        if (account.getTransactions().isEmpty()) {
            System.out.println("No transactions found!");
        }
    }

    // Main Menu
    public static void main(String[] args) {

        initializeAccounts();

        int choice = 0;

        do {

            System.out.println("\n==================================");
            System.out.println("       CORE BANKING SYSTEM");
            System.out.println("==================================");

            System.out.println("1. View Accounts");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Apply Savings Interest");
            System.out.println("5. Transaction History");
            System.out.println("6. Exit");

            System.out.print("\nEnter your choice: ");

            try {

                choice = Integer.parseInt(input.nextLine());

                switch (choice) {

                    case 1:
                        customer.displayAccounts();
                        break;

                    case 2:
                        deposit();
                        break;

                    case 3:
                        withdraw();
                        break;

                    case 4:
                        applyInterest();
                        break;

                    case 5:
                        showHistory();
                        break;

                    case 6:
                        System.out.println(
                            "Thank you for using our ATM!"
                        );
                        break;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (NumberFormatException e) {

                choice = 0;

                System.out.println("Enter a valid menu number!");
            }

        } while (choice != 6);

        input.close();
    }
}
