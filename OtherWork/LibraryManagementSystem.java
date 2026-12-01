public class LibraryManagementSystem {


    public static int removeDuplicates(Book[] books, int n) {
        if (n <= 1) {
            return n;
        }

        int uniqueIndex = 0;

        for (int i = 1; i < n; i++) {
            if (books[i].bookId != books[uniqueIndex].bookId) {
                uniqueIndex++;
                books[uniqueIndex] = books[i];
            }
        }

        return uniqueIndex + 1;
    }


    public static void searchByTitle(Book[] books, int count, String query) {
        System.out.println("\nSearch Results for '" + query + "':");

        String lowerQuery = query.toLowerCase();
        boolean found = false;

        for (int i = 0; i < count; i++) {
            if (books[i].title.toLowerCase().contains(lowerQuery)) {
                System.out.println("- Found: [" + books[i].bookId + "] "
                        + books[i].title + " (Rs. " + books[i].price + ")");
                found = true;
            }
        }

        if (!found) {
            System.out.println("No matching books found.");
        }
    }


    public static void sortByPrice(Book[] books, int count) {
        int swaps = 0;

        for (int i = 0; i < count - 1; i++) {
            int minIndex = i;

            for (int j = i + 1; j < count; j++) {
                if (books[j].price < books[minIndex].price) {
                    minIndex = j;
                }
            }

            if (minIndex != i) {
                Book temp = books[i];
                books[i] = books[minIndex];
                books[minIndex] = temp;
                swaps++;
            }
        }

        System.out.println("\nBooks Sorted by Price:");
        for (int i = 0; i < count; i++) {
            System.out.println((i + 1) + ". [" + books[i].bookId + "] "
                    + books[i].title + " - Rs. " + books[i].price);
        }
        System.out.println("Total Swaps: " + swaps);
    }


    public static int searchByPrice(Book[] books, int count, double targetPrice) {
        int left = 0;
        int right = count - 1;

        while (left <= right) {
            int mid = left + (right - left) / 2;

            if (Double.compare(books[mid].price, targetPrice) == 0) {
                return mid;
            }

            if (books[mid].price < targetPrice) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return -1;
    }


    public static int minBooksForTargetCost(Book[] books, int count, double targetCost) {
        if (count == 0 || targetCost <= 0) {
            return 0;
        }

        int left = 0;
        int minLength = Integer.MAX_VALUE;
        double currentSum = 0.0;

        for (int right = 0; right < count; right++) {
            currentSum += books[right].price;

            while (currentSum >= targetCost) {
                int currentLength = right - left + 1;
                minLength = Math.min(minLength, currentLength);
                currentSum -= books[left].price;
                left++;
            }
        }

        return minLength == Integer.MAX_VALUE ? 0 : minLength;
    }

    private static void printBooks(Book[] books, int count) {
        for (int i = 0; i < count; i++) {
            System.out.println("[" + books[i].bookId + "] " + books[i].title
                    + " - Rs. " + books[i].price);
        }
    }

    public static void main(String[] args) {
        Book[] books = {
                new Book(101, "Data Structures", "Mark", 400.0),
                new Book(101, "Data Structures", "Mark", 400.0),
                new Book(102, "Java Basics", "James", 300.0),
                new Book(103, "Python Guide", "Guido", 600.0),
                new Book(104, "Database Systems", "Raghu", 500.0),
                new Book(105, "Computer Networks", "Andrew", 700.0)
        };

        int n = books.length;

        System.out.println("========== SMART LIBRARY MANAGEMENT SYSTEM ==========");

        // Task 1
        n = removeDuplicates(books, n);
        System.out.println("\n1. After Removing Duplicates");
        System.out.println("Unique Books Count: " + n);
        printBooks(books, n);

        // Task 2
        searchByTitle(books, n, "data");

        // Task 3
        sortByPrice(books, n);

        // Task 4
        double targetPrice = 500.0;
        System.out.println("\nSearching for Price Rs. " + targetPrice + "...");
        int index = searchByPrice(books, n, targetPrice);

        if (index != -1) {
            System.out.println("Result: Book found at index " + index + ": ["
                    + books[index].bookId + "] " + books[index].title
                    + " (Rs. " + books[index].price + ")");
        } else {
            System.out.println("Result: No book found with that price.");
        }

        // Task 5
        double targetCost = 1000.0;
        System.out.println("\nFinding minimum consecutive books whose total price >= Rs. "
                + targetCost + "...");
        int minimumBooks = minBooksForTargetCost(books, n, targetCost);
        System.out.println("Minimum Consecutive Books Needed: " + minimumBooks);
    }
}
