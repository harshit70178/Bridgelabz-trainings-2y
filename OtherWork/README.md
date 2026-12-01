# Smart Library Management System - DSA Practical

Java console project implementing all 5 tasks from the provided DSA assignment.

## Project structure
- `src/Book.java` - Book data model.
- `src/LibraryManagementSystem.java` - five required DSA methods and the demo `main()`.

## DSA methods
1. `removeDuplicates` - two-pointer/in-place duplicate removal, O(N) time, O(1) extra space.
2. `searchByTitle` - linear search with case-insensitive partial matching, O(N).
3. `sortByPrice` - selection sort, O(N^2), counts swaps.
4. `searchByPrice` - binary search on the price-sorted array, O(log N).
5. `minBooksForTargetCost` - sliding window, O(N) time, O(1) extra space.

## Run
From the project root:

```bash
javac -d out src/Book.java src/LibraryManagementSystem.java
java -cp out LibraryManagementSystem
```

## Important assumption
The sliding-window solution assumes book prices are positive, matching the assignment's price scenario. The duplicate-removal method assumes the input array is sorted by `bookId`, as required by the assignment.
