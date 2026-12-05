import java.util.*;

public class Worksheet {
    static class TwoStackQueue<T> {
        private final Deque<T> incoming = new ArrayDeque<>(), outgoing = new ArrayDeque<>();
        void enqueue(T value) { incoming.push(value); }
        T dequeue() {
            if (outgoing.isEmpty()) while (!incoming.isEmpty()) outgoing.push(incoming.pop());
            return outgoing.pop();
        }
    }

    // The smallest element ends up on top.
    static void sortStack(Deque<Integer> stack) {
        if (stack.isEmpty()) return;
        int top = stack.pop();
        sortStack(stack);
        insertSorted(stack, top);
    }
    private static void insertSorted(Deque<Integer> stack, int value) {
        if (stack.isEmpty() || value <= stack.peek()) {
            stack.push(value);
            return;
        }
        int top = stack.pop();
        insertSorted(stack, value);
        stack.push(top);
    }

    static int[] stockSpan(int[] prices) {
        Deque<Integer> higher = new ArrayDeque<>();
        int[] spans = new int[prices.length];
        for (int i = 0; i < prices.length; i++) {
            while (!higher.isEmpty() && prices[higher.peek()] <= prices[i]) higher.pop();
            spans[i] = i - (higher.isEmpty() ? -1 : higher.peek());
            higher.push(i);
        }
        return spans;
    }

    static int[] windowMaximum(int[] values, int k) {
        if (k < 1 || k > values.length) throw new IllegalArgumentException("Invalid window size");
        Deque<Integer> candidates = new ArrayDeque<>();
        int[] maxima = new int[values.length-k+1];
        for (int i = 0; i < values.length; i++) {
            while (!candidates.isEmpty() && candidates.peekFirst() <= i-k) candidates.removeFirst();
            while (!candidates.isEmpty() && values[candidates.peekLast()] <= values[i]) candidates.removeLast();
            candidates.addLast(i);
            if (i >= k-1) maxima[i-k+1] = values[candidates.peekFirst()];
        }
        return maxima;
    }

    static int circularTour(int[] fuel, int[] distance) {
        if (fuel.length != distance.length) throw new IllegalArgumentException("Pump counts differ");
        long total = 0, tank = 0;
        int start = 0;
        for (int i = 0; i < fuel.length; i++) {
            long surplus = (long)fuel[i] - distance[i];
            total += surplus;
            tank += surplus;
            // Every start from the last candidate through i fails by pump i.
            if (tank < 0) { start = i+1; tank = 0; }
        }
        return fuel.length == 0 || total < 0 ? -1 : start;
    }

    record Range(int first, int last) {}
    static List<Range> zeroSumRanges(int[] values) {
        Map<Long,List<Integer>> positions = new HashMap<>();
        positions.computeIfAbsent(0L, x -> new ArrayList<>()).add(-1);
        List<Range> result = new ArrayList<>();
        long sum = 0;
        for (int i = 0; i < values.length; i++) {
            sum += values[i];
            List<Integer> prior = positions.computeIfAbsent(sum, x -> new ArrayList<>());
            for (int index : prior) result.add(new Range(index+1, i));
            prior.add(i);
        }
        return result;
    }

    static int[] twoSum(int[] values, int target) {
        Map<Long,Integer> seen = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            Integer other = seen.get((long)target-values[i]);
            if (other != null) return new int[]{other,i};
            seen.putIfAbsent((long)values[i],i);
        }
        return new int[0];
    }
    static boolean hasPair(int[] values, int target) { return twoSum(values,target).length == 2; }

    static int longestConsecutive(int[] values) {
        Set<Long> numbers = new HashSet<>();
        for (int value : values) numbers.add((long)value);
        int best = 0;
        for (long start : numbers) {
            if (numbers.contains(start-1)) continue;
            long end = start;
            while (numbers.contains(end+1)) end++;
            best = Math.max(best,(int)(end-start+1));
        }
        return best;
    }

    static class ChainMap<K,V> {
        private record Entry<K,V>(K key,V value) {}
        private final List<LinkedList<Entry<K,V>>> buckets = new ArrayList<>();
        ChainMap(int capacity) {
            if (capacity < 1) throw new IllegalArgumentException("Positive capacity required");
            for (int i=0; i<capacity; i++) buckets.add(new LinkedList<>());
        }
        private LinkedList<Entry<K,V>> bucket(K key) {
            return buckets.get(Math.floorMod(Objects.hashCode(key), buckets.size()));
        }
        void put(K key,V value) {
            remove(key);
            bucket(key).addFirst(new Entry<>(key,value));
        }
        V get(K key) {
            for (Entry<K,V> e : bucket(key)) if (Objects.equals(e.key(),key)) return e.value();
            return null;
        }
        boolean remove(K key) { return bucket(key).removeIf(e -> Objects.equals(e.key(),key)); }
    }
    public static void main(String[] args) {
        TwoStackQueue<Integer> q = new TwoStackQueue<>();
        q.enqueue(5); q.enqueue(8);
        System.out.println("Queue front: " + q.dequeue());
        Deque<Integer> stack = new ArrayDeque<>(List.of(3,1,2));
        sortStack(stack);
        System.out.println("Sorted stack: " + stack);
        System.out.println("Spans: " + Arrays.toString(stockSpan(new int[]{100,80,60,70,60,75,85})));
        System.out.println("Window maxima: " + Arrays.toString(windowMaximum(new int[]{1,3,-1,-3,5,3,6,7},3)));
        System.out.println("Tour start: " + circularTour(new int[]{4,6,7,4},new int[]{6,5,3,5}));
        System.out.println("Zero-sum ranges: " + zeroSumRanges(new int[]{1,-1,0}));
        System.out.println("Pair exists: " + hasPair(new int[]{3,3},6));
        System.out.println("Longest run: " + longestConsecutive(new int[]{100,4,200,1,3,2}));
        ChainMap<String,Integer> map = new ChainMap<>(1);
        map.put("a",1); map.put("b",2); map.put("a",3); map.remove("b");
        System.out.println("Map lookup: " + map.get("a"));
        System.out.println("Two-sum indices: " + Arrays.toString(twoSum(new int[]{2,7,11,15},9)));
    }
}
