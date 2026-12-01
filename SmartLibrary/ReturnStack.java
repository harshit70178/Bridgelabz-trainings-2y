class ReturnStack {
    private BookNode top;

    public void returnBook(Book book) {
        BookNode node = new BookNode(book);
        node.next = top;
        top = node;
    }

    public Book peekTopReturn() {
        return top == null ? null : top.data;
    }

    public Book processReturn() {
        if (top == null) {
            System.out.println("Drop-box is empty");
            return null;
        }
        Book book = top.data;
        top = top.next;
        return book;
    }
}
