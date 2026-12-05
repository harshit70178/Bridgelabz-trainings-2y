# Prime number
```mermaid
flowchart TD
    A([Start]) --> B[/Read integer N greater than 1/]
    B --> C[d = 2] --> D{"d <= floor(N / d)?"}
    D -- No --> E[/Output Prime/] --> F([End])
    D -- Yes --> G{"N mod d = 0?"}
    G -- Yes --> H[/Output Not Prime/] --> F
    G -- No --> I[d = d + 1] --> D
```

# Digit reversal
```mermaid
flowchart TD
    A([Start]) --> B[/Read N/]
    B --> C["Set sign from N, remaining = abs(N), result = 0"]
    C --> D{"remaining > 0?"}
    D -- Yes --> E[digit = remaining mod 10]
    E --> F[result = 10 * result + digit] --> G["remaining = floor(remaining / 10)"] --> D
    D -- No --> H[/Output sign * result/] --> I([End])
```
