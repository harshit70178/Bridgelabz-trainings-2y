import java.util.Arrays;

public class Complexity {
    // TC-1: 8 takes one comparison, O(1). Both 0 and missing 5 take six, O(n).
    // A uniformly random successful position needs (n+1)/2 comparisons on average, O(n).
    // SC-1: The index is the only working storage, O(1).
    static int linearSearch(int[] values, int target) {
        for (int i = 0; i < values.length; i++) {
            if (values[i] == target) return i;
        }
        return -1;
    }

    // TC-2: For target 4, inclusive bounds [0,5] test index 2 (3),
    // [3,5] test index 4 (8), and [3,3] test index 3 (4).
    // C(0)=0, C(n)=1+C(floor(n/2)). For n>0 this is floor(log2(n))+1, O(log n).
    // SC-2: Three indices occupy O(1) auxiliary space.
    static int binarySearch(int[] sorted, int target) {
        int low = 0, high = sorted.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            if (sorted[mid] == target) return mid;
            if (sorted[mid] < target) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }

    // TC-3: [8,61,2,3,4,0]
    //       [8,61,2]              [3,4,0]
    //       [8] [61,2]            [3] [4,0]
    //           [61] [2]              [4] [0]
    // T(n)=T(floor(n/2))+T(ceil(n/2))+Theta(n). Each full merge level
    // processes n elements across all subproblems. There are ceil(log2 n)
    // levels and n constant-work leaves, giving Theta(n log n).
    // SC-3: Merging needs unread elements available while writing the output.
    // One shared n-element buffer plus O(log n) call frames gives O(n) extra space.
    // Insertion sort uses O(1). In-place quicksort uses stack space, typically
    // O(log n), up to O(n) for naive recursion and unbalanced partitions.
    static void mergeSort(int[] a, int[] buffer, int start, int end) {
        if (end - start < 2) return;
        int mid = start + (end - start) / 2;
        mergeSort(a, buffer, start, mid);
        mergeSort(a, buffer, mid, end);
        int left = start, right = mid;
        for (int i = start; i < end; i++) {
            if (right == end || (left < mid && a[left] <= a[right])) buffer[i] = a[left++];
            else buffer[i] = a[right++];
        }
        System.arraycopy(buffer, start, a, start, end - start);
    }

    public static void main(String[] args) {
        int[] values = {8, 61, 2, 3, 4, 0};
        for (int target : new int[]{8, 0, 5})
            System.out.println("Linear search for " + target + " -> " + linearSearch(values, target));
        mergeSort(values, new int[values.length], 0, values.length);
        System.out.println(Arrays.toString(values));
        System.out.println("Binary search for 4 -> " + binarySearch(values, 4));
    }
}
