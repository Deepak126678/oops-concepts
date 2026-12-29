/**
 * Problem: Design a Book class that represents one physical library copy.
 * Its title, author, and ISBN identify the copy, while its availability
 * transitions between Available and Borrowed.
 *
 * Concepts demonstrated:
 * - Encapsulation: `available` is private and can only be changed via `borrow()`
 *   and `returnBook()`, preventing callers from mutating state directly.
 * - Immutability of identity: `title`, `author`, and `isbn` are `final`.
 * - Guarded state transitions: Invalid transitions (borrowing an already-borrowed
 *   book or returning an already-available book) return `false` without side effects.
 */
class Book {
    // Identity fields: fixed for the lifetime of the physical book copy
    private final String title;
    private final String author;
    private final String isbn;

    // Mutable state: every new copy starts available on the shelf
    private boolean available = true;

    /**
     * Creates a new library book copy with the given details, initially available.
     *
     * @param title  the book's title
     * @param author the book's author
     * @param isbn   the book's ISBN
     */
    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
    }

    /**
     * Checks out an available copy and marks it as borrowed.
     *
     * @return true if the copy was available and is now borrowed; false if already borrowed
     */
    public boolean borrow() {
        if (!available) {
            return false;
        }
        available = false;
        return true;
    }

    /**
     * Returns a borrowed copy to the shelf and marks it as available.
     *
     * @return true if the copy was borrowed and is now available; false if already available
     */
    public boolean returnBook() {
        if (available) {
            return false;
        }
        available = true;
        return true;
    }

    /**
     * Checks whether the copy is currently on the shelf without changing its state.
     *
     * @return true if available, false if borrowed
     */
    public boolean isAvailable() {
        return available;
    }

    /**
     * Returns the copy's formatted details and current availability status.
     *
     * @return string in the format "<title> by <author> (ISBN: <isbn>) - <status>"
     */
    public String getInfo() {
        String status = available ? "Available" : "Borrowed";
        return title + " by " + author + " (ISBN: " + isbn + ") - " + status;
    }
}

public class BookDesign {
    public static void main(String[] args) {
        // Test 1: Initial state (Available)
        Book book = new Book("Clean Code", "Robert Martin", "978-0132350884");
        System.out.println(book.getInfo());
        assert book.isAvailable() : "New book should start available";
        assert book.getInfo().equals("Clean Code by Robert Martin (ISBN: 978-0132350884) - Available")
            : "Initial getInfo() format mismatch";

        // Test 2: Borrow an available book
        assert book.borrow() : "Borrowing an available book should succeed";
        assert !book.isAvailable() : "Book should not be available after borrowing";
        System.out.println(book.getInfo());
        assert book.getInfo().equals("Clean Code by Robert Martin (ISBN: 978-0132350884) - Borrowed")
            : "Borrowed getInfo() format mismatch";

        // Test 3: Borrow an already-borrowed book (should fail, state unchanged)
        assert !book.borrow() : "Borrowing an already-borrowed book should return false";
        assert !book.isAvailable() : "Book should remain borrowed";

        // Test 4: Return a borrowed book
        assert book.returnBook() : "Returning a borrowed book should succeed";
        assert book.isAvailable() : "Book should be available after returning";

        // Test 5: Return an already-available book (should fail, state unchanged)
        assert !book.returnBook() : "Returning an already-available book should return false";
        assert book.isAvailable() : "Book should remain available";

        System.out.println("All BookDesign tests passed!");
    }
}
