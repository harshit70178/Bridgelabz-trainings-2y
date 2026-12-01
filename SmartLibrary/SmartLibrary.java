import java.util.NoSuchElementException;
import java.util.Scanner;

public class SmartLibrary {
    private static BookNode head;
    private static final ReadingHistory history = new ReadingHistory();
    private static final ReturnStack returns = new ReturnStack();
    private static final ReservationQueue waitlist = new ReservationQueue();
    private static final Scanner input = new Scanner(System.in);

    private static void addBook(Book book) {
        BookNode node = new BookNode(book);
        if (head == null || head.data.bookId > book.bookId) {
            node.next = head;
            head = node;
            return;
        }
        BookNode current = head;
        while (current.next != null && current.next.data.bookId <= book.bookId)
            current = current.next;
        node.next = current.next;
        current.next = node;
    }

    public static BookNode removeDuplicates(BookNode head) {
        BookNode current = head;
        while (current != null && current.next != null) {
            if (current.data.bookId == current.next.data.bookId) {
                // Skip the duplicate, then check the same book again.
                current.next = current.next.next;
            } else {
                current = current.next;
            }
        }
        return head;
    }

    public static int searchByTitleRecursive(BookNode head, String query) {
        if (head == null) {
            return 0; // Reached the end of the catalog.
        }
        boolean match = head.data.title.toLowerCase()
                .contains(query.toLowerCase());
        if (match) {
            System.out.println("Found: " + head.data);
            return 1 + searchByTitleRecursive(head.next, query);
        }
        return searchByTitleRecursive(head.next, query);
    }

    private static String read(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String line = input.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Please enter a value.");
        }
    }

    private static int number(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(read(prompt));
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static double price() {
        while (true) {
            try {
                double value = Double.parseDouble(read("Price in rupees:"));
                if (Double.isFinite(value) && value >= 0) return value;
            } catch (NumberFormatException ignored) {
                // Repeat the prompt below.
            }
            System.out.println("Enter a valid nonnegative price.");
        }
    }

    private static void enterBook() {
        int id = number("Book ID:");
        String title = read("Title:");
        String author = read("Author:");
        double bookPrice = price();
        Book book = new Book(id, title, author, bookPrice);
        addBook(book);
    }

    private static Book selectBook() {
        int id = number("Catalog book ID:");
        for (BookNode node = head; node != null; node = node.next)
            if (node.data.bookId == id) return node.data;
        System.out.println("Book ID missing from catalog. Use option 1 to add it.");
        return null;
    }

    private static void catalog() {
        for (BookNode node = head; node != null; node = node.next)
            System.out.print(node.data + " -> ");
        System.out.println("null");
    }

    public static void main(String[] args) {
        try {
            System.out.println("Smart Library Management System");
            while (true) {
                System.out.println("\nCatalog   1 Add book   2 Show catalog   3 Remove duplicates   4 Search title");
                System.out.println("History   5 View book and add to history   6 Remove history entry");
                System.out.println("          7 Display forward (oldest first)   8 Display backward (newest first)");
                System.out.println("Drop-box  9 Return book   10 Peek   11 Process return");
                System.out.println("Data Structures waitlist   12 Join   13 Allocate   14 Show   0 Exit");
                switch (number("Choose an option:")) {
                    case 0: return;
                    case 1:
                        enterBook();
                        System.out.println("Book added to catalog. Use option 5 to view it and record it in history.");
                        break;
                    case 2: catalog(); break;
                    case 3:
                        head = removeDuplicates(head);
                        System.out.println("Unique Catalog:");
                        catalog();
                        break;
                    case 4:
                        int count = searchByTitleRecursive(head, read("Title keyword:"));
                        System.out.println("Total Matches Found: " + count);
                        break;
                    case 5:
                        Book viewed = selectBook();
                        if (viewed != null) {
                            history.addHistory(viewed);
                            System.out.println("Viewed: " + viewed + " by " + viewed.author);
                        }
                        break;
                    case 6:
                        System.out.println(history.removeHistory(number("Book ID:"))
                                ? "Entry removed." : "Entry missing from history.");
                        break;
                    case 7: history.displayForward(); break;
                    case 8: history.displayBackward(); break;
                    case 9:
                        Book returned = selectBook();
                        if (returned != null) {
                            returns.returnBook(returned);
                            System.out.println("Returned: " + returned);
                        }
                        break;
                    case 10:
                        Book top = returns.peekTopReturn();
                        System.out.println(top == null ? "Drop-box is empty" : "Top of Drop-Box: " + top);
                        break;
                    case 11:
                        Book processed = returns.processReturn();
                        if (processed != null) System.out.println("Processed Return: " + processed);
                        break;
                    case 12: waitlist.joinWaitlist(read("Student name:")); break;
                    case 13:
                        String name = waitlist.allocateBook();
                        System.out.println(name == null ? "Waitlist is empty." : "Allocated book to: " + name);
                        break;
                    case 14: waitlist.displayWaitlist(); break;
                    default: System.out.println("Choose a menu number from 0 to 14.");
                }
            }
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nInput closed.");
        }
    }
}
