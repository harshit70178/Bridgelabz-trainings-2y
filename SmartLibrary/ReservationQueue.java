class ReservationQueue {
    private static class StudentNode {
        final String name;
        StudentNode next;

        StudentNode(String name) {
            this.name = name;
        }
    }

    private StudentNode front, rear;

    public void joinWaitlist(String studentName) {
        StudentNode node = new StudentNode(studentName);
        if (rear == null) front = node;
        else rear.next = node;
        rear = node;
    }

    public String allocateBook() {
        if (front == null) return null;
        String name = front.name;
        front = front.next;
        if (front == null) rear = null;
        return name;
    }

    public void displayWaitlist() {
        System.out.print("Current Waitlist: ");
        if (front == null) System.out.print("empty");
        for (StudentNode node = front; node != null; node = node.next) {
            System.out.print(node.name);
            if (node.next != null) System.out.print(" -> ");
        }
        System.out.println();
    }
}
