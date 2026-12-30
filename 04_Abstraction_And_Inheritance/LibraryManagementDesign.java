import java.util.ArrayList;
import java.util.List;

/**
 * Problem: Build a Library collection manager that lends Books and DVDs,
 * tracks availability, computes type-specific late fees, and protects
 * internal state from outside modification.
 *
 * Key OOP Concepts & Why They Are Used Here:
 * 1. Abstract Base Class (`abstract class LibraryItem`):
 *    - Why an `abstract class` instead of duplicating fields in `Book` and `DVD`?
 *      Every library item shares `title`, `status`, `borrow()`, `giveBack()`,
 *      `isAvailable()`, and `describe()`. Putting them in `LibraryItem` avoids
 *      code duplication while `abstract` methods (`getType()`, `lateFee()`) force
 *      each subclass to supply its own type label and fee rule.
 * 2. Type-Safe State (`enum Status`):
 *    - Using `Status.AVAILABLE` / `Status.BORROWED` is clearer and safer than
 *      raw strings or booleans, making state transitions self-documenting.
 * 3. Polymorphism & Open/Closed Principle (OCP):
 *    - `Library` stores `List<LibraryItem>` and delegates `borrow()`, `giveBack()`,
 *      `lateFee()`, and `describe()` without `instanceof` checks. Adding a new
 *      item type (e.g., `Magazine`) later requires zero changes to `Library`'s
 *      lending, returning, fee, or reporting logic.
 * 4. Encapsulation & Boundary Guards:
 *    - `items` and all item fields are `private` so callers cannot mutate
 *      collection order or item status directly. `exists(id)` guards every
 *      lookup so out-of-bounds IDs safely return `false`, `0`, or `"Not found"`.
 */
enum Status {
    AVAILABLE,
    BORROWED
}

abstract class LibraryItem {
    // Shared immutable identity and encapsulated availability state
    private final String title;
    private Status status = Status.AVAILABLE;

    protected LibraryItem(String title) {
        this.title = title;
    }

    /**
     * Marks the item as borrowed if it is currently available.
     *
     * @return true if borrowed; false if already borrowed
     */
    public boolean borrow() {
        if (status == Status.BORROWED) {
            return false;
        }
        status = Status.BORROWED;
        return true;
    }

    /**
     * Returns a borrowed item back to available status.
     *
     * @return true if returned; false if it was not borrowed
     */
    public boolean giveBack() {
        if (status == Status.AVAILABLE) {
            return false;
        }
        status = Status.AVAILABLE;
        return true;
    }

    public boolean isAvailable() {
        return status == Status.AVAILABLE;
    }

    /**
     * Template method: combines subclass type (`getType()`), `title`, and current status.
     */
    public String describe() {
        String state = isAvailable() ? "Available" : "Borrowed";
        return getType() + ": " + title + " (" + state + ")";
    }

    protected abstract String getType();

    public abstract double lateFee(int daysLate);
}

/**
 * Book item: $2 per day late, no cap; 0 for zero or negative days.
 */
class Book extends LibraryItem {
    private final String author;

    public Book(String title, String author) {
        super(title);
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }

    @Override
    protected String getType() {
        return "Book";
    }

    @Override
    public double lateFee(int daysLate) {
        return Math.max(daysLate, 0) * 2.0;
    }
}

/**
 * DVD item: $5 per day late, capped at 50; 0 for zero or negative days.
 */
class DVD extends LibraryItem {
    private final int durationMinutes;

    public DVD(String title, int durationMinutes) {
        super(title);
        this.durationMinutes = durationMinutes;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    protected String getType() {
        return "DVD";
    }

    @Override
    public double lateFee(int daysLate) {
        return Math.min(Math.max(daysLate, 0) * 5.0, 50.0);
    }
}

/**
 * Manages the library collection using the `LibraryItem` abstraction.
 */
class Library {
    private final List<LibraryItem> items = new ArrayList<>();

    public int addBook(String title, String author) {
        return add(new Book(title, author));
    }

    public int addDVD(String title, int durationMinutes) {
        return add(new DVD(title, durationMinutes));
    }

    private int add(LibraryItem item) {
        items.add(item);
        return items.size() - 1;
    }

    private boolean exists(int id) {
        return id >= 0 && id < items.size();
    }

    public boolean borrowItem(int id) {
        return exists(id) && items.get(id).borrow();
    }

    public boolean returnItem(int id) {
        return exists(id) && items.get(id).giveBack();
    }

    public double lateFee(int id, int daysLate) {
        return exists(id) ? items.get(id).lateFee(daysLate) : 0;
    }

    public String describe(int id) {
        return exists(id) ? items.get(id).describe() : "Not found";
    }

    public int availableCount() {
        int count = 0;
        for (LibraryItem item : items) {
            if (item.isAvailable()) {
                count++;
            }
        }
        return count;
    }
}

public class LibraryManagementDesign {
    public static void main(String[] args) {
        Library library = new Library();

        // Test 1: Adding items assigns 0-based IDs
        int bookId = library.addBook("Wings of Fire", "A.P.J. Abdul Kalam");
        int dvdId = library.addDVD("Lagaan", 224);
        assert bookId == 0 && dvdId == 1 : "IDs should start at 0 in insertion order";
        assert library.availableCount() == 2 : "Both items should start available";

        // Test 2: Borrowing and duplicate-borrow protection
        assert library.borrowItem(0) : "First borrow of item 0 should succeed";
        assert !library.borrowItem(0) : "Second borrow of item 0 should fail";
        assert library.describe(0).equals("Book: Wings of Fire (Borrowed)");
        assert library.availableCount() == 1 : "Only 1 item should remain available";

        // Test 3: Late fees (DVD capped at 50, Book uncapped, non-positive days -> 0)
        assert Math.abs(library.lateFee(1, 20) - 50.0) < 1e-9 : "DVD late fee should cap at 50";
        assert Math.abs(library.lateFee(0, 10) - 20.0) < 1e-9 : "Book late fee for 10 days should be 20";
        assert Math.abs(library.lateFee(0, -3) - 0.0) < 1e-9 : "Negative days should have 0 fee";

        // Test 4: Returning items
        assert library.returnItem(0) : "Returning borrowed item 0 should succeed";
        assert !library.returnItem(0) : "Returning already-available item 0 should fail";
        assert library.describe(0).equals("Book: Wings of Fire (Available)");
        assert library.availableCount() == 2;

        // Test 5: Non-existent ID handling
        assert !library.borrowItem(7) : "Non-existent ID borrow should fail";
        assert !library.returnItem(7) : "Non-existent ID return should fail";
        assert Math.abs(library.lateFee(7, 5) - 0.0) < 1e-9 : "Non-existent ID fee should be 0";
        assert library.describe(7).equals("Not found") : "Non-existent ID describe should be Not found";

        System.out.println("All LibraryManagementDesign tests passed!");
    }
}
