import java.util.*;
import java.util.function.Predicate;

// Zero-based positions. A circular chain links its tail back to the head.
class Chain<T> implements Iterable<T> {
    static class Node<T> {
        T value;
        Node<T> next, prev;
        Node(T value) { this.value=value; }
    }
    final boolean circular, doubly;
    Node<T> head, tail;
    int size;
    Chain(boolean circular, boolean doubly) { this.circular=circular; this.doubly=doubly; }
    void add(T value) { insert(size,value); }
    void insert(int index,T value) {
        if (index<0 || index>size) throw new IndexOutOfBoundsException(index);
        Node<T> n=new Node<>(value);
        if (size==0) head=tail=n;
        else if (index==0) {
            n.next=head;
            if (doubly) head.prev=n;
            head=n;
        } else {
            Node<T> before=index==size ? tail : nodeAt(index-1);
            n.next=before.next;
            before.next=n;
            if (doubly) {
                n.prev=before;
                if (n.next!=null) n.next.prev=n;
            }
            if (index==size) tail=n;
        }
        size++;
        if (circular) tail.next=head;
    }
    Node<T> nodeAt(int index) {
        Objects.checkIndex(index,size);
        Node<T> n=head;
        for (int i=0; i<index; i++) n=n.next;
        return n;
    }
    boolean remove(Predicate<T> match) {
        Node<T> before=null, n=head;
        for (int i=0; i<size; i++) {
            if (match.test(n.value)) {
                if (size==1) head=tail=null;
                else {
                    if (before==null) head=n.next;
                    else before.next=n.next;
                    if (n==tail) tail=before;
                    else if (doubly) n.next.prev=before;
                    if (circular) tail.next=head;
                }
                size--; n.next=n.prev=null;
                return true;
            }
            before=n; n=n.next;
        }
        return false;
    }
    List<T> find(Predicate<T> match) {
        List<T> result=new ArrayList<>();
        for (T item : this) if (match.test(item)) result.add(item);
        return result;
    }
    T first(Predicate<T> match) {
        for (T item : this) if (match.test(item)) return item;
        throw new NoSuchElementException();
    }
    List<T> reverse() {
        if (!doubly) throw new UnsupportedOperationException();
        List<T> result=new ArrayList<>();
        for (Node<T> n=tail; n!=null; n=n.prev) result.add(n.value);
        return result;
    }
    public Iterator<T> iterator() {
        return new Iterator<>() {
            Node<T> next=head;
            int remaining=size;
            public boolean hasNext() { return remaining>0; }
            public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                T value=next.value; next=next.next; remaining--; return value;
            }
        };
    }
    public String toString() { return find(x->true).toString(); }
}
