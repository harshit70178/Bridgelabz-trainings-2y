# Directory size

**Pseudocode.** Resolve the path to its real path. If already visited, return zero. Mark it visited. For a file return its size. For a directory return the sum of recursive calls on its children. An empty directory contributes zero. Without the visited check a symbolic link to an ancestor can cause infinite recursion. This policy counts a symlink target once.

| Active calls, starting at project | Return or running total (KB) |
|---|---:|
| project → src → main.java | 100 |
| project → src → utils.java | 50 |
| project → src | 150 |
| project → docs → readme.txt | 10 |
| project → docs → guides → setup.pdf | 200 |
| project → docs → guides | 200 |
| project → docs | 210 |
| project → config.xml | 20 |
| project | **380** |

For a tree with F files and D directories, the traversal takes O(F+D) time assuming constant-cost metadata operations. Recursion uses O(height) active frames. Cycle detection adds O(F+D) stored paths. An iterative version pushes the root onto a stack, pops one entry at a time, adds file sizes and pushes children of directories. It avoids the language call-stack limit and can hold O(F+D) pending entries.

# Word puzzle

**Pseudocode.** Start a search at each cell. At each call keep the current coordinates, matched prefix, path, and used cells. Reject out-of-bounds, reused, and mismatching cells. Mark and append a matching cell. If the whole word matches, save a copy of the path. Otherwise visit all eight neighboring positions. Pop the last cell and clear its mark before returning. For a yes/no answer stop after the first match. To enumerate all ways, continue and keep a list of path copies.

**Decision tree and trace.** Coordinates below start at 1. Only matching children are shown. From D(3,1) the only R is (2,2). From R there are two matching E choices.

- E(2,3) → A(2,4) → M(3,4), success. Undo M then A. E(2,3) → A(3,3) → M(3,4), success. Undo M, A and E.
- E(3,2) → A(3,3) → M(3,4), success. Undo M, A, E, R, D.

For example, extending E(2,3) toward T(1,3) fails immediately because the next letter must be A. Rejecting this choice leaves the prefix D-R-E intact. The search also tries A(1,2) from E(2,3); it has no adjacent M and is unmarked on return. For a grid of N×M cells and word length L, O(NM × 8^L) bounds search time. After the first move at most seven directions can continue. Working storage is O(NM+L), plus O(L) per saved solution.

# N-Queens

With eight indistinguishable queens on distinct squares, unrestricted placement has C(64,8) = 4,426,165,368 possibilities. One queen per row leaves 8^8 = 16,777,216. Requiring distinct columns reduces complete candidates to 8! = 40,320. Row-by-row backtracking rejects attacked columns and diagonals immediately. Counting the empty board and every legal prefix, the program visits 2,057 states, including 92 solutions.

**Pseudocode.** For the current row try each column. Skip forbidden cells and occupied columns or diagonals. Record the column in the placement array and mark column c and diagonals d = row − c + n − 1 and u = row + c. Recurse on the next row, then clear all three marks. Reaching row n records a solution. The arrays replace a scan of previously placed queens with constant-time safety checks.

**First solution for n = 4.** Each prefix contains one column per row, starting at zero. The occupied columns are exactly the prefix values. The table shows the occupied diagonal indices after each successful placement.

| Prefix | d | u | Next action |
|---|---|---|---|
| [] | ∅ | ∅ | try 0 |
| [0] | 3 | 0 | try 2 |
| [0,2] | 3,2 | 0,3 | dead end, remove 2 |
| [0,3] | 3,1 | 0,4 | try 1 |
| [0,3,1] | 3,1,4 | 0,4,3 | dead end, undo 1, 3 and 0 |
| [1] | 2 | 1 | try 3 |
| [1,3] | 2,1 | 1,4 | try 0 |
| [1,3,0] | 2,1,5 | 1,4,2 | try 2 |
| [1,3,0,2] | 2,1,5,4 | 1,4,2,5 | first solution |

For one solution, propagate success through every recursive call immediately. For forbidden squares, add a boolean board lookup before placing a queen. It can prune additional branches with O(1) cost per candidate. The unrestricted worst-case upper bound remains O(n × n!) for scanning n columns per legal prefix. The search uses O(n) working memory beyond the forbidden grid.
