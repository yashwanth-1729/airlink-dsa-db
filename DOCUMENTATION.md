# AirLink — Complete Project Documentation

> A Java console application that demonstrates core **Data Structures & Algorithms (DSA)**
> through an **airline / airport routing** theme. Built as a Semester‑3 DSA project.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Theme & Concept](#2-theme--concept)
3. [Technology Stack](#3-technology-stack)
4. [Project Structure](#4-project-structure)
5. [How It All Fits Together](#5-how-it-all-fits-together)
6. [The Entry Point — `main.java`](#6-the-entry-point--mainjava)
7. [Module 1 — Trees](#7-module-1--trees-airlinktress)
8. [Module 2 — Graphs](#8-module-2--graphs-airlinkgraph)
9. [Module 3 — Sorting](#9-module-3--sorting-airlinksorting)
10. [Module 4 — Models](#10-module-4--models-airlinkmodel)
11. [Complexity Cheat Sheet](#11-complexity-cheat-sheet)
12. [Build & Run Guide](#12-build--run-guide)
13. [Expected Output](#13-expected-output)
14. [Known Issues & Notes](#14-known-issues--notes)
15. [Possible Extensions](#15-possible-extensions)
16. [Glossary](#16-glossary)

---

## 1. Overview

**AirLink** is a single‑run console program. When executed it prints a guided demo
of several classic data structures and algorithms, each framed around an airline
scenario (airports, routes, passengers, flights).

The goal of the project is **educational**: to implement and showcase the
fundamental DSA topics from the syllabus in one coherent codebase rather than as
disconnected snippets.

**What runs when you start it** (entry point `airlink.main`):

| Step | Topic | What it shows |
|------|-------|---------------|
| 1 | AVL Tree | Self‑balancing insert + in‑order traversal |
| 2 | Segment Tree | Range‑sum query over passenger counts |
| 3 | Fenwick Tree | Prefix/range sum using a Binary Indexed Tree |
| 4 | Graph (BFS/DFS) | Traversing airport routes |
| 5 | Merge Sort | Sorting an integer array |
| 6 | Quick Sort | Sorting an integer array |
| 7 | Heap Sort | Sorting an integer array |
| 8 | Data Models | Creating & printing `Airport`, `flight`, `Passenger` objects |
| 9 | Dijkstra | Cheapest routes from a source airport (non‑negative weights) |
| 10 | Bellman‑Ford | Shortest routes from a source (handles negative weights) |
| 11 | Floyd‑Warshall | All‑pairs shortest routes (distance matrix) |
| 12 | MST (Kruskal) | Minimum‑cost network connecting all airports |

Every implemented class is now exercised by `main`. The **only** piece not invoked
is `SegmentTree.update()` (the segment tree is built and queried, but its values
are never updated in the demo).

---

## 2. Theme & Concept

The "AirLink" theme maps real airline concepts onto data structures:

- **Airports & routes** → a **graph** (nodes = airports, edges = direct flights).
  Traversals (BFS/DFS) answer "which airports are reachable from here?", and the
  weighted shortest‑path algorithms answer "what is the cheapest/shortest route?".
- **Passenger counts per flight** → arrays indexed by flight, queried with a
  **Segment Tree** / **Fenwick Tree** to get fast range totals (e.g. "total
  passengers across flights 1–3").
- **Flight IDs / keys** → a **balanced BST (AVL Tree)** for ordered storage and
  fast lookup.
- **Lists of numbers** (fares, IDs, loads) → **sorting algorithms** to order them.

The theme is a narrative wrapper; the underlying code is generic, reusable DSA.

---

## 3. Technology Stack

| Item | Detail |
|------|--------|
| Language | **Java** |
| JDK used | **JDK 25** (Temurin) — verified compiling & running |
| Eclipse target | `JavaSE-24` (declared in `.classpath`) |
| Minimum JDK | 17+ (uses only `java.base` / `java.util`) |
| Build system | Plain `javac` (no Maven/Gradle) |
| Modules | Yes — has a `module-info.java` (module name `AirLink`) |
| External libraries | **None** — standard library only |
| IDE metadata | Eclipse (`.project`, `.classpath`, `.settings/`) |

---

## 4. Project Structure

```
AirLink/
├── src/                          Java source root (package: airlink.*)
│   ├── module-info.java          Java Platform Module System descriptor
│   └── airlink/
│       ├── main.java             ★ Program entry point (public static void main)
│       │
│       ├── tress/                Trees  (note: folder is spelled "tress")
│       │   ├── AVLTree.java          Self-balancing binary search tree
│       │   ├── SegmentTree.java      Range-sum segment tree
│       │   └── FenwickTree.java      Binary Indexed Tree (BIT)
│       │
│       ├── graph/                Graph algorithms
│       │   ├── AirportGraph.java     Adjacency-list graph + BFS + DFS
│       │   ├── Dijkstra.java         Single-source shortest path (non-negative)
│       │   ├── BellmanFord.java      Single-source shortest path (handles negatives)
│       │   ├── FloydWarshall.java    All-pairs shortest path
│       │   └── mst.java              Minimum Spanning Tree (Kruskal + Union-Find)
│       │
│       ├── sorting/              Sorting algorithms
│       │   ├── MergeSort.java
│       │   ├── QuickSort.java
│       │   └── HeapSort.java
│       │
│       └── model/               Plain data classes (POJOs)
│           ├── Airport.java
│           ├── Passenger.java
│           └── flight.java
│
├── bin/                          Compiled .class output (mirrors src/ packages)
├── README.md                     Quick-start guide
├── DOCUMENTATION.md              This file
├── run.ps1                       Windows build+run helper script
├── .classpath / .project         Eclipse project metadata
└── .settings/                    Eclipse compiler settings
```

> **Naming note:** the trees package is literally named **`tress`** (a typo for
> "trees") in the source. It works fine, but be aware of the spelling when you
> `import airlink.tress.*`. Similarly, classes `mst` and `flight` use lowercase
> names, which is unconventional in Java (class names normally start uppercase).

---

## 5. How It All Fits Together

```
                         ┌──────────────────────┐
                         │     airlink.main      │   ← entry point
                         │  (runs every demo)    │
                         └──────────┬───────────┘
                                    │ calls
        ┌───────────────┬───────────┼───────────────┬────────────────┐
        ▼               ▼           ▼               ▼                ▼
   ┌─────────┐   ┌─────────────┐ ┌──────────┐  ┌──────────┐   ┌──────────────┐
   │  tress  │   │    graph    │ │ sorting  │  │  model   │   │   graph      │
   │ AVL/Seg/│   │ AirportGr.  │ │ Merge/   │  │ Airport/ │   │ (weighted):  │
   │ Fenwick │   │ BFS / DFS   │ │ Quick/   │  │ Passenger│   │ Dijkstra,    │
   └─────────┘   └─────────────┘ │ Heap     │  │ flight   │   │ BellmanFord, │
                                 └──────────┘  └──────────┘   │ FloydWarshall│
                                                              │ mst (Kruskal)│
                                                              └──────────────┘
```

`main` is the **orchestrator** and now calls **every** class above. Each topic is
self‑contained in its own class with static or instance methods, so any piece can
be reused independently.

---

## 6. The Entry Point — `main.java`

`src/airlink/main.java` is where execution begins. It is a linear script that:

1. Prints a banner.
2. **AVL Tree** — inserts `103, 101, 105, 102`, then prints them in‑order
   (sorted): `101 102 103 105`.
3. **Segment Tree** — builds from `{100,150,200,250,300}` and queries the sum of
   indices `1..3` → `150+200+250 = 600`.
4. **Fenwick Tree** — updates 5 positions, then asks for the total of `0..4` → `1000`.
5. **Airport Graph** — adds routes `HYD→DEL→MUM→BLR`, then runs BFS and DFS from `HYD`.
6. **Merge Sort** — sorts `{45,12,78,23,9}`.
7. **Quick Sort** — sorts `{55,11,99,22,44}`.
8. **Heap Sort** — sorts `{70,20,90,10,50}`.
9. **Data Models** — builds an `Airport`, a `flight`, and a `Passenger` and prints them.
10. **Dijkstra** — cheapest routes from airport `0` on a weighted 4‑airport graph.
11. **Bellman‑Ford** — shortest routes from airport `0` (same graph, edge list).
12. **Floyd‑Warshall** — all‑pairs shortest‑route matrix.
13. **MST (Kruskal)** — minimum‑cost set of routes connecting all airports.
14. Prints a success banner.

Because everything is hard‑coded, the program needs **no user input** — it just
runs top to bottom and exits. The weighted graph used in steps 10–13 has nodes
`0=HYD, 1=DEL, 2=MUM, 3=BLR` with edges HYD→DEL(10), HYD→MUM(30), DEL→MUM(10),
MUM→BLR(20).

---

## 7. Module 1 — Trees (`airlink.tress`)

### 7.1 AVLTree.java — Self‑Balancing Binary Search Tree

An **AVL tree** is a binary search tree (BST) that keeps itself balanced: for
every node, the heights of the left and right subtrees differ by at most 1. This
guarantees **O(log n)** operations even in the worst case (a plain BST can
degrade to O(n) if values are inserted in sorted order).

**Key concepts implemented:**
- `height(node)` — stored height per node.
- `getBalance(node)` — `height(left) − height(right)`; tells which side is heavier.
- **Rotations** to restore balance:
  - `rightRotate` (fixes Left‑Left case)
  - `leftRotate` (fixes Right‑Right case)
  - Left‑Right and Right‑Left cases use a combination of both.
- `insert(key)` — public; recursively inserts then re‑balances on the way back up.
- `inorder()` — prints keys in sorted ascending order.

**The four rebalancing cases:**

| Imbalance | Condition | Fix |
|-----------|-----------|-----|
| Left‑Left   | `balance > 1 && key < node.left.key`  | `rightRotate` |
| Right‑Right | `balance < -1 && key > node.right.key` | `leftRotate` |
| Left‑Right  | `balance > 1 && key > node.left.key`  | `leftRotate(left)` then `rightRotate` |
| Right‑Left  | `balance < -1 && key < node.right.key` | `rightRotate(right)` then `leftRotate` |

**Complexity:** insert / search / delete = **O(log n)** time, **O(n)** space.

**In the demo:** inserting `103,101,105,102` and printing in‑order yields the
sorted sequence `101 102 103 105`, proving the BST ordering property holds.

---

### 7.2 SegmentTree.java — Range Sum Query Tree

A **Segment Tree** stores aggregate information (here, **sums**) over ranges of an
array so that range queries and point updates both run in **O(log n)**.

**Structure:** uses an array `tree[]` of size `4·n` to represent the tree.
- `build(arr, node, start, end)` — recursively builds; a leaf holds one element,
  an internal node holds the sum of its two children.
- `query(left, right)` — returns the sum of `arr[left..right]`. It handles three
  cases per node: no overlap (return 0), total overlap (return the stored sum),
  partial overlap (recurse into both children).
- `update(index, value)` — sets one element and propagates the new sum upward.

**Complexity:** build = **O(n)**, query = **O(log n)**, update = **O(log n)**,
space = **O(n)**.

**In the demo:** array `{100,150,200,250,300}`, `query(1,3)` returns
`150 + 200 + 250 = 600`.

---

### 7.3 FenwickTree.java — Binary Indexed Tree (BIT)

A **Fenwick Tree** is a compact structure for prefix sums and point updates in
**O(log n)**, using a single array and clever bit manipulation
(`index & (-index)` isolates the lowest set bit to jump between responsibility
ranges).

**Methods:**
- `update(index, value)` — adds `value` at a position (0‑based externally,
  converted to 1‑based internally).
- `prefixSum(index)` — sum of elements `0..index`.
- `rangeSum(left, right)` — `prefixSum(right) − prefixSum(left−1)`.

**Fenwick vs. Segment Tree:** a Fenwick Tree uses less memory and simpler code,
but a Segment Tree is more flexible (min/max/gcd/range‑update, etc.). Both give
O(log n) sums.

**Complexity:** update = **O(log n)**, query = **O(log n)**, space = **O(n)**.

**In the demo:** after updating positions `0..4` with `100,150,200,250,300`,
`rangeSum(0,4) = 1000`.

---

## 8. Module 2 — Graphs (`airlink.graph`)

### 8.1 AirportGraph.java — Adjacency List + BFS + DFS

Represents airports and **directed** routes using a
`Map<String, List<String>>` adjacency list.

**Methods:**
- `addRoute(source, destination)` — ensures both airports exist as keys and adds
  a directed edge `source → destination`.
- `bfs(start)` — **Breadth‑First Search**: explores level by level using a
  `Queue`. Visits nearest neighbours first.
- `dfs(start)` — **Depth‑First Search**: explores as deep as possible first,
  implemented recursively via `dfsUtil` with a `visited` set.

**Complexity:** both BFS and DFS = **O(V + E)** time, **O(V)** space (V = vertices,
E = edges).

**In the demo:** routes `HYD→DEL`, `DEL→MUM`, `MUM→BLR` form a chain, so BFS and
DFS from `HYD` both print `HYD DEL MUM BLR`.

---

### 8.2 Dijkstra.java — Single‑Source Shortest Path (non‑negative weights)

Finds the shortest distance from one source node to all others, **assuming no
negative edge weights**. Uses a **priority queue (min‑heap)** to always expand
the closest unsettled node.

- Public static nested `Edge` class: `destination`, `weight`.
- `shortestPath(graph, source)` — `graph` is an adjacency list
  `List<List<Edge>>`; prints `Node i -> distance`.
- Uses `Integer.MAX_VALUE` as "infinity" (unreached).

**Complexity:** **O((V + E) · log V)** with a binary‑heap priority queue.

> **Used by `main`** on the weighted graph above → prints `0, 10, 20, 40`
> (HYD→MUM is cheaper via DEL: 10+10=20).

---

### 8.3 BellmanFord.java — Single‑Source Shortest Path (handles negatives)

Like Dijkstra but works with **negative edge weights** and can **detect negative
cycles**. Relaxes all edges `V−1` times, then does one more pass to check for a
negative cycle.

- Public static nested `Edge` class: `source`, `destination`, `weight`.
- `shortestPath(edges, vertices, source)` — takes an **edge list**.
- Prints distances, or `"Negative weight cycle detected!"` if one exists.

**Complexity:** **O(V · E)** time.

> **Used by `main`** on the same graph as Dijkstra → prints `0, 10, 20, 40`.

---

### 8.4 FloydWarshall.java — All‑Pairs Shortest Path

Computes the shortest distance between **every pair** of vertices using dynamic
programming over an adjacency **matrix**. For each intermediate vertex `k`, it
checks whether going `i → k → j` is shorter than the current `i → j`.

- Uses `INF = 99999` as the "no path" sentinel.
- `shortestPaths(int[][] graph)` — prints the full distance matrix (`INF` where
  unreachable).

**Complexity:** **O(V³)** time, **O(V²)** space.

> **Used by `main`** on a 4×4 route matrix → prints the all‑pairs distance matrix
> (e.g. row 0 = `0 10 20 40`).

---

### 8.5 mst.java — Minimum Spanning Tree (Kruskal + Union‑Find)

Implements a **real Minimum Spanning Tree** using **Kruskal's algorithm**: pick the
cheapest edges that don't form a cycle until all airports are connected with
`V−1` edges. Cycle detection uses a **Union‑Find (Disjoint Set)** structure with
path compression.

- Public static nested `Edge` class: `source`, `destination`, `weight`.
- `find(parent, node)` — returns the set leader, compressing the path.
- `union(parent, a, b)` — merges two sets.
- `minimumSpanningTree(int vertices, List<Edge> edges)` — sorts edges by weight,
  greedily adds non‑cycle edges, prints each chosen edge and the **total MST cost**.

**Algorithm steps:**
1. Sort all edges by ascending weight.
2. Put every vertex in its own set.
3. Walk the sorted edges; add an edge only if its endpoints are in **different**
   sets (otherwise it would create a cycle), then `union` them.
4. Stop after `V−1` edges.

**Complexity:** **O(E log E)** time (dominated by the edge sort), near‑**O(E·α(V))**
for the Union‑Find operations.

> **Used by `main`** → chooses edges `0‑1 (10)`, `1‑2 (10)`, `2‑3 (20)` and prints
> `Total MST cost: 40` (the weight‑30 edge `0‑2` is skipped as a cycle).

---

## 9. Module 3 — Sorting (`airlink.sorting`)

All three classes expose two static methods: `sort(int[] arr)` (in‑place) and
`printArray(int[] arr)`.

### 9.1 MergeSort.java — Divide & Conquer (stable)
Recursively splits the array in half, sorts each half, then **merges** the two
sorted halves. Uses temporary arrays during the merge step.
- **Time:** O(n log n) best/avg/worst. **Space:** O(n). **Stable:** yes.
- Demo: `{45,12,78,23,9}` → `9 12 23 45 78`.

### 9.2 QuickSort.java — Divide & Conquer (in‑place)
Picks a **pivot** (last element here), **partitions** so smaller elements go left
and larger go right, then recurses on each side.
- **Time:** O(n log n) average, O(n²) worst (already‑sorted input with this pivot
  choice). **Space:** O(log n) recursion. **Stable:** no.
- Demo: `{55,11,99,22,44}` → `11 22 44 55 99`.

### 9.3 HeapSort.java — Comparison sort using a binary heap
Builds a **max‑heap**, then repeatedly swaps the root (largest) to the end and
re‑heapifies the shrinking heap.
- **Time:** O(n log n) all cases. **Space:** O(1) in‑place. **Stable:** no.
- Demo: `{70,20,90,10,50}` → `10 20 50 70 90`.

| Algorithm | Best | Average | Worst | Space | Stable |
|-----------|------|---------|-------|-------|--------|
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) | ✅ |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) | ❌ |
| Heap Sort  | O(n log n) | O(n log n) | O(n log n) | O(1) | ❌ |

---

## 10. Module 4 — Models (`airlink.model`)

Plain data classes (POJOs) representing domain entities. They have private
fields, a constructor, getters, and a `toString()`. `main` now **creates one of
each and prints it** (via the overridden `toString()`), demonstrating
encapsulation. They can be extended further to store real `Airport`/`flight`
objects inside the graph instead of `String` codes.

| Class | Fields | Purpose |
|-------|--------|---------|
| `Airport`  | `airportCode`, `airportName`, `city` | Represents an airport |
| `Passenger` | `passengerId`, `name`, `flightNumber` | Represents a passenger |
| `flight`   | `flightId`, `source`, `destination`, `departureTime` | Represents a flight |

---

## 11. Complexity Cheat Sheet

| Structure / Algorithm | Operation | Time | Space |
|-----------------------|-----------|------|-------|
| AVL Tree | insert / search | O(log n) | O(n) |
| Segment Tree | build / query / update | O(n) / O(log n) / O(log n) | O(n) |
| Fenwick Tree | update / query | O(log n) | O(n) |
| Graph BFS / DFS | traversal | O(V + E) | O(V) |
| Dijkstra | shortest path | O((V+E) log V) | O(V) |
| Bellman‑Ford | shortest path | O(V·E) | O(V) |
| Floyd‑Warshall | all‑pairs | O(V³) | O(V²) |
| MST (Kruskal) | min spanning tree | O(E log E) | O(V) |
| Merge Sort | sort | O(n log n) | O(n) |
| Quick Sort | sort | O(n log n) avg | O(log n) |
| Heap Sort | sort | O(n log n) | O(1) |

---

## 12. Build & Run Guide

### Requirements
- **JDK 17 or newer** (tested on JDK 25). Check with `java -version`.

### Option A — Helper script (Windows PowerShell)
From the `AirLink` folder:
```powershell
.\run.ps1
```
This cleans `bin/`, recompiles all sources, and runs `airlink.main`.

### Option B — Command line (any OS)
```powershell
# Windows PowerShell, from the AirLink folder
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin airlink.main
```
```bash
# macOS / Linux, from the AirLink folder
javac -d bin $(find src -name "*.java")
java -cp bin airlink.main
```

### Option C — Eclipse
1. **File → Open Projects from File System...**
2. **Directory...** → select the `AirLink` folder → **Finish**.
3. Expand `src → airlink`, right‑click **`main.java`** → **Run As → Java
   Application** (or press **Ctrl+F11**).
4. *If you see a JRE error* (project targets JavaSE‑24 but you have JDK 25):
   Project **Properties → Java Build Path → Libraries** → edit the **JRE System
   Library** → choose your installed JDK → **Apply and Close**.

### Option D — VS Code
Install the *Extension Pack for Java*, open the `AirLink` folder, open
`main.java`, and click **Run** above the `main` method.

---

## 13. Expected Output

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

---

## 14. Known Issues & Notes

1. **`tress` package name** — spelled "tress" instead of "trees". Cosmetic; rename
   the folder and update the `package`/`import` lines if you want it corrected.
2. **Lowercase class names** — `main`, `mst`, and `flight` start lowercase, which
   violates Java naming conventions (should be `Main`, `Mst`/`MinimumSpanningTree`,
   `Flight`). Functional, but worth fixing for marks/readability.
3. **One uncalled method** — `SegmentTree.update()` is implemented and public but
   not invoked by `main` (the tree is only built and queried). Everything else is
   now exercised.
4. **JDK target mismatch** — `.classpath` references `JavaSE-24` while the machine
   has JDK 25; harmless, but Eclipse may need the JRE re‑pointed (see Option C).

---

## 15. Possible Extensions

Ideas to deepen the project (and earn extra credit):

- **Integrate the model classes deeper:** store `Airport`/`flight` objects as graph
  nodes instead of `String` codes, and sort lists of `Passenger`/`flight` objects.
- **Interactive menu:** replace the hard‑coded demo with a `Scanner`‑driven menu
  so the user picks which algorithm to run with their own input.
- **Call `SegmentTree.update()`** in the demo to show a live value change followed
  by a re‑query.
- **Unit tests:** add JUnit tests for each data structure.
- **Search on the AVL tree:** add `search(key)` and `delete(key)` methods.
- **Prim's MST:** add a priority‑queue based Prim's alongside Kruskal's for
  comparison.

---

## 16. Glossary

| Term | Meaning |
|------|---------|
| **BST** | Binary Search Tree — left child < node < right child |
| **AVL Tree** | A height‑balanced BST (balance factor ∈ {−1,0,1}) |
| **Segment Tree** | Tree for range aggregate queries (sum/min/max) |
| **Fenwick Tree / BIT** | Binary Indexed Tree for prefix sums |
| **BFS** | Breadth‑First Search — explores level by level (queue) |
| **DFS** | Depth‑First Search — explores deepest path first (stack/recursion) |
| **Adjacency list** | Graph stored as a map of node → list of neighbours |
| **MST** | Minimum Spanning Tree — lowest‑cost tree connecting all nodes |
| **Pivot** | The partitioning element chosen in Quick Sort |
| **Heapify** | Restoring the heap property after a change |
| **V / E** | Number of vertices / edges in a graph |
| **In‑place** | Sorts using O(1) extra memory (no big temp arrays) |
| **Stable sort** | Keeps equal elements in their original relative order |

---

*Document generated for the AirLink Semester‑3 DSA project. Source verified to
compile and run on JDK 25.*
