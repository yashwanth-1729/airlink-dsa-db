# AirLink — DSA Project

A Java console project demonstrating core Data Structures & Algorithms in an
airline / airport routing theme.

## What it demonstrates

| Category | Implementations |
|----------|-----------------|
| **Trees**   | AVL Tree, Segment Tree, Fenwick (BIT) Tree |
| **Graphs**  | Adjacency-list graph with BFS & DFS, Dijkstra, Bellman-Ford, Floyd-Warshall, Minimum Spanning Tree (Kruskal + Union-Find) |
| **Sorting** | Merge Sort, Quick Sort, Heap Sort |
| **Models**  | `Airport`, `Passenger`, `flight` (plain data classes) |

The entry point is [`src/airlink/main.java`](src/airlink/main.java), which runs a
demo of **all** of the above: the AVL tree, segment tree, Fenwick tree, the airport
graph (BFS/DFS), the three sort algorithms, the airline data models, and the four
weighted-graph algorithms (Dijkstra, Bellman-Ford, Floyd-Warshall, and Kruskal MST)
on a small 4-airport network.

> Note: `mst.java` implements a **real Minimum Spanning Tree** using Kruskal's
> algorithm with Union-Find. The only piece not invoked by `main` is
> `SegmentTree.update()` (the segment tree is built and queried, but never updated).

## Project layout

```
AirLink/
├── src/                 Java source (package: airlink.*)
│   ├── module-info.java
│   └── airlink/
│       ├── main.java    <- entry point
│       ├── graph/
│       ├── sorting/
│       ├── tress/       (trees)
│       └── model/
├── bin/                 Compiled .class files (output)
├── run.ps1              Build + run helper (Windows PowerShell)
├── .classpath/.project  Eclipse project metadata
└── README.md
```

## How to run

### Option 1 — Helper script (Windows)
From this folder:
```powershell
.\run.ps1
```

### Option 2 — Command line (any OS, JDK 17+)
```bash
# from the AirLink folder
javac -d bin $(find src -name "*.java")        # macOS / Linux
java -cp bin airlink.main
```
On Windows PowerShell:
```powershell
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin airlink.main
```

### Option 3 — Eclipse
`File > Open Projects from File System...` → select the `AirLink` folder →
right-click `main.java` → `Run As > Java Application`.

### Option 4 — VS Code
Open the `AirLink` folder with the *Extension Pack for Java*, open
`main.java`, and click **Run**.

## Expected output

```
===== AIRLINK SYSTEM =====

AVL Tree:
101 102 103 105

Segment Tree:
Passenger Sum (1 to 3): 600

Fenwick Tree:
Passenger Total (0 to 4): 1000

Airport Routes:
BFS: HYD DEL MUM BLR
DFS: HYD DEL MUM BLR

Merge Sort:
9 12 23 45 78

Quick Sort:
11 22 44 55 99

Heap Sort:
10 20 50 70 90

Airline Data Models:
Airport Code: HYD, Airport Name: Rajiv Gandhi Intl, City: Hyderabad
Flight ID: 101, Source: HYD, Destination: DEL, Departure: 600
Passenger ID: 1, Name: Yashwanth, Flight: AI101

Dijkstra (cheapest routes from HYD=0):
Shortest distances from source:
Node 0 -> 0
Node 1 -> 10
Node 2 -> 20
Node 3 -> 40

Bellman-Ford (shortest routes from HYD=0):
Bellman-Ford Shortest Distances:
Node 0 -> 0
Node 1 -> 10
Node 2 -> 20
Node 3 -> 40

Floyd-Warshall (all-pairs shortest routes):
All-Pairs Shortest Path Matrix:
0 10 20 40
INF 0 10 30
INF INF 0 20
INF INF INF 0

Minimum Spanning Tree (Kruskal):
Minimum Spanning Tree edges:
0 - 1  (weight 10)
1 - 2  (weight 10)
2 - 3  (weight 20)
Total MST cost: 40

===== PROJECT EXECUTED SUCCESSFULLY =====
```

## Requirements
- JDK 17 or newer (developed/tested with JDK 25; Eclipse project targets JavaSE-24).
