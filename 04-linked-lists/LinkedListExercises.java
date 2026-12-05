import java.util.*;
import java.time.*;

public class LinkedListExercises {
    record Student(int roll,String name,int age,String grade) {}
    static class Students extends Chain<Student> {
        Students() { super(false,false); }
        Student byRoll(int roll) { return first(s->s.roll()==roll); }
        boolean delete(int roll) { return remove(s->s.roll()==roll); }
        void grade(int roll,String grade) {
            for (Node<Student> n=head;n!=null;n=n.next) {
                Student s=n.value;
                if (s.roll()==roll) { n.value=new Student(roll,s.name(),s.age(),grade); return; }
            }
            throw new NoSuchElementException();
        }
    }
    record Movie(String title,String director,int year,double rating) {}
    static class Movies extends Chain<Movie> {
        Movies() { super(false,true); }
        boolean delete(String title) { return remove(m->m.title().equals(title)); }
        List<Movie> byDirector(String director) { return find(m->m.director().equals(director)); }
        List<Movie> byRating(double rating) { return find(m->m.rating()==rating); }
        void rate(String title,double rating) {
            for (Node<Movie> n=head;n!=null;n=n.next) {
                Movie m=n.value;
                if (m.title().equals(title)) { n.value=new Movie(title,m.director(),m.year(),rating); return; }
            }
            throw new NoSuchElementException();
        }
    }
    record Task(int id,String name,int priority,LocalDate due) {}
    static class Tasks extends Chain<Task> {
        Node<Task> current;
        Tasks() { super(true,false); }
        Task current() {
            if (head==null) throw new NoSuchElementException();
            if (current==null) current=head;
            return current.value;
        }
        Task advance() { current(); current=current.next; return current.value; }
        boolean delete(int id) {
            if (current!=null && current.value.id()==id) current=size==1 ? null : current.next;
            return remove(t->t.id()==id);
        }
        List<Task> byPriority(int priority) { return find(t->t.priority()==priority); }
    }
    record Item(int id,String name,int quantity,double price) {}
    static class Inventory extends Chain<Item> {
        Inventory() { super(false,false); }
        Item byId(int id) { return first(i->i.id()==id); }
        List<Item> byName(String name) { return find(i->i.name().equals(name)); }
        boolean delete(int id) { return remove(i->i.id()==id); }
        void quantity(int id,int count) {
            if (count<0) throw new IllegalArgumentException("Negative quantity");
            for (Node<Item> n=head;n!=null;n=n.next) {
                Item item=n.value;
                if (item.id()==id) { n.value=new Item(id,item.name(),count,item.price()); return; }
            }
            throw new NoSuchElementException();
        }
        double total() {
            double value=0;
            for (Item i:this) value+=i.quantity()*i.price();
            return value;
        }
        void sort(boolean byPrice, boolean descending) {
            Comparator<Item> order=byPrice ? Comparator.comparingDouble(Item::price) : Comparator.comparing(Item::name);
            if (descending) order=order.reversed();
            // Stable insertion sort directly on list nodes.
            Node<Item> sorted=null;
            while (head!=null) {
                Node<Item> item=head; head=head.next;
                if (sorted==null || order.compare(item.value,sorted.value)<0) {
                    item.next=sorted; sorted=item;
                } else {
                    Node<Item> prior=sorted;
                    while(prior.next!=null && order.compare(prior.next.value,item.value)<=0) prior=prior.next;
                    item.next=prior.next; prior.next=item;
                }
            }
            head=tail=sorted;
            if (tail!=null) while(tail.next!=null) tail=tail.next;
        }
    }
    record Book(int id,String title,String author,String genre,boolean available) {}
    static class Library extends Chain<Book> {
        Library() { super(false,true); }
        boolean delete(int id) { return remove(b->b.id()==id); }
        List<Book> byTitle(String title) { return find(b->b.title().equals(title)); }
        List<Book> byAuthor(String author) { return find(b->b.author().equals(author)); }
        void availability(int id, boolean available) {
            for (Node<Book> n=head;n!=null;n=n.next) {
                Book b=n.value;
                if (b.id()==id) { n.value=new Book(id,b.title(),b.author(),b.genre(),available); return; }
            }
            throw new NoSuchElementException();
        }
    }
    record Job(int id,int burst,int priority) {}
    static class RoundRobin extends Chain<Job> {
        RoundRobin() { super(true,false); }
        void simulate(int quantum) {
            if(quantum<=0) throw new IllegalArgumentException("Positive quantum required");
            int count=size;
            Map<Integer,Integer> remaining=new HashMap<>();
            for(Job job:this) {
                if(job.burst()<0 || remaining.put(job.id(),job.burst())!=null)
                    throw new IllegalArgumentException("Expected unique IDs and nonnegative bursts");
            }
            long clock=0, waiting=0, turnaround=0;
            while(size>0) {
                int round=size;
                for(int i=0;i<round;i++) {
                    Job j=head.value;
                    int left=remaining.get(j.id()), slice=Math.min(quantum,left);
                    clock+=slice;
                    remaining.put(j.id(),left-slice);
                    if(left==slice) {
                        turnaround+=clock; waiting+=clock-j.burst();
                        remove(process->process.id()==j.id());
                    } else { head=head.next; tail=tail.next; }
                }
                System.out.println("Time "+clock+" pending "+this);
            }
            System.out.printf("Average wait %.2f, turnaround %.2f%n",count==0?0:waiting/(double)count,count==0?0:turnaround/(double)count);
        }
    }
    record User(int id,String name,int age,Set<Integer> friends) {
        User(int id,String name,int age) { this(id,name,age,new LinkedHashSet<>()); }
    }
    static class Network extends Chain<User> {
        Network() { super(false,false); }
        User byId(int id) { return first(u->u.id()==id); }
        List<User> byName(String name) { return find(u->u.name().equals(name)); }
        void connect(int a,int b) {
            if(a==b) throw new IllegalArgumentException("Two different users required");
            User x=byId(a), y=byId(b); x.friends().add(b); y.friends().add(a);
        }
        void disconnect(int a,int b) {
            User x=byId(a), y=byId(b); x.friends().remove(b); y.friends().remove(a);
        }
        Set<Integer> mutual(int a,int b) {
            Set<Integer> ids=new LinkedHashSet<>(byId(a).friends()); ids.retainAll(byId(b).friends()); return ids;
        }
        List<User> friendsOf(int id) { return byId(id).friends().stream().map(this::byId).toList(); }
        Map<Integer,Integer> counts() {
            Map<Integer,Integer> result=new LinkedHashMap<>();
            for(User u:this) result.put(u.id(),u.friends().size());
            return result;
        }
    }
    static class Editor {
        private final Chain<String> history=new Chain<>(false,true);
        private Chain.Node<String> current;
        private int position;
        private final int capacity;
        Editor(int capacity) {
            if(capacity<1) throw new IllegalArgumentException("Positive history size required");
            this.capacity=capacity;
            edit("");
        }
        void edit(String text) {
            if(current!=null) {
                current.next=null; history.tail=current; history.size=position+1;
            }
            history.add(text);
            if(history.size>capacity) history.remove(x->true);
            current=history.tail; position=history.size-1;
        }
        String text() { return current.value; }
        String undo() { if(current.prev!=null) { current=current.prev; position--; } return text(); }
        String redo() { if(current.next!=null) { current=current.next; position++; } return text(); }
    }
    record Ticket(int id,String customer,String movie,String seat,LocalDateTime booked) {}
    static class Reservations extends Chain<Ticket> {
        Reservations() { super(true,false); }
        boolean cancel(int id) { return remove(t->t.id()==id); }
        List<Ticket> byCustomer(String name) { return find(t->t.customer().equals(name)); }
        List<Ticket> byMovie(String title) { return find(t->t.movie().equals(title)); }
    }
    public static void main(String[] args) {
        Students students=new Students();
        students.add(new Student(2,"Riya",19,"B")); students.insert(0,new Student(1,"Aman",19,"A"));
        students.grade(2,"A"); System.out.println(students); students.delete(1);
        Movies movies=new Movies(); movies.add(new Movie("Arrival","Villeneuve",2016,8));
        movies.rate("Arrival",9); System.out.println(movies.reverse());
        Tasks tasks=new Tasks(); LocalDate due=LocalDate.of(2026,12,10);
        tasks.add(new Task(1,"Read",1,due)); tasks.add(new Task(2,"Review",2,due));
        System.out.println(tasks.current()); System.out.println(tasks.advance()); tasks.delete(2);
        Inventory stock=new Inventory(); stock.add(new Item(1,"Pen",3,5)); stock.add(new Item(2,"Book",1,50));
        stock.quantity(1,4); stock.sort(false,false); System.out.println(stock+" total "+stock.total());
        Library library=new Library(); library.add(new Book(1,"Dune","Herbert","SF",true));
        library.availability(1,false); System.out.println(library.reverse()+" count "+library.size);
        RoundRobin cpu=new RoundRobin(); cpu.add(new Job(1,5,1)); cpu.add(new Job(2,3,2)); cpu.simulate(2);
        Network net=new Network(); net.add(new User(1,"Ana",20)); net.add(new User(2,"Dev",21)); net.add(new User(3,"Sam",19));
        net.connect(1,3); net.connect(2,3); System.out.println(net.mutual(1,2)+" counts "+net.counts());
        Editor editor=new Editor(10); editor.edit("A"); editor.edit("AB"); System.out.println(editor.undo()+" -> "+editor.redo());
        Reservations tickets=new Reservations(); tickets.add(new Ticket(1,"Ana","Arrival","A3",due.atTime(18,0)));
        System.out.println(tickets+" count "+tickets.size); tickets.cancel(1);
    }
}
