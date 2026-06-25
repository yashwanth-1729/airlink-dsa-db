# AirLink — PROJECT COMPLETE REFERENCE

> **Single source of truth** for the AirLink Semester‑3 DSA project.
> Written by reading **every line of the actual source code** (16 `.java` files),
> not the README. Where the code and the existing docs disagree, **the code wins**
> and the mismatch is called out.
>
> Use this for: project explanation, **viva preparation**, and future maintenance.

**Verification status:** Compiled and executed successfully on **JDK 25 (Temurin)**.
Output captured in [§10 Execution Flow](#10-execution-flow) and [§17](#17-missing-features).

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Folder Structure](#2-folder-structure)
3. [Package Documentation](#3-package-documentation)
4. [Class Documentation](#4-class-documentation)
5. [Variables (Fields)](#5-variables-fields)
6. [Constructors](#6-constructors)
7. [Methods (every method)](#7-methods-every-method)
8. [Algorithms](#8-algorithms)
9. [Data Structures](#9-data-structures)
10. [Execution Flow](#10-execution-flow)
11. [Package Dependencies](#11-package-dependencies)
12. [UML Analysis](#12-uml-analysis)
13. [Object‑Oriented Programming](#13-object-oriented-programming)
14. [Java Concepts Used](#14-java-concepts-used)
15. [Project Architecture](#15-project-architecture)
16. [Viva Preparation](#16-viva-preparation)
17. [Missing Features / Implementation Status](#17-missing-features)
18. [Code Quality Review](#18-code-quality-review)
19. [Summary Table](#19-summary-table)
20. [Final Cheat Sheet](#20-final-cheat-sheet)

---

# 1. Project Overview

### 1.1 Project objective
Build a single Java console application — **AirLink** — that **implements and
demonstrates the core Data Structures & Algorithms** of the Semester‑3 syllabus,
unified under one **airline / airport** theme. Running the program prints a guided
demo of trees, graph traversals, and sorting algorithms.

### 1.2 Problem statement
Airlines must manage **routes between airports**, **passenger/flight loads**, and
**ordered data** (IDs, fares). These map naturally onto DSA topics:
- *"Which airports are reachable / what is the cheapest route?"* → **graphs**.
- *"Total passengers across a range of flights?"* → **segment / Fenwick trees**.
- *"Keep flight keys ordered with fast lookup?"* → **balanced BST (AVL)**.
- *"Order a list of fares/IDs?"* → **sorting**.

AirLink implements these building blocks and runs them on small sample data.

### 1.3 Why this project was chosen
A single themed project lets every required DSA topic (trees, graphs, sorting,
shortest paths) be implemented in **one coherent codebase** instead of disconnected
snippets, which is easier to demo and to defend in a viva.

### 1.4 Real‑world application
Flight route networks (graph + shortest path), airline revenue/seat analytics
(range‑sum trees), indexing of flights/airports (BST), and report ordering
(sorting) are all genuine airline‑IT use cases. AirLink is a **teaching model** of
those ideas, not a production system.

### 1.5 Technologies used
| Item | Value (from the actual project) |
|------|----------------------------------|
| Language | Java |
| JDK verified | **JDK 25** (Temurin 25.0.1) |
| Eclipse target | `JavaSE-24` (declared in `.classpath`) |
| Minimum JDK | 17+ (only `java.base` / `java.util` APIs used) |
| Build system | Plain `javac` — **no Maven/Gradle** |
| Java modules | **Yes** — `module-info.java` declares module `AirLink` (empty body) |
| External libraries | **None** (standard library only) |
| IDE | Eclipse — `.project`, `.classpath`, `.settings/` present |

### 1.6 Overall architecture
A **layered, single‑process console application**:

```
            ┌──────────────────────────────────────────────┐
  Driver →  │             airlink.main (main())            │   orchestrates demo
            └───────────────┬──────────────────────────────┘
                            │ direct method calls (no DI, no interfaces)
   ┌──────────────┬─────────┼───────────────┬───────────────────┐
   ▼              ▼         ▼               ▼                   ▼
 tress          graph    sorting          model            graph (weighted)
 (data          (data     (utility        (POJO/            Dijkstra, BellmanFord,
  structures)    structs)  algorithms)     domain data)      FloydWarshall, mst
                                                             (Kruskal MST)
```
> **All** of the above are now called by `main`. The only implemented method not
> exercised by the demo is `SegmentTree.update()`.

- **No interfaces, no inheritance hierarchy** between the algorithm classes.
- Sorting and the shortest‑path algorithms are **stateless utility classes**
  (static methods). Trees, graph, and models are **instantiable objects**.
- The only "wiring" is `main` calling each class directly.

---

# 2. Folder Structure

```
AirLink/
├── src/                                  ← Java source root
│   ├── module-info.java                  module AirLink {}  (empty)
│   └── airlink/                          root package
│       ├── main.java                     ★ entry point (class: main)
│       │
│       ├── tress/                        TREES package (note: misspelled "tress")
│       │   ├── AVLTree.java              self-balancing BST
│       │   ├── SegmentTree.java          range-sum segment tree
│       │   └── FenwickTree.java          Binary Indexed Tree (BIT)
│       │
│       ├── graph/                        GRAPH package
│       │   ├── AirportGraph.java         adjacency-list graph + BFS + DFS
│       │   ├── Dijkstra.java             single-source shortest path (≥0 weights)
│       │   ├── BellmanFord.java          single-source shortest path (+neg, cycle detect)
│       │   ├── FloydWarshall.java        all-pairs shortest path
│       │   └── mst.java                  Minimum Spanning Tree (Kruskal + Union-Find)
│       │
│       ├── sorting/                      SORTING package (static utilities)
│       │   ├── MergeSort.java
│       │   ├── QuickSort.java
│       │   └── HeapSort.java
│       │
│       └── model/                        DOMAIN MODEL package (POJOs, used by main)
│           ├── Airport.java
│           ├── Passenger.java
│           └── flight.java
│
├── bin/                                  compiled .class output (mirrors src/)
├── README.md                             quick-start
├── DOCUMENTATION.md                      detailed guide (companion doc)
├── PROJECT_COMPLETE_REFERENCE.md         THIS FILE
├── run.ps1                               Windows build+run helper
├── .classpath / .project                 Eclipse metadata
└── .settings/                            Eclipse compiler prefs
```

### Folder purpose / responsibility / interaction

| Folder | Purpose | Responsibility | Interacts with |
|--------|---------|----------------|----------------|
| `src/` | Source root | Holds all `.java` and the module descriptor | Compiled into `bin/` |
| `airlink/` | Root package | Houses `main` + sub‑packages | `main` imports the others |
| `airlink/tress/` | Trees | AVL, Segment, Fenwick implementations | Used by `main` |
| `airlink/graph/` | Graphs | Traversal + shortest‑path + MST algorithms | all used by `main` |
| `airlink/sorting/` | Sorting | Merge/Quick/Heap utilities | Used by `main` |
| `airlink/model/` | Domain data | `Airport`,`Passenger`,`flight` POJOs | instantiated & printed by `main` |
| `bin/` | Build output | Compiled bytecode | Produced by `javac`, run by `java` |

> **Mismatch flag:** the trees package is physically named **`tress`** (typo).
> Every tree import is therefore `import airlink.tress.…`. This is functional but
> non‑standard; renaming requires updating folder + `package` + `import` lines.

---

# 3. Package Documentation

### 3.1 `airlink` (root)
- **Purpose:** application entry; contains the driver `main`.
- **Responsibilities:** create instances/call statics from each sub‑package and
  print results in sequence.
- **Classes inside:** `main`.
- **Relationship:** **depends on** all four sub‑packages — `tress`, `graph`,
  `sorting`, **and** `model` (imports them all).

### 3.2 `airlink.tress` (Trees)
- **Purpose:** tree‑based data structures.
- **Responsibilities:** ordered storage (`AVLTree`) and range‑sum analytics
  (`SegmentTree`, `FenwickTree`).
- **Classes:** `AVLTree` (+ inner `Node`), `SegmentTree`, `FenwickTree`.
- **Relationship:** consumed by `airlink.main`. No dependency on other packages.

### 3.3 `airlink.graph` (Graphs)
- **Purpose:** model airport networks and compute traversals / shortest paths / MST.
- **Responsibilities:** adjacency‑list traversal (`AirportGraph`), the
  shortest‑path family (`Dijkstra`, `BellmanFord`, `FloydWarshall`), and the
  minimum spanning tree (`mst`, Kruskal + Union‑Find).
- **Classes:** `AirportGraph`, `Dijkstra` (+ nested `Edge`), `BellmanFord`
  (+ nested `Edge`), `FloydWarshall`, `mst` (+ nested `Edge`).
- **Relationship:** **all five are now used by `main`** (`AirportGraph` for BFS/DFS;
  the rest on a small weighted graph).

### 3.4 `airlink.sorting` (Sorting)
- **Purpose:** array sorting utilities.
- **Responsibilities:** `sort(int[])` + `printArray(int[])` for three algorithms.
- **Classes:** `MergeSort`, `QuickSort`, `HeapSort`.
- **Relationship:** consumed by `airlink.main`. Pure static utilities, no state.

### 3.5 `airlink.model` (Domain Model)
- **Purpose:** represent airline domain entities as plain objects.
- **Responsibilities:** hold data with getters + `toString()`.
- **Classes:** `Airport`, `Passenger`, `flight`.
- **Relationship:** imported and instantiated by `airlink.main`, which creates one
  of each and prints it via `toString()`.

---

# 4. Class Documentation

> Legend — **Called by** = who invokes it; **Calls** = what it invokes.
> (Every class is now referenced by `main`; the only uncalled method is
> `SegmentTree.update()`.)

### 4.1 `main` — package `airlink`
- **Responsibility:** program entry point and demo orchestrator.
- **Why it exists:** to run and print every implemented structure/algorithm.
- **When used:** at program start (`java airlink.main`).
- **Called by:** the JVM.
- **Calls:** `AVLTree`, `SegmentTree`, `FenwickTree`, `AirportGraph`,
  `MergeSort`, `QuickSort`, `HeapSort`, `Airport`/`Passenger`/`flight`,
  `Dijkstra`, `BellmanFord`, `FloydWarshall`, `mst` — **every class**.
- **Design pattern:** none formal — acts as a *driver / orchestration script*.
- **Complexity:** dominated by the calls it makes (all on tiny inputs → trivial).
- **Contribution:** the single integration point that turns separate algorithms
  into one runnable "airline system" demo.
- **Naming note:** class is lowercase `main` (should be `Main`).

### 4.2 `AVLTree` — package `airlink.tress`
- **Responsibility:** self‑balancing binary search tree of `int` keys.
- **Why it exists:** demonstrate guaranteed **O(log n)** ordered insert + traversal.
- **When used:** `main` inserts 4 keys and prints them in order.
- **Called by:** `main`. **Calls:** only its own private helpers + `Math.max`.
- **Inner class:** `Node` (non‑static).
- **Design pattern:** none; classic recursive BST with rotations.
- **Complexity:** insert **O(log n)**; inorder **O(n)**.
- **Contribution:** ordered index of flight/airport keys with balanced height.

### 4.3 `SegmentTree` — package `airlink.tress`
- **Responsibility:** array‑backed segment tree supporting **range‑sum query** and
  **point update**.
- **Why it exists:** fast range aggregates over passenger counts.
- **When used:** `main` builds from 5 values and queries `query(1,3)`.
- **Called by:** `main` (constructor + `query`). `update` is **public but unused**.
- **Calls:** its own private recursive helpers.
- **Design pattern:** none; recursive divide‑and‑conquer tree.
- **Complexity:** build **O(n)**, query/update **O(log n)**.
- **Contribution:** range analytics, e.g. "passengers across flights 1–3".

### 4.4 `FenwickTree` — package `airlink.tress`
- **Responsibility:** Binary Indexed Tree for **prefix sums** and **point add**.
- **Why it exists:** lighter‑weight alternative to a segment tree for sums.
- **When used:** `main` does 5 updates then `rangeSum(0,4)`.
- **Called by:** `main`. **Calls:** internal bit arithmetic only.
- **Design pattern:** none.
- **Complexity:** update/query **O(log n)**.
- **Contribution:** cumulative passenger totals with minimal memory.
- **Behavioural note:** `update` here **adds** to a position (`bit[index]+=value`),
  in contrast to `SegmentTree.update` which **sets** a position.

### 4.5 `AirportGraph` — package `airlink.graph`
- **Responsibility:** **directed** airport graph (adjacency list) with BFS & DFS.
- **Why it exists:** model routes and demonstrate the two fundamental traversals.
- **When used:** `main` adds 3 routes, runs `bfs("HYD")` and `dfs("HYD")`.
- **Called by:** `main`. **Calls:** `java.util` collections.
- **Design pattern:** none; standard adjacency‑list graph.
- **Complexity:** BFS/DFS **O(V + E)**.
- **Contribution:** the core "route network" of the airline theme.

### 4.6 `Dijkstra` — package `airlink.graph`
- **Responsibility:** single‑source shortest paths, **non‑negative** weights, via
  a min‑heap (`PriorityQueue`).
- **Why it exists:** cheapest‑route computation.
- **When used:** **called by `main`** on a weighted 4‑airport graph.
- **Nested class:** `public static Edge` `{destination, weight}`.
- **Complexity:** **O((V+E) log V)**.

### 4.7 `BellmanFord` — package `airlink.graph`
- **Responsibility:** single‑source shortest paths allowing **negative weights**;
  detects negative cycles.
- **When used:** **called by `main`** (edge‑list form of the same graph).
- **Nested class:** `public static Edge` `{source, destination, weight}`.
- **Complexity:** **O(V·E)**.

### 4.8 `FloydWarshall` — package `airlink.graph`
- **Responsibility:** **all‑pairs** shortest paths via DP over a matrix.
- **When used:** **called by `main`** on a 4×4 route matrix.
- **Field:** `INF = 99999`. **Complexity:** **O(V³)** time, **O(V²)** space.

### 4.9 `mst` — package `airlink.graph` *(lowercase name)*
- **Responsibility:** **Minimum Spanning Tree** via **Kruskal's algorithm** +
  **Union‑Find** (disjoint set with path compression).
- **Implementation:** sorts edges by weight, greedily adds the cheapest non‑cycle
  edge until `V−1` edges are chosen; prints each chosen edge and the total cost.
- **When used:** **called by `main`** → MST cost `40` on the demo graph.
- **Nested class:** `public static Edge` `{source, destination, weight}`.
- **Complexity:** **O(E log E)** (sort‑dominated).
- **Flag:** lowercase class name (`mst` → ideally `Mst`/`MinimumSpanningTree`).

### 4.10 `MergeSort` — package `airlink.sorting`
- **Responsibility:** stable divide‑and‑conquer sort of `int[]`.
- **When used:** `main` sorts `{45,12,78,23,9}`.
- **Called by:** `main`. **Design pattern:** utility class (all static).
- **Complexity:** **O(n log n)** all cases, **O(n)** space, **stable**.

### 4.11 `QuickSort` — package `airlink.sorting`
- **Responsibility:** in‑place Lomuto‑partition quicksort (pivot = last element).
- **When used:** `main` sorts `{55,11,99,22,44}`.
- **Complexity:** **O(n log n)** avg, **O(n²)** worst, **O(log n)** stack, not stable.

### 4.12 `HeapSort` — package `airlink.sorting`
- **Responsibility:** in‑place sort using a binary **max‑heap**.
- **When used:** `main` sorts `{70,20,90,10,50}`.
- **Complexity:** **O(n log n)** all cases, **O(1)** space, not stable.

### 4.13 `Airport` — package `airlink.model`
- **Responsibility:** immutable‑ish POJO: `airportCode`, `airportName`, `city`.
- **When used:** **instantiated & printed by `main`** (`new Airport("HYD", …)`).
- **Members:** constructor, 3 getters, `toString()`.

### 4.14 `Passenger` — package `airlink.model`
- **Responsibility:** POJO: `passengerId`, `name`, `flightNumber`.
- **When used:** **instantiated & printed by `main`**. Constructor, 3 getters, `toString()`.

### 4.15 `flight` — package `airlink.model` *(lowercase name)*
- **Responsibility:** POJO: `flightId`, `source`, `destination`, `departureTime`.
- **When used:** **instantiated & printed by `main`**. Constructor, 4 getters, `toString()`.

### 4.16 `module-info` — module descriptor
- **Responsibility:** declares the named module `AirLink {}` (empty — no `exports`,
  no `requires` beyond the implicit `java.base`).
- **Effect:** all packages live in one module; nothing is exported (fine because
  the app runs its own `main` from inside the module).

---

# 5. Variables (Fields)

> Local variables inside methods are covered in §7. This section lists **fields**.

### `AVLTree`
| Field | Type | Meaning | Initialized | Modified | Accessed |
|-------|------|---------|-------------|----------|----------|
| `root` | `Node` | root of the tree | implicitly `null` | `insert(int)` sets `root = insert(root,key)` | every public op |
| `Node.key` | `int` | the stored value/key | `Node` ctor | never (immutable after create) | comparisons, inorder print |
| `Node.height` | `int` | subtree height (leaf=1) | ctor (=1) | `insert`, `leftRotate`, `rightRotate` | `height()`, `getBalance()` |
| `Node.left` | `Node` | left child | `null` | insert/rotations | traversal/balance |
| `Node.right` | `Node` | right child | `null` | insert/rotations | traversal/balance |

*Why chosen:* `int key` because the demo stores integer keys; per‑node `height`
caches height so balance is O(1) instead of recomputed.

### `SegmentTree`
| Field | Type | Meaning | Initialized | Modified | Accessed |
|-------|------|---------|-------------|----------|----------|
| `tree` | `int[]` | segment tree array, size `4n` | constructor | `build`, `update` | `query`, `update` |
| `n` | `int` | number of leaves (input length) | constructor | never | bounds in recursion |

*Why `4n`:* a safe upper bound on nodes for a recursive segment tree.

### `FenwickTree`
| Field | Type | Meaning | Initialized | Modified | Accessed |
|-------|------|---------|-------------|----------|----------|
| `bit` | `int[]` | 1‑indexed BIT array, size `n+1` | constructor | `update` | `prefixSum` |
| `n` | `int` | logical size | constructor | never | loop bounds |

*Why `n+1`:* the BIT is **1‑indexed**; index 0 is unused.

### `AirportGraph`
| Field | Type | Meaning | Initialized | Modified | Accessed |
|-------|------|---------|-------------|----------|----------|
| `graph` | `Map<String,List<String>>` | adjacency list: airport → neighbours | constructor (`HashMap`) | `addRoute` | `bfs`, `dfs`, `dfsUtil` |

*Why `Map<String,List<String>>`:* airports identified by code strings; each maps
to a list of directed destinations.

### `Dijkstra` / `BellmanFord` (inner `Edge` fields)
| Class.Field | Type | Meaning |
|-------------|------|---------|
| `Dijkstra.Edge.destination` | `int` | target vertex index |
| `Dijkstra.Edge.weight` | `int` | edge cost |
| `BellmanFord.Edge.source` | `int` | source vertex index |
| `BellmanFord.Edge.destination` | `int` | target vertex index |
| `BellmanFord.Edge.weight` | `int` | edge cost (may be negative) |

### `FloydWarshall`
| Field | Type | Meaning |
|-------|------|---------|
| `INF` | `static final int = 99999` | sentinel for "no path" (avoids overflow vs `Integer.MAX_VALUE`) |

### `mst` (Kruskal) — nested `Edge` fields + local `parent[]`
| Member | Type | Meaning |
|--------|------|---------|
| `mst.Edge.source` | `int` | one endpoint of the route |
| `mst.Edge.destination` | `int` | other endpoint |
| `mst.Edge.weight` | `int` | route cost (sort key) |
| `parent[]` (local in `minimumSpanningTree`) | `int[]` | Union‑Find set leaders; `find`/`union` operate on it |

### `model.Airport` / `Passenger` / `flight`
All fields are **private** and set once in the constructor; read via getters; never
mutated (no setters). Instantiated in `main`. (See §6.)

---

# 6. Constructors

| Class | Signature | Purpose / Initialization | Objects created in project |
|-------|-----------|--------------------------|----------------------------|
| `AVLTree` | *(implicit no‑arg)* | `root` defaults to `null` | `new AVLTree()` in `main` |
| `AVLTree.Node` | `Node(int key)` | sets `key`, `height=1`; children `null` | created inside `insert(Node,int)` |
| `SegmentTree` | `SegmentTree(int[] arr)` | `n=arr.length`; `tree=new int[4*n]`; calls `build(arr,1,0,n-1)` | `new SegmentTree(passengers)` in `main` |
| `FenwickTree` | `FenwickTree(int size)` | `n=size`; `bit=new int[n+1]` (all zeros) | `new FenwickTree(5)` in `main` |
| `AirportGraph` | `AirportGraph()` | `graph=new HashMap<>()` | `new AirportGraph()` in `main` |
| `Dijkstra.Edge` | `public Edge(int destination,int weight)` | field assignment | `new Dijkstra.Edge(...)` in `main` (4×) |
| `BellmanFord.Edge` | `public Edge(int source,int destination,int weight)` | field assignment | `new BellmanFord.Edge(...)` in `main` (4×) |
| `mst.Edge` | `public Edge(int source,int destination,int weight)` | field assignment | `new mst.Edge(...)` in `main` (4×) |
| `Airport` | `Airport(String code,String name,String city)` | field assignment | `new Airport("HYD", …)` in `main` |
| `Passenger` | `Passenger(int id,String name,String flightNumber)` | field assignment | `new Passenger(1, …)` in `main` |
| `flight` | `flight(int id,String src,String dst,int dep)` | field assignment | `new flight(101, …)` in `main` |

> `MergeSort`, `QuickSort`, `HeapSort`, `FloydWarshall`, `mst` have **no explicit
> constructor** and their algorithms are used purely via **static** methods — the
> classes themselves are never instantiated (though `mst.Edge` is).

---

# 7. Methods (every method)

> For each: signature, purpose, params, return, algorithm, step‑by‑step, time/space,
> callers/callees, airline example, viva Qs, example output.

## 7.A `airlink.main`

### `public static void main(String[] args)`
- **Purpose:** run the full demo.
- **Params:** `args` (unused). **Returns:** `void`.
- **Algorithm/flow:** sequential calls (see §10).
- **Step‑by‑step:**
  1. Print banner.
  2. `AVLTree`: insert `103,101,105,102` → `inorder()`.
  3. `SegmentTree({100,150,200,250,300})` → `query(1,3)`.
  4. `FenwickTree(5)` → 5 `update`s → `rangeSum(0,4)`.
  5. `AirportGraph`: 3 `addRoute`s → `bfs("HYD")`, `dfs("HYD")`.
  6. `MergeSort.sort`, 7. `QuickSort.sort`, 8. `HeapSort.sort` (+ `printArray`).
  9. `new Airport/flight/Passenger` → `println` (uses `toString()`).
  10. Build weighted graph → `Dijkstra.shortestPath`, `BellmanFord.shortestPath`,
      `FloydWarshall.shortestPaths`, `mst.minimumSpanningTree`.
  11. Print success banner.
- **Time/Space:** trivial (constant‑size inputs).
- **Calls:** all demo classes. **Called by:** JVM.
- **Airline example:** "boot the airline analytics console and print every report".
- **Viva Qs:** *Why is `main` static?* (entry point, no instance needed) · *Why
  lowercase class name?* (convention violation — should be `Main`).
- **Output:** the full banner block in §10.

---

## 7.B `airlink.tress.AVLTree`

### `private int height(Node node)`
- **Purpose:** safe height read. **Returns:** `0` if `null`, else `node.height`.
- **Algorithm:** O(1) field read. **Calls:** none. **Called by:** `getBalance`,
  `insert`, rotations.
- **Viva Q:** *Why store height per node?* → makes balance‑factor O(1).

### `private int getBalance(Node node)`
- **Purpose:** balance factor = `height(left) − height(right)`.
- **Returns:** `int` in normal range `[-2,2]` during insertion.
- **Interpretation:** `>1` left‑heavy, `<-1` right‑heavy. **Time:** O(1).

### `private Node rightRotate(Node y)`
- **Purpose:** fix **Left‑Left** imbalance.
- **Algorithm:** `x = y.left; t2 = x.right; x.right=y; y.left=t2;` then recompute
  `y.height`, `x.height`; return new subtree root `x`.
- **ASCII:**
  ```
        y            x
       / \          / \
      x   T3  -->  T1  y
     / \              / \
    T1 T2           T2  T3
  ```
- **Time:** O(1). **Called by:** `insert` (LL and LR cases).

### `private Node leftRotate(Node x)`
- **Purpose:** fix **Right‑Right** imbalance (mirror of `rightRotate`).
- **Algorithm:** `y = x.right; t2 = y.left; y.left=x; x.right=t2;` recompute heights;
  return `y`. **Time:** O(1).

### `private Node insert(Node node, int key)`
- **Purpose:** recursive BST insert + rebalance.
- **Params:** current subtree `node`, `key`. **Returns:** new subtree root.
- **Step‑by‑step:**
  1. If `node==null` → `new Node(key)`.
  2. `key<node.key` → recurse left; `key>node.key` → recurse right; equal → return
     (duplicates ignored).
  3. Update `node.height`.
  4. Compute `balance`; apply one of 4 cases:
     | Case | Test | Fix |
     |------|------|-----|
     | LL | `balance>1 && key<node.left.key` | `rightRotate(node)` |
     | RR | `balance<-1 && key>node.right.key` | `leftRotate(node)` |
     | LR | `balance>1 && key>node.left.key` | `node.left=leftRotate(node.left); rightRotate(node)` |
     | RL | `balance<-1 && key<node.right.key` | `node.right=rightRotate(node.right); leftRotate(node)` |
  5. Return `node`.
- **Time:** O(log n) (one root‑to‑leaf path). **Space:** O(log n) recursion.
- **Airline example:** insert flight IDs keeping the index balanced for fast lookup.
- **Viva Qs:** *Worst case of plain BST?* O(n) skewed · *How does AVL prevent it?*
  rotations keep height ~1.44·log n · *Which case for inserting 102 after 103,101,105?*
  (trace it).

### `public void insert(int key)`
- **Purpose:** public entry; `root = insert(root, key)`. **Time:** O(log n).
- **Called by:** `main`.

### `public void inorder()` / `private void inorder(Node node)`
- **Purpose:** print keys ascending (left, node, right).
- **Time:** O(n). **Output for demo:** `101 102 103 105`.
- **Viva Q:** *Why does inorder of a BST give sorted order?* (BST invariant).

---

## 7.C `airlink.tress.SegmentTree`

### `private void build(int[] arr, int node, int start, int end)`
- **Purpose:** construct the tree bottom‑up.
- **Step‑by‑step:** if `start==end` leaf = `arr[start]`; else split at `mid`,
  build `2*node` and `2*node+1`, set `tree[node]=left+right`.
- **Time:** O(n). **Called by:** constructor.

### `public int query(int left, int right)` → `private int query(node,start,end,left,right)`
- **Purpose:** sum of `arr[left..right]`.
- **Three cases per node:** no overlap → `0`; total overlap → `tree[node]`; partial
  → recurse both children and add.
- **Time:** O(log n). **Demo:** `query(1,3)` over `{100,150,200,250,300}` =
  `150+200+250 = 600`.
- **Airline example:** total passengers across flights 1–3.

### `public void update(int index,int value)` → `private update(...)` *(public but UNUSED)*
- **Purpose:** **set** `arr[index]=value` and refresh ancestor sums.
- **Time:** O(log n). **Flag:** not called by `main`.
- **Contrast:** this **sets**; `FenwickTree.update` **adds**.

---

## 7.D `airlink.tress.FenwickTree`

### `public void update(int index, int value)`
- **Purpose:** **add** `value` at position `index` (0‑based external → `index++`).
- **Algorithm:** `while(index<=n){ bit[index]+=value; index += index & (-index); }`
  — `index & -index` isolates the lowest set bit to step to the next responsible node.
- **Time:** O(log n). **Demo:** five calls add 100..300 at positions 0..4.

### `public int prefixSum(int index)`
- **Purpose:** sum of `[0..index]`. `index++`; `while(index>0){ sum+=bit[index];
  index -= index & (-index); }`. **Time:** O(log n).

### `public int rangeSum(int left, int right)`
- **Purpose:** `[left..right]` sum. If `left==0` → `prefixSum(right)` else
  `prefixSum(right) − prefixSum(left-1)`. **Time:** O(log n).
- **Demo:** `rangeSum(0,4)=1000`. **Airline example:** cumulative seats sold across
  a flight range.
- **Viva Q:** *What does `i & -i` compute?* → lowest set bit (range each node covers).

---

## 7.E `airlink.graph.AirportGraph`

### `public void addRoute(String source, String destination)`
- **Purpose:** add a **directed** edge `source → destination`.
- **Algorithm:** `putIfAbsent` both keys (so both appear as vertices), then
  `graph.get(source).add(destination)`. **Time:** O(1) amortized.
- **Viva Q:** *Is the graph directed or undirected?* → **Directed** (only one
  direction added). To make undirected, also add the reverse edge.

### `public void bfs(String start)`
- **Purpose:** breadth‑first traversal from `start`.
- **Algorithm:** `visited` (`HashSet`) + `queue` (`LinkedList`); enqueue start;
  pop, print, enqueue unvisited neighbours.
- **Time:** O(V+E), **Space:** O(V). **Demo:** `HYD DEL MUM BLR`.

### `public void dfs(String start)` / `private void dfsUtil(String node, Set<String> visited)`
- **Purpose:** depth‑first traversal (recursive).
- **Algorithm:** mark+print node, recurse into unvisited neighbours.
- **Time:** O(V+E), **Space:** O(V) recursion. **Demo:** `HYD DEL MUM BLR`.
- **Viva Q:** *BFS vs DFS data structure?* → queue vs stack/recursion · *Why same
  output here?* → input is a simple linear chain.
- **Edge note:** `graph.get(node)` would NPE for an unknown node, but `addRoute`
  guarantees every referenced node exists as a key.

---

## 7.F `airlink.graph.Dijkstra` *(called by `main`)*

### `public static void shortestPath(List<List<Edge>> graph, int source)`
- **Purpose:** shortest distance from `source` to all nodes (weights ≥ 0).
- **Algorithm:** `distance[]` init `MAX_VALUE`, `distance[source]=0`; min‑heap
  `PriorityQueue<int[]>` ordered by `a[1]`; pop closest, skip stale, relax edges.
- **Time:** O((V+E) log V). **Space:** O(V). **Output:** `Node i -> dist`.
- **Demo:** on HYD(0)→DEL(1,10)→MUM(2,10)→BLR(3,20) plus HYD→MUM(30) → `0,10,20,40`.
- **Airline example:** cheapest fare from a hub to every airport.
- **Viva Q:** *Why does Dijkstra fail on negative edges?* → greedy "settled"
  assumption breaks.

---

## 7.G `airlink.graph.BellmanFord` *(called by `main`)*

### `public static void shortestPath(List<Edge> edges, int vertices, int source)`
- **Purpose:** shortest paths allowing **negative** weights; detect negative cycle.
- **Algorithm:** relax all edges `V−1` times; one extra pass — if still relaxable →
  `"Negative weight cycle detected!"`.
- **Time:** O(V·E). **Demo:** same graph as Dijkstra (edge‑list form) → `0,10,20,40`.
- **Airline example:** fares with rebates (negative legs); detect impossible
  "infinite discount" loops.
- **Viva Q:** *Why V−1 iterations?* → longest simple path has ≤ V−1 edges.

---

## 7.H `airlink.graph.FloydWarshall` *(called by `main`)*

### `public static void shortestPaths(int[][] graph)`
- **Purpose:** **all‑pairs** shortest paths via DP.
- **Algorithm:** copy to `dist`; triple loop `k,i,j`: if `dist[i][k]+dist[k][j] <
  dist[i][j]` update. Prints matrix (`INF` where unreachable).
- **Time:** O(V³). **Space:** O(V²). **Demo:** 4×4 matrix; row 0 = `0 10 20 40`.
- **Airline example:** precompute shortest cost between **every** pair of airports.

---

## 7.H₂ `airlink.graph.mst` — Kruskal MST *(called by `main`)*

### `public static void minimumSpanningTree(int vertices, List<Edge> edges)`
- **Purpose:** build a **Minimum Spanning Tree** — the cheapest set of routes that
  connects every airport with no cycles.
- **Helpers:** `find(parent,node)` (set leader + path compression), `union(parent,a,b)`.
- **Algorithm (Kruskal):** ① sort edges by weight; ② each vertex its own set;
  ③ scan edges, add one only if its endpoints are in **different** sets (else it
  forms a cycle) and `union` them; ④ stop at `V−1` edges. Prints each chosen edge
  and `Total MST cost`.
- **Time:** O(E log E) (sort‑dominated); Union‑Find ops ~O(α(V)).
- **Demo:** picks `0‑1(10)`, `1‑2(10)`, `2‑3(20)`, skips `0‑2(30)` (cycle) →
  `Total MST cost: 40`.
- **Airline example:** lay the minimum‑cost cabling/route backbone touching all hubs.
- **Viva Q:** *Kruskal vs Prim?* → Kruskal sorts edges + Union‑Find (good for sparse);
  Prim grows from one node with a PQ · *What does Union‑Find prevent?* → cycles.

---

## 7.I `airlink.sorting.MergeSort`

### `public static void sort(int[] arr)` → `mergeSort` → `merge`
- **Purpose:** stable ascending sort.
- **`mergeSort(arr,left,right)`:** split at `mid`, recurse both halves, `merge`.
- **`merge(arr,left,mid,right)`:** copy halves into `L`,`R`; merge back in order;
  drain leftovers.
- **Time:** O(n log n) all cases. **Space:** O(n). **Stable:** yes.
- **Demo:** `{45,12,78,23,9}` → `9 12 23 45 78`.

### `public static void printArray(int[] arr)`
- Prints space‑separated values + newline. O(n).

---

## 7.J `airlink.sorting.QuickSort`

### `public static void sort(int[] arr)` → `quickSort` → `partition`
- **Purpose:** in‑place sort.
- **`partition(arr,low,high)`:** **Lomuto**, pivot = `arr[high]`; `i` tracks the
  boundary of smaller elements; swap pivot into place; return pivot index.
- **Time:** O(n log n) avg, **O(n²)** worst (e.g. already sorted with last‑element
  pivot). **Space:** O(log n). **Stable:** no.
- **Demo:** `{55,11,99,22,44}` → `11 22 44 55 99`.
- **Viva Q:** *When is quicksort O(n²)?* → bad pivots (sorted input here) ·
  *Fix?* → randomized/median‑of‑three pivot.

### `public static void printArray(int[] arr)` — O(n).

---

## 7.K `airlink.sorting.HeapSort`

### `public static void sort(int[] arr)` → `heapify`
- **Purpose:** in‑place sort via max‑heap.
- **Algorithm:** build max‑heap (`i = n/2−1 … 0`); repeatedly swap root↔last,
  shrink, `heapify(arr,i,0)`.
- **`heapify(arr,n,i)`:** sift‑down; children `2i+1`,`2i+2`; swap with larger child.
- **Time:** O(n log n) all cases. **Space:** O(1). **Stable:** no.
- **Demo:** `{70,20,90,10,50}` → `10 20 50 70 90`.
- **Viva Q:** *Array index of children in a heap?* `2i+1`, `2i+2` · *Build‑heap
  cost?* O(n).

### `public static void printArray(int[] arr)` — O(n).

---

## 7.L `airlink.model.*` *(instantiated by `main`)*

### `Airport`: `getAirportCode()`, `getAirportName()`, `getCity()`, `toString()`
### `Passenger`: `getPassengerId()`, `getName()`, `getFlightNumber()`, `toString()`
### `flight`: `getFlightId()`, `getSource()`, `getDestination()`, `getDepartureTime()`, `toString()`
- **Purpose:** read‑only accessors + human‑readable string. O(1) each.
- **Status:** `main` constructs one object of each type and prints it (invoking the
  overridden `toString()`). The getters exist but `main` only uses `toString()`; the
  getters remain available for future use (e.g. storing real objects in the graph).

---

# 8. Algorithms

> Each entry: problem solved · why chosen · pros · cons · implementation ·
> intuition · complexity · airline use · alternatives.

### 8.1 AVL Tree (balanced BST)
- **Problem:** keep an ordered set with fast insert/search even on sorted input.
- **Why chosen:** guarantees **O(log n)** vs plain BST's O(n) worst case.
- **Pros:** strict balance → fast lookups. **Cons:** rotation bookkeeping;
  more rotations than a red‑black tree on insert‑heavy loads.
- **Implementation:** per‑node height + 4 rotation cases (LL/RR/LR/RL).
- **Intuition:** keep `|height(left)−height(right)| ≤ 1` everywhere.
- **Complexity:** insert/search O(log n), space O(n).
- **Airline use:** ordered index of flight numbers.
- **Alternatives:** Red‑Black tree (looser balance, fewer rotations), plain BST,
  `TreeMap`.

### 8.2 Segment Tree
- **Problem:** range‑sum query + point update, both fast.
- **Why chosen:** flexible range aggregates.
- **Pros:** O(log n) query/update; generalizes to min/max/gcd. **Cons:** ~4n memory.
- **Intuition:** each node stores the aggregate of a contiguous range.
- **Complexity:** build O(n), query/update O(log n).
- **Airline use:** passengers across a flight range.
- **Alternatives:** Fenwick (sums only, less memory), prefix‑sum array (O(1) query
  but O(n) update).

### 8.3 Fenwick Tree (BIT)
- **Problem:** prefix sums + point add in O(log n) with minimal code/memory.
- **Pros:** compact, simple. **Cons:** sums/invertible ops only; less general than
  segment tree.
- **Intuition:** `i & -i` partitions `[1..i]` into log n aligned blocks.
- **Complexity:** O(log n) per op, O(n) space.
- **Airline use:** cumulative seats sold.
- **Alternatives:** segment tree, prefix array.

### 8.4 Merge Sort
- **Problem:** sort with guaranteed O(n log n), stability.
- **Pros:** stable, predictable. **Cons:** O(n) extra memory.
- **Intuition:** sort halves, merge.
- **Alternatives:** quicksort (less memory), heapsort (O(1) space).

### 8.5 Quick Sort
- **Problem:** fast in‑place average‑case sort.
- **Pros:** cache‑friendly, low memory. **Cons:** O(n²) worst, not stable.
- **Intuition:** partition around a pivot, recurse.
- **Alternatives:** merge/heap sort; randomized pivot to avoid worst case.

### 8.6 Heap Sort
- **Problem:** O(n log n) sort with **O(1)** extra space.
- **Pros:** in‑place, no worst‑case blowup. **Cons:** not stable, poor cache locality.
- **Intuition:** max‑heap → repeatedly extract max to the end.

### 8.7 BFS
- **Problem:** level‑order reachability / shortest hops in unweighted graphs.
- **Data structure:** queue. **Complexity:** O(V+E).
- **Airline use:** "airports within k hops of a hub".

### 8.8 DFS
- **Problem:** deep traversal, reachability, cycle/topo foundations.
- **Data structure:** recursion/stack. **Complexity:** O(V+E).

### 8.9 Dijkstra *(implemented & used)*
- Non‑negative single‑source shortest path; min‑heap greedy; O((V+E) log V).
- **vs Bellman‑Ford:** faster but **no negative edges**.

### 8.10 Bellman‑Ford *(implemented & used)*
- Handles negatives + detects negative cycles; O(V·E).
- **vs Dijkstra:** slower, more general.

### 8.11 Floyd‑Warshall *(implemented & used)*
- All‑pairs DP; O(V³), O(V²) space. Best when you need *every* pair and the graph
  is dense/small.

### 8.12 MST — Kruskal's algorithm *(implemented & used)*
- **Problem:** connect all vertices with minimum total edge weight, no cycles.
- **Why chosen:** simplest correct MST for an edge‑list; pairs naturally with
  Union‑Find.
- **Implementation (`mst.java`):** sort edges by weight → add cheapest non‑cycle
  edge → stop at `V−1` edges. Cycles detected by **Union‑Find** (`find`/`union`
  with path compression).
- **Pros:** easy to reason about, great for **sparse** graphs. **Cons:** needs all
  edges sorted up front (Prim's can be better for dense graphs).
- **Complexity:** **O(E log E)**. **Union‑Find:** near‑constant amortized (α(V)).
- **Airline use:** minimum‑cost backbone connecting every hub.
- **vs Prim:** Kruskal = global edge sort + DSU (sparse); Prim = grow one tree with
  a PQ (dense). **Prim is not implemented** here (possible extension).

---

# 9. Data Structures

| Structure | Used in | Internal representation | Key operations | Complexity | Airline example |
|-----------|---------|--------------------------|----------------|------------|-----------------|
| Balanced BST (AVL) | `AVLTree` | linked `Node{key,height,left,right}` | insert, inorder | O(log n) / O(n) | ordered flight‑ID index |
| Segment Tree | `SegmentTree` | `int[4n]` array | build, query, update | O(n)/O(log n) | passengers over flight range |
| Fenwick Tree (BIT) | `FenwickTree` | `int[n+1]` array | update(add), prefixSum, rangeSum | O(log n) | cumulative seats sold |
| Adjacency list | `AirportGraph` | `HashMap<String,ArrayList<String>>` | addRoute, bfs, dfs | O(V+E) | route network |
| Min‑heap (PriorityQueue) | `Dijkstra` | binary heap of `int[]` | poll/add | O(log n) push/pop | cheapest‑route frontier |
| Edge list | `BellmanFord`, `mst` | `List<Edge>` | relax / sort+scan | — | fares; MST input |
| Adjacency matrix | `FloydWarshall` | `int[][]` | DP relax | O(V²) space | all‑pairs cost table |
| Union‑Find (DSU) | `mst` (Kruskal) | `int[] parent` | find, union (path compression) | ~O(α(V)) | cycle detection in MST |
| Queue | `AirportGraph.bfs` | `LinkedList` | offer/poll | O(1) | BFS frontier |
| Set | graph visited | `HashSet` | add/contains | O(1) | visited airports |
| Array | sorting | `int[]` | swap/compare | — | fares/IDs to order |

---

# 10. Execution Flow

### What happens after `java airlink.main`

```
JVM
 └─> main(String[] args)
      │
      ├─ println("===== AIRLINK SYSTEM =====")
      │
      ├─ AVLTree avl = new AVLTree()
      │     avl.insert(103) ─> insert(root,103)            // root=103
      │     avl.insert(101) ─> insert(...)                 // 101 left of 103
      │     avl.insert(105) ─> insert(...)                 // 105 right of 103
      │     avl.insert(102) ─> insert(...) [+rebalance]    // BST stays balanced
      │     avl.inorder() ───> inorder(root)               // prints 101 102 103 105
      │
      ├─ SegmentTree st = new SegmentTree({100,150,200,250,300})
      │     └─ build(arr,1,0,4)                            // fills tree[4n]
      │     st.query(1,3) ──> query(1,0,4,1,3)             // returns 600
      │
      ├─ FenwickTree fw = new FenwickTree(5)
      │     fw.update(0,100)…update(4,300)                 // 5 point-adds
      │     fw.rangeSum(0,4) ─> prefixSum(4)               // returns 1000
      │
      ├─ AirportGraph g = new AirportGraph()
      │     g.addRoute("HYD","DEL"); ("DEL","MUM"); ("MUM","BLR")
      │     g.bfs("HYD") ──> queue traversal               // HYD DEL MUM BLR
      │     g.dfs("HYD") ──> dfsUtil recursion             // HYD DEL MUM BLR
      │
      ├─ MergeSort.sort({45,12,78,23,9}) ─> mergeSort ─> merge   // 9 12 23 45 78
      ├─ QuickSort.sort({55,11,99,22,44}) ─> partition           // 11 22 44 55 99
      ├─ HeapSort.sort({70,20,90,10,50}) ─> heapify              // 10 20 50 70 90
      │
      ├─ new Airport(...) / new flight(...) / new Passenger(...)  // prints toString()
      │
      ├─ build weighted graph (0=HYD,1=DEL,2=MUM,3=BLR)
      │     Dijkstra.shortestPath(dijkstraGraph,0)               // 0 10 20 40
      │     BellmanFord.shortestPath(bellmanEdges,4,0)           // 0 10 20 40
      │     FloydWarshall.shortestPaths(routeMatrix)             // all-pairs matrix
      │     mst.minimumSpanningTree(4, mstEdges) ─> Kruskal+DSU  // MST cost 40
      │
      └─ println("===== PROJECT EXECUTED SUCCESSFULLY =====")
 JVM exits (return from main)
```

### Sequence diagram (Markdown / Mermaid)

```mermaid
sequenceDiagram
    participant JVM
    participant M as main
    participant AVL as AVLTree
    participant ST as SegmentTree
    participant FW as FenwickTree
    participant G as AirportGraph
    participant MS as MergeSort
    participant QS as QuickSort
    participant HS as HeapSort
    participant MD as model.*
    participant DJ as Dijkstra
    participant BF as BellmanFord
    participant FWa as FloydWarshall
    participant MST as mst (Kruskal)

    JVM->>M: main(args)
    M->>AVL: new + insert x4
    M->>AVL: inorder()
    AVL-->>M: 101 102 103 105
    M->>ST: new(arr) [build]
    M->>ST: query(1,3)
    ST-->>M: 600
    M->>FW: new(5) + update x5
    M->>FW: rangeSum(0,4)
    FW-->>M: 1000
    M->>G: addRoute x3
    M->>G: bfs("HYD")
    G-->>M: HYD DEL MUM BLR
    M->>G: dfs("HYD")
    G-->>M: HYD DEL MUM BLR
    M->>MS: sort + printArray
    MS-->>M: 9 12 23 45 78
    M->>QS: sort + printArray
    QS-->>M: 11 22 44 55 99
    M->>HS: sort + printArray
    HS-->>M: 10 20 50 70 90
    M->>MD: new Airport/flight/Passenger
    MD-->>M: toString() lines
    M->>DJ: shortestPath(graph,0)
    DJ-->>M: 0 10 20 40
    M->>BF: shortestPath(edges,4,0)
    BF-->>M: 0 10 20 40
    M->>FWa: shortestPaths(matrix)
    FWa-->>M: all-pairs matrix
    M->>MST: minimumSpanningTree(4,edges)
    MST-->>M: MST edges + cost 40
    M-->>JVM: return (exit)
```

### Verified console output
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

# 11. Package Dependencies

### Actual dependency graph (from imports)
```
                       airlink.main
            /      /        |        \        \
           ▼      ▼         ▼         ▼         ▼
   airlink.tress  airlink.graph  airlink.sorting  airlink.model
   (AVLTree,      (AirportGraph,  (MergeSort,      (Airport,
    SegmentTree,   Dijkstra,       QuickSort,       Passenger,
    FenwickTree)   BellmanFord,    HeapSort)        flight)
                   FloydWarshall,
                   mst)
```

- `main` → `tress`, `graph`, `sorting`, `model` (explicit `import`s — all four).
- Within `graph`, **all** classes (`AirportGraph`, `Dijkstra`, `BellmanFord`,
  `FloydWarshall`, `mst`) are now reached from `main`.
- `model` is now imported and instantiated by `main`.
- No package depends back on `main` (clean one‑way dependency, no cycles).

### Dependency facts table
| From | To | Mechanism | Used? |
|------|----|-----------|-------|
| `main` | `tress.AVLTree/SegmentTree/FenwickTree` | import + new | ✅ |
| `main` | `graph.AirportGraph` | import + new | ✅ |
| `main` | `sorting.*` | import + static call | ✅ |
| `main` | `graph.Dijkstra/BellmanFord/FloydWarshall/mst` | import + new Edge + static call | ✅ |
| `main` | `model.*` | import + new + `toString()` | ✅ |

---

# 12. UML Analysis

### 12.1 Class diagram (textual)
```
+----------------------+        uses        +------------------+
|        main          |------------------->|     AVLTree      |<>----+ Node (inner)
| + main(String[])     |------------------->|  - root:Node     |      | key,height,
+----------------------+------+   +-------->|  + insert(int)   |      | left,right
        |     |     |         |   |         |  + inorder()     |      +------------+
        |     |     |         |   |         +------------------+
        |     |     |         |   +-------->+------------------+
        |     |     |         +------------>|   SegmentTree    |
        |     |     |                       |  - tree:int[]    |
        |     |     |                       |  - n:int         |
        |     |     |                       +------------------+
        |     |     +---------------------->+------------------+
        |     |                             |   FenwickTree    |
        |     |                             +------------------+
        |     +------------------>+---------------------------+
        |                         |       AirportGraph        |
        |                         |  - graph:Map<String,List> |
        |                         +---------------------------+
        +----> MergeSort / QuickSort / HeapSort  (static utility, no state)
        +----> Dijkstra──Edge / BellmanFord──Edge / FloydWarshall  (weighted SP)
        +----> mst──Edge  (Kruskal + Union-Find)
        +----> Airport / Passenger / flight  (model POJOs, printed via toString)

  (All classes are now reachable from main.)
```

### 12.2 Relationships
| Relationship | Where | Explanation |
|--------------|-------|-------------|
| **Composition** | `AVLTree ◆── Node` | `Node` is a non‑static inner class; its instances are owned by the `AVLTree` and cannot meaningfully exist without it. |
| **Composition** | `Dijkstra ◆── Edge`, `BellmanFord ◆── Edge`, `mst ◆── Edge` | nested `Edge` types owned by the outer class. |
| **Aggregation** | `AirportGraph ◇── List<String>` | the map holds neighbour lists (data it manages). |
| **Dependency (uses)** | `main →` every class (trees, `AirportGraph`, sorters, `Dijkstra`/`BellmanFord`/`FloydWarshall`/`mst`, `model.*`) | `main` creates/uses them transiently. |
| **Association** | `SegmentTree`/`FenwickTree` → `int[]` | own an array field. |
| **Inheritance** | **none** | no `extends` between project classes. |
| **Interface realization** | **none** | no `implements` anywhere. |
| **Polymorphism** | the overridden `toString()` in `model.*` **is now invoked** when `main` prints the objects (`System.out.println(airport)` calls `Object.toString` dynamically) | the only runtime override in the active path; no subtype hierarchy. |

> **Key UML takeaway for viva:** the design is **flat** — utility classes +
> independent data structures coordinated by a driver. No inheritance/interfaces.

---

# 13. Object‑Oriented Programming

| OOP concept | Present? | Where in the code |
|-------------|----------|-------------------|
| **Encapsulation** | ✅ strong | private fields everywhere: `AVLTree.root`, `SegmentTree.tree/n`, `FenwickTree.bit/n`, `AirportGraph.graph`, all `model.*` fields; access via public methods/getters. |
| **Abstraction** | ✅ partial | callers use `insert/query/bfs/sort` without knowing internals; **no abstract classes/interfaces** though. |
| **Inheritance** | ❌ | no `extends` among project classes (only implicit `Object`). |
| **Polymorphism** | ✅ runtime override | `@Override toString()` in `model.*` is invoked by `println(...)` in `main` (dynamic dispatch on `Object.toString`). |
| **Composition** | ✅ | `AVLTree`↔`Node`; outer↔`Edge` (`Dijkstra`/`BellmanFord`/`mst`). |
| **Aggregation** | ✅ | `AirportGraph` holds collections of data. |
| **Interfaces** | ❌ | none. |
| **Static methods / utility classes** | ✅ | `MergeSort`,`QuickSort`,`HeapSort`,`FloydWarshall`,`mst`,`Dijkstra`,`BellmanFord`. |
| **Constructors** | ✅ | explicit in `SegmentTree`,`FenwickTree`,`AirportGraph`, nested `Node`/`Edge`, and all `model.*`. |
| **Recursion** | ✅ | AVL insert/inorder, segment tree, DFS, merge/quick sort, heapify, Union‑Find `find`. |
| **Access modifiers** | ✅ | `private` fields/helpers, `public` API, `static` utilities; `Node` (inner), `Edge` (public static nested). |
| **Inner / nested classes** | ✅ | `AVLTree.Node` (inner), `Dijkstra.Edge`/`BellmanFord.Edge`/`mst.Edge` (public static nested). |

---

# 14. Java Concepts Used

| Concept | Used? | Where |
|---------|-------|-------|
| **Packages** | ✅ | `airlink`, `.tress`, `.graph`, `.sorting`, `.model` |
| **Java Modules (JPMS)** | ✅ | `module-info.java` → `module AirLink {}` |
| **Generics** | ✅ | `Map<String,List<String>>`, `PriorityQueue<int[]>`, `List<List<Edge>>` |
| **Collections framework** | ✅ | `HashMap`, `ArrayList`, `LinkedList`, `HashSet`, `PriorityQueue` |
| `HashMap` | ✅ | `AirportGraph.graph` |
| `ArrayList` | ✅ | adjacency lists in `AirportGraph` |
| `LinkedList` (as Queue) | ✅ | `AirportGraph.bfs` |
| `HashSet` (as Set) | ✅ | `visited` in BFS/DFS |
| `PriorityQueue` (min‑heap) | ✅ | `Dijkstra` (called by `main`) |
| `Queue` interface | ✅ | `Queue<String> queue` in BFS |
| **Recursion** | ✅ | AVL insert/inorder, segment tree build/query/update, DFS, merge/quick sort, heapify, Union‑Find `find` |
| **Arrays** | ✅ | sorting, segment/Fenwick trees, Floyd‑Warshall matrix, Union‑Find `parent[]` |
| **Comparator / lambda** | ✅ | `Comparator.comparingInt(a -> a[1])` in `Dijkstra`; `Comparator.comparingInt(e -> e.weight)` (edge sort) in `mst` |
| **`List.sort(...)`** | ✅ | sorting edges by weight in `mst` (Kruskal) |
| **Enhanced for‑loop** | ✅ | iterating neighbours/edges/arrays |
| **`Arrays.fill`** | ✅ | `Dijkstra`, `BellmanFord` distance init |
| **`Math.max`** | ✅ | AVL height calc |
| **`@Override` annotation** | ✅ | `toString()` in `model.*` (invoked by `main`) |
| **Integer constants** | ✅ | `Integer.MAX_VALUE` (Dijkstra/BellmanFord), `INF=99999` (FloydWarshall + the `INF` literal in `main`) |
| **`static final`** | ✅ | `INF` in `FloydWarshall` |
| **Union‑Find / Disjoint Set** | ✅ | `mst` (`find`/`union` with path compression) |
| **Streams** | ❌ | not used |
| **Records / Enums** | ❌ | not used |
| **Exceptions (custom/try‑catch)** | ❌ | none |
| **Interfaces (custom)** | ❌ | none |
| **Generics (custom type params)** | ❌ | only library generics used |
| **JUnit / tests** | ❌ | none |
| **Maven / Gradle** | ❌ | plain `javac` |

---

# 15. Project Architecture

### 15.1 Layered view
```
┌──────────────────────────────────────────────────────────┐
│ Presentation / Driver layer:  airlink.main (console I/O)   │
├──────────────────────────────────────────────────────────┤
│ Algorithm / Service layer:   sorting.*, graph.* (shortest  │
│                              path family)                  │
├──────────────────────────────────────────────────────────┤
│ Data‑structure layer:        tress.* (AVL/Segment/Fenwick),│
│                              graph.AirportGraph            │
├──────────────────────────────────────────────────────────┤
│ Domain model layer:          model.* (Airport/Passenger/   │
│                              flight) — instantiated by main │
└──────────────────────────────────────────────────────────┘
```

### 15.2 Flow of data
Hard‑coded literals in `main` → passed into structures/algorithms → results
printed to `System.out`. **No persistence, no input, no network.**

### 15.3 Responsibilities
- `main`: orchestration + I/O.
- `tress`/`graph`: store & query.
- `sorting`/shortest‑path/`mst`: compute.
- `model`: carries domain data (built and printed by `main`).

### 15.4 Scalability
- Algorithms are asymptotically sound, but **inputs are hard‑coded** → no scaling
  path without code changes (no file/DB/CLI input).
- Each class is independent → easy to reuse in a larger app.

### 15.5 Future improvements
Add a `Scanner` menu; replace `String` graph nodes with `Airport` objects; call
`SegmentTree.update()`; add AVL `search`/`delete`; add a Prim's MST for comparison;
add JUnit tests; move to Maven/Gradle. (See §17. The shortest‑path classes, a real
Kruskal MST, and `model.*` are **already** wired into `main`.)

---

# 16. Viva Preparation

> Faculty questions, ideal answers, common mistakes, follow‑ups — per class.

### `main`
- **Q:** Why is `main` `static`? **A:** The JVM calls it without creating an object;
  `static` lets it run on the class itself.
- **Q:** What does `String[] args` do here? **A:** Holds command‑line args; unused
  in this project.
- **Common mistake:** saying the class name `main` is required — the *method* must
  be `main`, the class can be anything (here it's poorly named lowercase `main`).
- **Follow‑up:** How would you make it interactive? → add a `Scanner` menu.

### `AVLTree`
- **Q:** Difference between BST and AVL? **A:** AVL is a height‑balanced BST
  guaranteeing O(log n); a plain BST can degrade to O(n).
- **Q:** What is a balance factor? **A:** `height(left) − height(right)`; must stay
  in `{−1,0,1}`.
- **Q:** Name the 4 rotation cases. **A:** LL, RR, LR, RL.
- **Common mistake:** forgetting to update heights before checking balance.
- **Follow‑up:** Why not red‑black? → fewer rotations on insert; looser balance.

### `SegmentTree`
- **Q:** Why size `4n`? **A:** safe upper bound on nodes for the recursive layout.
- **Q:** Query complexity? **A:** O(log n).
- **Mistake:** confusing it with a Fenwick tree.
- **Follow‑up:** How to do range‑min instead of range‑sum? → change the combine op.

### `FenwickTree`
- **Q:** What does `i & -i` give? **A:** the lowest set bit (size of the range a
  node covers). **Q:** 1‑indexed why? → simplifies the bit jumps.
- **Mistake:** thinking `update` *sets* — here it **adds**.
- **Follow‑up:** Fenwick vs Segment tree? → Fenwick = less memory, sums only.

### `AirportGraph`
- **Q:** Directed or undirected? **A:** **Directed** (single edge added).
- **Q:** BFS vs DFS structures? **A:** queue vs stack/recursion.
- **Mistake:** assuming undirected; or assuming BFS gives shortest *weighted* path
  (it gives fewest hops only).
- **Follow‑up:** make it undirected? → add reverse edge in `addRoute`.

### `Dijkstra` / `BellmanFord` / `FloydWarshall`
- **Q:** Dijkstra vs Bellman‑Ford? → Dijkstra faster, no negatives; BF handles
  negatives + detects cycles.
- **Q:** When Floyd‑Warshall? → all‑pairs, small/dense graphs.
- **Q:** All three run on the same graph and Dijkstra/BF both print `0,10,20,40` —
  why? → no negative edges, so the greedy and the relaxation agree.
- **Follow‑up:** Why is `Edge` `public` now? → so `main` (in package `airlink`) can
  build edge lists for classes in `airlink.graph`.

### `mst` (Kruskal)
- **Q:** Which MST algorithm is used? **A:** **Kruskal's** — sort edges by weight,
  add the cheapest non‑cycle edge until `V−1` edges are chosen.
- **Q:** How are cycles detected? → **Union‑Find** (`find`/`union`); if both
  endpoints share a root, adding the edge would form a cycle, so skip it.
- **Q:** What is path compression? → in `find`, point each visited node directly at
  the root so future lookups are near‑O(1).
- **Q:** Kruskal vs Prim? → Kruskal = edge sort + DSU (sparse); Prim = grow from one
  vertex with a PQ (dense). Only Kruskal is implemented here.

### Sorting (`MergeSort`/`QuickSort`/`HeapSort`)
- **Q:** Which are stable? → Merge yes; Quick/Heap no.
- **Q:** Quicksort worst case? → O(n²) on sorted input with last‑element pivot.
- **Q:** Heapsort space? → O(1) in‑place.
- **Follow‑up:** Why three sorts? → compare trade‑offs (stability/memory/worst case).

### `model.Airport/Passenger/flight`
- **Q:** Where are these used? **A:** `main` creates one of each and prints it; the
  output uses each class's overridden `toString()`.
- **Q:** Which OOP concept does `System.out.println(airport)` demonstrate? →
  **polymorphism** (dynamic dispatch to the overridden `toString()`).
- **Follow‑up:** How would you integrate them deeper? → store `Airport` objects as
  graph nodes; sort `Passenger`/`flight` lists with the sort classes.

---

# 17. Missing Features

### Implementation status matrix
| Component | Status | Notes |
|-----------|--------|-------|
| AVL Tree | ✅ Implemented & used | insert + inorder only (no search/delete) |
| Segment Tree | ✅ Implemented; `update` **unused** | build + query used |
| Fenwick Tree | ✅ Implemented & used | update/prefixSum/rangeSum |
| Graph BFS/DFS | ✅ Implemented & used | directed graph |
| Dijkstra | ✅ Implemented & used | called by `main` on weighted graph |
| Bellman‑Ford | ✅ Implemented & used | called by `main` |
| Floyd‑Warshall | ✅ Implemented & used | called by `main` |
| `mst` (Kruskal MST) | ✅ Implemented & used | real Kruskal's algorithm, called by `main` |
| Union‑Find | ✅ Implemented & used | inside `mst` (`find`/`union` + path compression) |
| Kruskal | ✅ Implemented & used | in `mst.java` |
| Prim | ❌ Not present | possible extension (PQ‑based) |
| Merge/Quick/Heap sort | ✅ Implemented & used | |
| `model.Airport/Passenger/flight` | ✅ Implemented & used | instantiated + printed by `main` |
| AVL `search`/`delete` | ❌ Not implemented | only insert + inorder |
| User input / menu | ❌ Not present | all inputs hard‑coded |
| Persistence / file / DB | ❌ Not present | |
| Tests (JUnit) | ❌ Not present | |
| Exception handling | ❌ Not present | |

### Implemented vs intended
- **Intended (by names/structure):** a full airline system using domain models +
  the whole shortest‑path/MST family.
- **Actually wired up:** **everything** — AVL, Segment, Fenwick, BFS/DFS, three
  sorts, the three shortest‑path algorithms, a real Kruskal MST, and the model POJOs.
- **Remaining gaps:** `SegmentTree.update()` is never called; AVL has no
  `search`/`delete`; no user input, persistence, tests, or exception handling.

---

# 18. Code Quality Review

### Naming / convention issues
- **Lowercase class names:** `main`, `mst`, `flight` (should be `Main`, `Mst`/
  `MinimumSpanningTree`, `Flight`). Violates JavaBeans/Java naming convention.
- **Misspelled package:** `tress` should be `trees`.

### Dead / unused code
- `SegmentTree.update(...)` (public) — never called (the tree is built + queried
  only). This is now the **only** unused method.
- `args` parameter — unused (conventional for `main`).
- The getters on `model.*` are defined but `main` only triggers `toString()`; the
  getters remain available for future use.

### Duplicate code
- `printArray(int[])` is duplicated across all three sort classes (could be a
  shared utility).
- *(Resolved)* `mst.java` was previously a copy of `FloydWarshall`; it now contains
  a distinct Kruskal MST implementation.

### Correctness / robustness
- `AVLTree.Node` is a **non‑static inner class** → every node carries a hidden
  reference to the enclosing `AVLTree` (wasteful; make it `static`).
- `AirportGraph.bfs/dfs` call `graph.get(node)` with no null guard — safe only
  because `addRoute` always inserts both endpoints; a stray start node would NPE.
- No input validation anywhere (e.g. `query` bounds, `update` index range).
- Empty `module-info` exports nothing — fine for self‑run, but the module provides
  no encapsulation benefit as written.

### Performance notes
- All inputs tiny → no real perf concern. Structural improvements:
  make `Node` static; share `printArray`; consider iterative DFS for large graphs
  to avoid stack overflow.

### Suggested refactors (priority order)
1. Fix class names (`Main`, `Flight`, `Mst`) and package spelling (`trees`).
2. Make `AVLTree.Node` `static`; extract a shared `ArrayUtils.printArray`.
3. Call `SegmentTree.update()` in the demo (it's the only uncalled method).
4. Add `Scanner` input, validation, and JUnit tests.
5. *(Done)* Real Kruskal MST + Union‑Find in `mst.java`; `Dijkstra`/`BellmanFord`/
   `FloydWarshall` and `model.*` are now wired into `main`.

---

# 19. Summary Table

| Class | Package | Purpose | Key methods | Algorithm(s) | Complexity | Used by | Uses |
|-------|---------|---------|-------------|--------------|------------|---------|------|
| `main` | airlink | Driver/demo | `main` | — | — | JVM | all demo classes |
| `AVLTree` | tress | Balanced BST | `insert`,`inorder`,`leftRotate`,`rightRotate` | AVL | O(log n) | `main` | `Node`,`Math` |
| `SegmentTree` | tress | Range sum | `build`,`query`,`update*` | Segment tree | O(log n) | `main` | `int[]` |
| `FenwickTree` | tress | Prefix sum | `update`,`prefixSum`,`rangeSum` | BIT | O(log n) | `main` | `int[]` |
| `AirportGraph` | graph | Routes + traversal | `addRoute`,`bfs`,`dfs` | BFS/DFS | O(V+E) | `main` | `HashMap`,`Queue`,`Set` |
| `Dijkstra` | graph | SSSP ≥0 | `shortestPath` | Dijkstra | O((V+E)logV) | `main` | `PriorityQueue`,`Edge` |
| `BellmanFord` | graph | SSSP +neg | `shortestPath` | Bellman‑Ford | O(V·E) | `main` | `Edge`,`Arrays` |
| `FloydWarshall` | graph | All‑pairs | `shortestPaths` | Floyd‑Warshall | O(V³) | `main` | `int[][]` |
| `mst` | graph | Min spanning tree | `minimumSpanningTree`,`find`,`union` | Kruskal + Union‑Find | O(E log E) | `main` | `Edge`,`int[]` |
| `MergeSort` | sorting | Sort | `sort`,`printArray` | Merge sort | O(n log n) | `main` | `int[]` |
| `QuickSort` | sorting | Sort | `sort`,`partition` | Quick sort | O(n log n) avg | `main` | `int[]` |
| `HeapSort` | sorting | Sort | `sort`,`heapify` | Heap sort | O(n log n) | `main` | `int[]` |
| `Airport` | model | POJO | getters,`toString` | — | O(1) | `main` | — |
| `Passenger` | model | POJO | getters,`toString` | — | O(1) | `main` | — |
| `flight` | model | POJO | getters,`toString` | — | O(1) | `main` | — |

`*` `SegmentTree.update` is public but uncalled — the only unused method. Every
class is now used by `main`.

---

# 20. Final Cheat Sheet

### Packages
`airlink` (driver) · `airlink.tress` (trees) · `airlink.graph` (graphs) ·
`airlink.sorting` (sorts) · `airlink.model` (POJOs). Module: `AirLink`.

### Classes → one‑liners
- `main` — runs the demo (calls **every** class below).
- `AVLTree` — balanced BST (insert, inorder; LL/RR/LR/RL rotations).
- `SegmentTree` — `int[4n]`, range‑sum query/point‑set update.
- `FenwickTree` — `int[n+1]`, prefix‑sum, point‑**add** update.
- `AirportGraph` — directed adjacency list, BFS + DFS.
- `Dijkstra`/`BellmanFord`/`FloydWarshall` — shortest paths (used by `main`).
- `mst` — **Kruskal's MST + Union‑Find** (used by `main`).
- `MergeSort`/`QuickSort`/`HeapSort` — array sorts.
- `Airport`/`Passenger`/`flight` — POJOs (instantiated + printed by `main`).

### Complexity table (memorize)
| Op | Big‑O |
|----|-------|
| AVL insert/search | O(log n) |
| Segment build / query / update | O(n) / O(log n) / O(log n) |
| Fenwick update / query | O(log n) |
| BFS / DFS | O(V+E) |
| Dijkstra | O((V+E) log V) |
| Bellman‑Ford | O(V·E) |
| Floyd‑Warshall | O(V³) |
| MST (Kruskal) | O(E log E); Union‑Find ~O(α(V)) |
| Merge sort | O(n log n), O(n) space, stable |
| Quick sort | O(n log n) avg / O(n²) worst, O(log n), not stable |
| Heap sort | O(n log n), O(1), not stable |

### Demo results (memorize)
AVL inorder → `101 102 103 105` · Segment `query(1,3)` → `600` · Fenwick
`rangeSum(0,4)` → `1000` · BFS/DFS from HYD → `HYD DEL MUM BLR` · Merge →
`9 12 23 45 78` · Quick → `11 22 44 55 99` · Heap → `10 20 50 70 90` ·
Dijkstra/Bellman‑Ford → `0 10 20 40` · Floyd‑Warshall row 0 → `0 10 20 40` ·
Kruskal MST → edges `0‑1, 1‑2, 2‑3`, **total cost 40**.

### Top interview/viva Q&A (rapid fire)
1. **BST vs AVL?** AVL is height‑balanced → guaranteed O(log n).
2. **4 AVL rotations?** LL→right, RR→left, LR→left+right, RL→right+left.
3. **Segment vs Fenwick?** Fenwick: sums only, less memory; Segment: general,
   ~4n memory.
4. **`i & -i`?** lowest set bit (Fenwick range size).
5. **BFS vs DFS?** queue (levels) vs stack/recursion (depth).
6. **Dijkstra vs Bellman‑Ford?** non‑neg + faster vs negatives + cycle detection.
7. **When Floyd‑Warshall?** all‑pairs, dense/small graphs, O(V³).
8. **Stable sorts here?** Merge (yes); Quick/Heap (no).
9. **Quicksort worst case?** O(n²), sorted input + last‑element pivot.
10. **Heapsort space?** O(1) in‑place; children at `2i+1`, `2i+2`.
11. **Is the graph directed?** Yes — `addRoute` adds one direction.
12. **Which MST + how are cycles avoided?** Kruskal's; **Union‑Find** (`find`/`union`
    with path compression) rejects edges whose endpoints already share a set.
13. **What does `println(airport)` show (OOP)?** polymorphism — dynamic dispatch to
    the overridden `toString()`.
14. **Honest gaps?** `SegmentTree.update()` is the only uncalled method; AVL has no
    search/delete; no user input, persistence, tests, or exception handling.

### Build & run (memorize)
```powershell
# from AirLink/
javac -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin airlink.main
# or:  .\run.ps1
```

---

*End of PROJECT_COMPLETE_REFERENCE.md — generated from the actual source of the
AirLink project; verified compiling & running on JDK 25. Reflects the updated code:
`mst.java` is a real Kruskal MST (+ Union‑Find), and Dijkstra, Bellman‑Ford,
Floyd‑Warshall, and the `model.*` POJOs are all wired into `main`. The only
implemented‑but‑uncalled method is `SegmentTree.update()`.*
