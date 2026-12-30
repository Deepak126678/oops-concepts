import java.util.Locale;

/**
 * Problem: Design a `BankAccount` class that tracks a single account balance
 * and enforces its own deposit and withdrawal rules.
 *
 * Key OOP Concepts & Why They Are Used Here:
 * 1. Encapsulation & Data Hiding (`private` fields):
 *    - Why make `balance` private instead of `public`?
 *      If `balance` were public, external code could write `acc.balance = -999;`
 *      and bypass all business rules. Making it `private` forces every change
 *      to go through `deposit()` and `withdraw()`.
 * 2. Invariant Enforcement (Self-Validating Object):
 *    - An invariant is a rule that must always hold true (e.g., `balance >= 0`).
 *      The `BankAccount` object itself validates every state transition (`amount > 0`
 *      and `amount <= balance`), so callers cannot put the account into an invalid state.
 * 3. Immutability of Identity (`final` fields):
 *    - `accountNumber` and `ownerName` are marked `final` because an account's
 *      identity does not change after creation.
 */
class BankAccount {
    // Identity fields: fixed for the lifetime of the account
    private final String accountNumber;
    private final String ownerName;

    // Encapsulated state: unreachable from outside; starts at 0
    private double balance = 0;

    /**
     * Creates a new BankAccount with the given account number and owner, starting at $0.00.
     *
     * @param accountNumber unique identifier for the account
     * @param ownerName     name of the account holder
     */
    public BankAccount(String accountNumber, String ownerName) {
        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
    }

    /**
     * Deposits a positive amount into the account.
     *
     * @param amount amount to deposit (must be > 0)
     * @return true if deposited; false if amount <= 0 (state unchanged)
     */
    public boolean deposit(double amount) {
        // Guard: reject zero or negative deposits to preserve account integrity
        if (amount > 0) {
            balance += amount;
            return true;
        }
        return false;
    }

    /**
     * Withdraws a positive amount if sufficient funds are available.
     *
     * @param amount amount to withdraw (must be > 0 and <= balance)
     * @return true if withdrawn; false otherwise (state unchanged)
     */
    public boolean withdraw(double amount) {
        // Guard: prevent negative/zero withdrawals and overdrafts
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    /**
     * Returns the current balance without modifying state.
     *
     * @return current account balance
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Formats the account summary with exactly two decimal places and no thousand separators.
     * Using Locale.US guarantees '.' as the decimal separator across all environments.
     *
     * @return formatted summary string
     */
    public String getSummary() {
        return String.format(Locale.US,
                "%s (%s) | Balance: $%.2f",
                ownerName, accountNumber, balance);
    }
}

public class BankAccountDesign {
    public static void main(String[] args) {
        // Test 1: Initial state starts at 0
        BankAccount acc = new BankAccount("ACC-123", "John Doe");
        assert acc.getBalance() == 0.0 : "Initial balance should be 0";
        assert acc.getSummary().equals("John Doe (ACC-123) | Balance: $0.00");

        // Test 2: Valid deposit & summary formatting
        assert acc.deposit(500) : "Deposit of 500 should succeed";
        System.out.println(acc.getSummary());
        assert acc.getSummary().equals("John Doe (ACC-123) | Balance: $500.00");

        // Test 3: Invalid deposits (0 and negative) leave balance unchanged
        assert !acc.deposit(0) : "Zero deposit should fail";
        assert !acc.deposit(-50) : "Negative deposit should fail";
        assert acc.getBalance() == 500.0 : "Balance should remain 500.0";

        // Test 4: Valid withdrawal
        assert acc.withdraw(150.50) : "Withdrawal of 150.50 should succeed";
        assert Math.abs(acc.getBalance() - 349.50) < 1e-9 : "Balance should be 349.50";
        System.out.println(acc.getSummary());

        // Test 5: Invalid withdrawals (0, negative, and overdraft) leave balance unchanged
        assert !acc.withdraw(0) : "Zero withdrawal should fail";
        assert !acc.withdraw(-10) : "Negative withdrawal should fail";
        assert !acc.withdraw(400.0) : "Overdraft withdrawal should fail";
        assert Math.abs(acc.getBalance() - 349.50) < 1e-9 : "Balance should remain 349.50";

        System.out.println("All BankAccountDesign tests passed!");
    }
}
