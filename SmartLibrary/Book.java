class Book {
    final int bookId;
    final String title, author;
    final double price;

    public Book(int bookId, String title, String author, double price) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.price = price;
    }

    public String toString() {
        return "[" + bookId + "] " + title + " (Rs. " + price + ")";
    }
}

class BookNode {
    final Book data;
    BookNode next;

    public BookNode(Book data) {
        this.data = data;
    }
}
