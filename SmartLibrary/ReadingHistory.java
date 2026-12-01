class HistoryNode {
    final Book data;
    HistoryNode prev, next;

    public HistoryNode(Book data) {
        this.data = data;
    }
}

class ReadingHistory {
    private HistoryNode head, tail;

    public void addHistory(Book book) {
        HistoryNode node = new HistoryNode(book);
        node.prev = tail;
        if (tail == null) head = node;
        else tail.next = node;
        tail = node;
    }

    public boolean removeHistory(int bookId) {
        HistoryNode current = head;
        while (current != null && current.data.bookId != bookId) {
            current = current.next;
        }
        if (current == null) {
            return false;
        }

        // Connect the nodes on either side of the removed entry.
        if (current.prev == null) {
            head = current.next;
        } else {
            current.prev.next = current.next;
        }

        if (current.next == null) {
            tail = current.prev;
        } else {
            current.next.prev = current.prev;
        }
        return true;
    }

    public void displayForward() {
        System.out.print("History (Forward): ");
        HistoryNode current = head;
        if (current == null) {
            System.out.println("No books viewed yet. Use option 5 to add a book to history.");
            return;
        }
        while (current != null) {
            System.out.print("[" + current.data.bookId + "] " + current.data.title);
            current = current.next;
            if (current != null) {
                System.out.print(" <-> ");
            }
        }
        System.out.println();
    }

    public void displayBackward() {
        System.out.print("History (Backward): ");
        HistoryNode current = tail;
        if (current == null) {
            System.out.println("No books viewed yet. Use option 5 to add a book to history.");
            return;
        }
        while (current != null) {
            System.out.print("[" + current.data.bookId + "] " + current.data.title);
            current = current.prev;
            if (current != null) {
                System.out.print(" <-> ");
            }
        }
        System.out.println();
    }
}
