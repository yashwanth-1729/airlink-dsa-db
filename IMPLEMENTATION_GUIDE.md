# AirLink — Build It Yourself (Step-by-Step Implementation Guide)

> A complete, beginner-friendly guide to building the **AirLink Airline Management
> System** from an empty folder. You will create every class yourself, understand
> *why* each line is there, add a **SQLite database**, and end with a working,
> menu-driven program.
>
> Follow the steps **in order** — each builds on the previous one.

---

## Table of Contents

0. [What you are building](#0-what-you-are-building)
1. [Tools you need](#1-tools-you-need)
2. [Create the project & folder structure](#2-create-the-project--folder-structure)
3. [Step 1 — The model classes (data holders)](#3-step-1--the-model-classes)
4. [Step 2 — The sorting algorithms](#4-step-2--the-sorting-algorithms)
5. [Step 3 — The tree data structures](#5-step-3--the-tree-data-structures)
6. [Step 4 — The graph algorithms](#6-step-4--the-graph-algorithms)
7. [Step 5 — The SQLite database layer](#7-step-5--the-sqlite-database-layer)
8. [Step 6 — The main menu (tying it together)](#8-step-6--the-main-menu)
9. [Step 7 — Compile & run](#9-step-7--compile--run)
10. [Step 8 — Test everything](#10-step-8--test-everything)
11. [Common errors & fixes](#11-common-errors--fixes)
12. [How to extend it](#12-how-to-extend-it)
13. [Build order recap](#13-build-order-recap)

---

## 0. What you are building

An **airline management system** that runs in the console. The user can:
- add / search / delete / display **flights**
- add **routes** and find the **cheapest route**, **distance table**, **minimum network**, and **reachable airports**
- **book** and list **passengers**
- view a **passenger-load report**

Behind the scenes, each feature is powered by a classic data structure or
algorithm, and everything is **saved to a SQLite database** so it survives between
runs.

| Feature (what the user sees) | Powered by (the DSA) |
|------------------------------|----------------------|
| Flights: add/search/delete/display | **AVL tree** (balanced BST) |
| Cheapest route | **Dijkstra** |
| Distance table | **Floyd–Warshall** |
| Minimum network | **Kruskal's MST + Union–Find** |
| Reachable airports | **BFS** (graph traversal) |
| Display passengers sorted | **Merge sort** |
| Passenger-load report | **Segment tree** |
| Persistence | **SQLite** (JDBC) |

---

## 1. Tools you need

| Tool | Why | Check it |
|------|-----|----------|
| **JDK 17 or newer** (this project tested on JDK 25) | compile & run Java | `java -version` and `javac -version` |
| A text editor / IDE — **Eclipse** or **VS Code** | write code | — |
| **sqlite-jdbc** jar | lets Java talk to SQLite | we download it in Step 5 |
| Terminal (PowerShell on Windows) | run commands | — |

> You do **not** need to install SQLite separately — the JDBC jar contains
> everything, and the database is just a single file (`airlink.db`) created
> automatically.

---

## 2. Create the project & folder structure

Java groups code into **packages**, and a package is just a folder. Create this
exact structure (folders inside folders):

```
AirLink/
├── src/
│   └── airlink/
│       ├── model/      (data classes)
│       ├── sorting/    (sorting algorithms)
│       ├── tress/      (tree data structures)   ← yes, spelled "tress"
│       ├── graph/      (graph algorithms)
│       └── db/         (database code)
├── lib/                (we'll put the SQLite jar here)
└── bin/                (compiled output - created automatically)
```

**Rule to remember:** the folder path under `src/` must match the `package`
line at the top of each file. A file that starts with `package airlink.model;`
**must** live in `src/airlink/model/`.

### Doing it in Eclipse
1. **File → New → Java Project**, name it `AirLink`, Finish.
2. Right-click `src` → **New → Package**, type `airlink.model`. Repeat for
   `airlink.sorting`, `airlink.tress`, `airlink.graph`, `airlink.db`.

### Doing it by hand (any editor)
Just create the folders shown above.

---

## 3. Step 1 — The model classes

These are **POJOs** (Plain Old Java Objects): simple classes that just hold data.
Start here because everything else uses them. The pattern for all three is the same:
**private fields + a constructor + getters + a `toString()`** (this is
*encapsulation* — data is private, accessed through methods).

### `src/airlink/model/Airport.java`
```java
package airlink.model;

public class Airport {

    private String airportCode;
    private String airportName;
    private String city;

    public Airport(String airportCode, String airportName, String city) {
        this.airportCode = airportCode;
        this.airportName = airportName;
        this.city = city;
    }

    public String getAirportCode() { return airportCode; }
    public String getAirportName() { return airportName; }
    public String getCity() { return city; }

    @Override
    public String toString() {
        return "Airport Code: " + airportCode +
               ", Airport Name: " + airportName +
               ", City: " + city;
    }
}
```

**Why:** `private` fields can't be changed from outside, so the object stays
valid. The constructor fills the fields once. `toString()` lets you
`System.out.println(airport)` and get a readable line — this is **polymorphism**
(Java calls *your* `toString` instead of the default).

### `src/airlink/model/Passenger.java`
```java
package airlink.model;

public class Passenger {

    private int passengerId;
    private String name;
    private String flightNumber;

    public Passenger(int passengerId, String name, String flightNumber) {
        this.passengerId = passengerId;
        this.name = name;
        this.flightNumber = flightNumber;
    }

    public int getPassengerId() { return passengerId; }
    public String getName() { return name; }
    public String getFlightNumber() { return flightNumber; }

    @Override
    public String toString() {
        return "Passenger ID: " + passengerId +
               ", Name: " + name +
               ", Flight: " + flightNumber;
    }
}
```

### `src/airlink/model/flight.java`
```java
package airlink.model;

public class flight {

    private int flightId;
    private String source;
    private String destination;
    private int departureTime;

    public flight(int flightId, String source, String destination, int departureTime) {
        this.flightId = flightId;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
    }

    public int getFlightId() { return flightId; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public int getDepartureTime() { return departureTime; }

    @Override
    public String toString() {
        return "Flight ID: " + flightId +
               ", Source: " + source +
               ", Destination: " + destination +
               ", Departure: " + departureTime;
    }
}
```

> **Tip:** `flight` should ideally be `Flight` (Java classes start uppercase).
> It's lowercase here to match the original project; you can rename it if you want
> cleaner code.

---

## 4. Step 2 — The sorting algorithms

These are **utility classes**: all methods are `static`, so you call them as
`MergeSort.sort(array)` without creating an object. Each has `sort(int[])` and
`printArray(int[])`.

### `src/airlink/sorting/MergeSort.java`
**Idea:** split the array in half, sort each half, then **merge** the two sorted
halves. Always O(n log n), and **stable**.
```java
package airlink.sorting;

public class MergeSort {

    public static void sort(int[] arr) {
        mergeSort(arr, 0, arr.length - 1);
    }

    private static void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);        // sort left half
            mergeSort(arr, mid + 1, right);   // sort right half
            merge(arr, left, mid, right);     // combine them
        }
    }

    private static void merge(int[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;
        int[] L = new int[n1];
        int[] R = new int[n2];
        for (int i = 0; i < n1; i++) L[i] = arr[left + i];
        for (int j = 0; j < n2; j++) R[j] = arr[mid + 1 + j];

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (L[i] <= R[j]) arr[k++] = L[i++];
            else              arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }

    public static void printArray(int[] arr) {
        for (int num : arr) System.out.print(num + " ");
        System.out.println();
    }
}
```
**How `merge` works:** copy the two halves into temp arrays `L` and `R`, then walk
both with pointers `i`/`j`, always taking the smaller front element back into `arr`.

### `src/airlink/sorting/QuickSort.java`
**Idea:** pick a **pivot** (last element), put smaller items left and bigger items
right (**partition**), then recurse on each side. O(n log n) average.
```java
package airlink.sorting;

public class QuickSort {

    public static void sort(int[] arr) {
        quickSort(arr, 0, arr.length - 1);
    }

    private static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi - 1);
            quickSort(arr, pi + 1, high);
        }
    }

    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;                  // boundary of "smaller" region
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                int t = arr[i]; arr[i] = arr[j]; arr[j] = t;  // swap
            }
        }
        int t = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = t; // pivot in place
        return i + 1;
    }

    public static void printArray(int[] arr) {
        for (int num : arr) System.out.print(num + " ");
        System.out.println();
    }
}
```

### `src/airlink/sorting/HeapSort.java`
**Idea:** turn the array into a **max-heap** (biggest at the top), then repeatedly
swap the top to the end and re-heapify. O(n log n), in-place.
```java
package airlink.sorting;

public class HeapSort {

    public static void sort(int[] arr) {
        int n = arr.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(arr, n, i);  // build heap
        for (int i = n - 1; i > 0; i--) {
            int t = arr[0]; arr[0] = arr[i]; arr[i] = t;          // move max to end
            heapify(arr, i, 0);                                   // fix the rest
        }
    }

    private static void heapify(int[] arr, int n, int i) {
        int largest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;
        if (left < n && arr[left] > arr[largest]) largest = left;
        if (right < n && arr[right] > arr[largest]) largest = right;
        if (largest != i) {
            int t = arr[i]; arr[i] = arr[largest]; arr[largest] = t;
            heapify(arr, n, largest);
        }
    }

    public static void printArray(int[] arr) {
        for (int num : arr) System.out.print(num + " ");
        System.out.println();
    }
}
```
**Remember:** in a heap stored in an array, the children of index `i` are at
`2i+1` and `2i+2`.

---

## 5. Step 3 — The tree data structures

### 5.1 `src/airlink/tress/AVLTree.java` — the heart of flight storage

An **AVL tree** is a Binary Search Tree that **rebalances itself** so it always
stays short (height ~ log n). That keeps add/search/delete fast: **O(log n)**.

In AirLink the AVL tree stores **flights keyed by flight number**. Each node holds
the key (number) and the `flight` object.

**Four concepts you must understand:**
1. **height** — how tall a node's subtree is (a leaf = 1).
2. **balance factor** = `height(left) − height(right)`. Must stay in {−1, 0, 1}.
3. **rotations** — small re-links that fix imbalance (left & right rotate).
4. The **4 cases** (LL, RR, LR, RL) decide which rotation(s) to apply.

```java
package airlink.tress;

import airlink.model.flight;

public class AVLTree {

    class Node {
        int key;        // flight number (keeps the tree ordered)
        flight value;   // the flight stored here
        int height;
        Node left, right;
        Node(int key, flight value) {
            this.key = key; this.value = value; this.height = 1;
        }
    }

    private Node root;

    private int height(Node node) { return node == null ? 0 : node.height; }

    private int getBalance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private Node rightRotate(Node y) {
        Node x = y.left;
        Node t2 = x.right;
        x.right = y;
        y.left = t2;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        return x;
    }

    private Node leftRotate(Node x) {
        Node y = x.right;
        Node t2 = y.left;
        y.left = x;
        x.right = t2;
        x.height = Math.max(height(x.left), height(x.right)) + 1;
        y.height = Math.max(height(y.left), height(y.right)) + 1;
        return y;
    }

    // ---- INSERT ----
    private Node insert(Node node, int key, flight value) {
        if (node == null) return new Node(key, value);
        if (key < node.key)      node.left = insert(node.left, key, value);
        else if (key > node.key) node.right = insert(node.right, key, value);
        else { node.value = value; return node; }   // same number -> update

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);

        if (balance > 1 && key < node.left.key) return rightRotate(node);          // LL
        if (balance < -1 && key > node.right.key) return leftRotate(node);         // RR
        if (balance > 1 && key > node.left.key) {                                  // LR
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        if (balance < -1 && key < node.right.key) {                               // RL
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    public void insert(int key, flight value) { root = insert(root, key, value); }

    // ---- SEARCH ---- (walk left/right until you find the key)
    public flight search(int key) {
        Node cur = root;
        while (cur != null) {
            if (key == cur.key) return cur.value;
            cur = (key < cur.key) ? cur.left : cur.right;
        }
        return null;
    }

    // ---- DELETE ----
    private Node minValueNode(Node node) {
        Node cur = node;
        while (cur.left != null) cur = cur.left;
        return cur;
    }

    private Node delete(Node node, int key) {
        if (node == null) return null;
        if (key < node.key)      node.left = delete(node.left, key);
        else if (key > node.key) node.right = delete(node.right, key);
        else {
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right; // 0 or 1 child
            } else {
                Node succ = minValueNode(node.right);   // 2 children: use successor
                node.key = succ.key;
                node.value = succ.value;
                node.right = delete(node.right, succ.key);
            }
        }
        if (node == null) return null;

        node.height = 1 + Math.max(height(node.left), height(node.right));
        int balance = getBalance(node);
        if (balance > 1 && getBalance(node.left) >= 0) return rightRotate(node);
        if (balance > 1 && getBalance(node.left) < 0) {
            node.left = leftRotate(node.left); return rightRotate(node);
        }
        if (balance < -1 && getBalance(node.right) <= 0) return leftRotate(node);
        if (balance < -1 && getBalance(node.right) > 0) {
            node.right = rightRotate(node.right); return leftRotate(node);
        }
        return node;
    }

    public boolean delete(int key) {
        if (search(key) == null) return false;
        root = delete(root, key);
        return true;
    }

    // ---- DISPLAY (in-order = sorted by flight number) ----
    public void displayInOrder() {
        if (root == null) { System.out.println("  (no flights)"); return; }
        inorder(root);
    }
    private void inorder(Node node) {
        if (node != null) {
            inorder(node.left);
            System.out.println("  " + node.value);
            inorder(node.right);
        }
    }

    public boolean isEmpty() { return root == null; }
}
```

**Key ideas to explain in a viva:**
- Insert/search/delete each follow **one path** from root to leaf → O(log n).
- After insert/delete you **update height** and **check balance**, applying a
  rotation if `|balance| > 1`.
- **In-order traversal** of a BST always prints keys in **sorted order**.
- Delete with two children uses the **in-order successor** (smallest in the right
  subtree) to replace the node.

### 5.2 `src/airlink/tress/SegmentTree.java` — range sums

**Use:** "how many passengers across flights 2 to 4?" A segment tree answers
range-sum questions and point updates, both in **O(log n)**.

```java
package airlink.tress;

public class SegmentTree {

    private int[] tree;
    private int n;

    public SegmentTree(int[] arr) {
        n = arr.length;
        tree = new int[4 * n];          // safe size for the tree
        build(arr, 1, 0, n - 1);
    }

    private void build(int[] arr, int node, int start, int end) {
        if (start == end) {
            tree[node] = arr[start];                         // leaf = one element
        } else {
            int mid = (start + end) / 2;
            build(arr, 2 * node, start, mid);                // left child
            build(arr, 2 * node + 1, mid + 1, end);          // right child
            tree[node] = tree[2 * node] + tree[2 * node + 1];// parent = sum
        }
    }

    public int query(int left, int right) { return query(1, 0, n - 1, left, right); }

    private int query(int node, int start, int end, int left, int right) {
        if (right < start || end < left) return 0;           // no overlap
        if (left <= start && end <= right) return tree[node]; // fully inside
        int mid = (start + end) / 2;                          // partial overlap
        return query(2 * node, start, mid, left, right)
             + query(2 * node + 1, mid + 1, end, left, right);
    }

    public void update(int index, int value) { update(1, 0, n - 1, index, value); }

    private void update(int node, int start, int end, int index, int value) {
        if (start == end) {
            tree[node] = value;
        } else {
            int mid = (start + end) / 2;
            if (index <= mid) update(2 * node, start, mid, index, value);
            else              update(2 * node + 1, mid + 1, end, index, value);
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }
    }
}
```

### 5.3 `src/airlink/tress/FenwickTree.java` — quick cumulative sums

A **Fenwick Tree (BIT)** is a lighter way to get prefix sums in O(log n). The trick
is `index & (-index)`, which isolates the lowest set bit to jump between ranges.

```java
package airlink.tress;

public class FenwickTree {

    private int[] bit;
    private int n;

    public FenwickTree(int size) {
        n = size;
        bit = new int[n + 1];   // 1-indexed, so size n+1
    }

    public void update(int index, int value) {   // ADD value at index
        index++;                                  // convert to 1-based
        while (index <= n) {
            bit[index] += value;
            index += index & (-index);
        }
    }

    public int prefixSum(int index) {             // sum of [0..index]
        index++;
        int sum = 0;
        while (index > 0) {
            sum += bit[index];
            index -= index & (-index);
        }
        return sum;
    }

    public int rangeSum(int left, int right) {
        if (left == 0) return prefixSum(right);
        return prefixSum(right) - prefixSum(left - 1);
    }
}
```
> **Note the difference:** `SegmentTree.update` **sets** a value; `FenwickTree.update`
> **adds** to it. A classic viva trap.

---

## 6. Step 4 — The graph algorithms

### 6.1 `src/airlink/graph/AirportGraph.java` — routes + BFS/DFS

Stores airports and routes as an **adjacency list**: a `Map` from each airport code
to the list of airports it connects to.

```java
package airlink.graph;

import java.util.*;

public class AirportGraph {

    private Map<String, List<String>> graph;

    public AirportGraph() { graph = new HashMap<>(); }

    public void addRoute(String source, String destination) {
        graph.putIfAbsent(source, new ArrayList<>());
        graph.putIfAbsent(destination, new ArrayList<>());
        graph.get(source).add(destination);        // directed edge
    }

    // BFS = explore level by level using a QUEUE
    public void bfs(String start) {
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            System.out.print(current + " ");
            for (String neighbor : graph.get(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
        System.out.println();
    }

    // DFS = go as deep as possible using RECURSION
    public void dfs(String start) {
        Set<String> visited = new HashSet<>();
        dfsUtil(start, visited);
        System.out.println();
    }

    private void dfsUtil(String node, Set<String> visited) {
        visited.add(node);
        System.out.print(node + " ");
        for (String neighbor : graph.get(node)) {
            if (!visited.contains(neighbor)) dfsUtil(neighbor, visited);
        }
    }
}
```
**Remember:** BFS uses a **queue** (nearest first), DFS uses **recursion/stack**
(deepest first). Both are O(V + E).

### 6.2 `src/airlink/graph/Dijkstra.java` — cheapest route

Finds the shortest distance from one airport to all others when all weights are
**≥ 0**. Uses a **priority queue (min-heap)** to always expand the closest node.

```java
package airlink.graph;

import java.util.*;

public class Dijkstra {

    public static class Edge {
        int destination;
        int weight;
        public Edge(int destination, int weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    public static void shortestPath(List<List<Edge>> graph, int source) {
        int n = graph.size();
        int[] distance = new int[n];
        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[source] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.add(new int[] { source, 0 });

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int node = current[0], dist = current[1];
            if (dist > distance[node]) continue;            // skip stale entry
            for (Edge edge : graph.get(node)) {
                int nd = distance[node] + edge.weight;
                if (nd < distance[edge.destination]) {       // found shorter path
                    distance[edge.destination] = nd;
                    pq.add(new int[] { edge.destination, nd });
                }
            }
        }

        System.out.println("Shortest distances from source:");
        for (int i = 0; i < n; i++)
            System.out.println("Node " + i + " -> " + distance[i]);
    }
}
```
> `Edge` and its constructor are **public** so that code in another package
> (`main`) can build the graph.

### 6.3 `src/airlink/graph/BellmanFord.java` — routes with discounts (negatives)

Like Dijkstra but works with **negative** weights and can detect negative cycles.
It **relaxes every edge V−1 times**.

```java
package airlink.graph;

import java.util.*;

public class BellmanFord {

    public static class Edge {
        int source, destination, weight;
        public Edge(int source, int destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    public static void shortestPath(List<Edge> edges, int vertices, int source) {
        int[] distance = new int[vertices];
        Arrays.fill(distance, Integer.MAX_VALUE);
        distance[source] = 0;

        for (int i = 1; i < vertices; i++) {                 // V-1 passes
            for (Edge e : edges) {
                if (distance[e.source] != Integer.MAX_VALUE &&
                    distance[e.source] + e.weight < distance[e.destination]) {
                    distance[e.destination] = distance[e.source] + e.weight;
                }
            }
        }
        for (Edge e : edges) {                               // one more pass
            if (distance[e.source] != Integer.MAX_VALUE &&
                distance[e.source] + e.weight < distance[e.destination]) {
                System.out.println("Negative weight cycle detected!");
                return;
            }
        }

        System.out.println("Bellman-Ford Shortest Distances:");
        for (int i = 0; i < vertices; i++)
            System.out.println("Node " + i + " -> " + distance[i]);
    }
}
```

### 6.4 `src/airlink/graph/FloydWarshall.java` — distance table (all pairs)

Computes the shortest distance between **every pair** of airports using a triple
loop. O(V³).

```java
package airlink.graph;

public class FloydWarshall {

    private static final int INF = 99999;   // "no path"

    public static void shortestPaths(int[][] graph) {
        int v = graph.length;
        int[][] dist = new int[v][v];
        for (int i = 0; i < v; i++)
            for (int j = 0; j < v; j++)
                dist[i][j] = graph[i][j];

        for (int k = 0; k < v; k++)                 // intermediate airport
            for (int i = 0; i < v; i++)             // from
                for (int j = 0; j < v; j++)         // to
                    if (dist[i][k] != INF && dist[k][j] != INF &&
                        dist[i][k] + dist[k][j] < dist[i][j])
                        dist[i][j] = dist[i][k] + dist[k][j];

        System.out.println("All-Pairs Shortest Path Matrix:");
        for (int i = 0; i < v; i++) {
            for (int j = 0; j < v; j++)
                System.out.print((dist[i][j] == INF ? "INF" : dist[i][j]) + " ");
            System.out.println();
        }
    }
}
```

### 6.5 `src/airlink/graph/mst.java` — minimum network (Kruskal + Union–Find)

Builds the cheapest set of routes that connects every airport with no cycles.
**Kruskal's algorithm**: sort edges by weight, keep adding the cheapest edge that
doesn't form a cycle. Cycles are detected with **Union–Find**.

```java
package airlink.graph;

import java.util.*;

public class mst {

    public static class Edge {
        int source, destination, weight;
        public Edge(int source, int destination, int weight) {
            this.source = source;
            this.destination = destination;
            this.weight = weight;
        }
    }

    // Union-Find: find the "leader" of a set, with path compression
    private static int find(int[] parent, int node) {
        if (parent[node] != node) parent[node] = find(parent, parent[node]);
        return parent[node];
    }
    private static void union(int[] parent, int a, int b) {
        parent[find(parent, a)] = find(parent, b);
    }

    public static void minimumSpanningTree(int vertices, List<Edge> edges) {
        edges.sort(Comparator.comparingInt(e -> e.weight));     // step 1: sort

        int[] parent = new int[vertices];                       // step 2: each its own set
        for (int i = 0; i < vertices; i++) parent[i] = i;

        int totalCost = 0, edgesUsed = 0;
        System.out.println("Minimum Spanning Tree edges:");

        for (Edge edge : edges) {                               // step 3: greedily add
            int rs = find(parent, edge.source);
            int rd = find(parent, edge.destination);
            if (rs != rd) {                                     // different sets -> no cycle
                union(parent, rs, rd);
                totalCost += edge.weight;
                edgesUsed++;
                System.out.println(edge.source + " - " + edge.destination
                        + "  (weight " + edge.weight + ")");
            }
            if (edgesUsed == vertices - 1) break;               // MST has V-1 edges
        }
        System.out.println("Total MST cost: " + totalCost);
    }
}
```
**Why Union–Find?** If both ends of an edge already share the same leader, adding
that edge would make a cycle, so we skip it. `find` with **path compression** makes
this almost O(1).

---

## 7. Step 5 — The SQLite database layer

So far everything lives in memory and is lost when the program ends. SQLite fixes
that — it stores data in a single file (`airlink.db`).

### 7.1 Download the SQLite JDBC driver
You need one jar. Put it in the `lib/` folder.

**Option A — PowerShell (one command):**
```powershell
Invoke-WebRequest `
  -Uri "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar" `
  -OutFile "lib\sqlite-jdbc-3.36.0.3.jar"
```
**Option B — manual:** open that URL in a browser, save the file into `lib/`.

> We use version **3.36.0.3** because it's a single self-contained jar (no extra
> dependencies) — easiest for a student project.

### 7.2 Add the jar to your project
- **Eclipse:** right-click project → **Build Path → Configure Build Path →
  Libraries → Add JARs** → pick `lib/sqlite-jdbc-3.36.0.3.jar`.
- **Command line:** include it in `-cp` (shown in Step 7).

> If your project has a `module-info.java`, **delete it**. Mixing an external jar
> with the module system is fussy; deleting it makes everything a simple classpath
> project. (Our project has no `module-info.java`.)

### 7.3 `src/airlink/db/Database.java`
This class opens the DB, creates the tables, and saves/loads records. It uses
**JDBC**: `Connection`, `Statement`, `PreparedStatement`, `ResultSet`.

```java
package airlink.db;

import airlink.model.flight;
import airlink.model.Passenger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class Database {

    private static final String URL = "jdbc:sqlite:airlink.db";  // the DB file
    private static Connection connection;

    // open the connection + create tables if missing
    public static void init() {
        try {
            connection = DriverManager.getConnection(URL);
            try (Statement st = connection.createStatement()) {
                st.execute("CREATE TABLE IF NOT EXISTS flights ("
                        + "number INTEGER PRIMARY KEY, source TEXT,"
                        + "destination TEXT, departure INTEGER)");
                st.execute("CREATE TABLE IF NOT EXISTS passengers ("
                        + "id INTEGER PRIMARY KEY, name TEXT, flight_number TEXT)");
                st.execute("CREATE TABLE IF NOT EXISTS routes ("
                        + "source TEXT, destination TEXT, distance INTEGER,"
                        + "PRIMARY KEY (source, destination))");
            }
        } catch (SQLException e) {
            System.out.println("Database error (init): " + e.getMessage());
        }
    }

    public static void close() {
        try { if (connection != null) connection.close(); } catch (SQLException e) {}
    }

    // ----- FLIGHTS -----
    public static void saveFlight(flight f) {
        String sql = "INSERT OR REPLACE INTO flights(number, source, destination, departure) VALUES(?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, f.getFlightId());
            ps.setString(2, f.getSource());
            ps.setString(3, f.getDestination());
            ps.setInt(4, f.getDepartureTime());
            ps.executeUpdate();
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
    }

    public static void deleteFlight(int number) {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM flights WHERE number = ?")) {
            ps.setInt(1, number);
            ps.executeUpdate();
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
    }

    public static List<flight> loadFlights() {
        List<flight> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT number, source, destination, departure FROM flights")) {
            while (rs.next())
                list.add(new flight(rs.getInt("number"), rs.getString("source"),
                        rs.getString("destination"), rs.getInt("departure")));
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
        return list;
    }

    // ----- PASSENGERS -----
    public static void savePassenger(Passenger p) {
        String sql = "INSERT OR REPLACE INTO passengers(id, name, flight_number) VALUES(?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, p.getPassengerId());
            ps.setString(2, p.getName());
            ps.setString(3, p.getFlightNumber());
            ps.executeUpdate();
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
    }

    public static List<Passenger> loadPassengers() {
        List<Passenger> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT id, name, flight_number FROM passengers")) {
            while (rs.next())
                list.add(new Passenger(rs.getInt("id"), rs.getString("name"),
                        rs.getString("flight_number")));
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
        return list;
    }

    // ----- ROUTES -----
    public static void saveRoute(String source, String destination, int distance) {
        String sql = "INSERT OR REPLACE INTO routes(source, destination, distance) VALUES(?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, source);
            ps.setString(2, destination);
            ps.setInt(3, distance);
            ps.executeUpdate();
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
    }

    public static List<String[]> loadRoutes() {   // each row = {source, dest, distance}
        List<String[]> list = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT source, destination, distance FROM routes")) {
            while (rs.next())
                list.add(new String[]{ rs.getString("source"), rs.getString("destination"),
                        String.valueOf(rs.getInt("distance")) });
        } catch (SQLException e) { System.out.println("DB error: " + e.getMessage()); }
        return list;
    }
}
```

**JDBC concepts to know:**
- `DriverManager.getConnection("jdbc:sqlite:airlink.db")` opens (or creates) the file.
- `Statement` runs fixed SQL; `PreparedStatement` runs SQL with `?` placeholders
  you fill in with `setInt`/`setString` (safer — prevents SQL injection).
- `executeUpdate()` for INSERT/DELETE; `executeQuery()` returns a `ResultSet` you
  loop over with `rs.next()`.
- `INSERT OR REPLACE` is a SQLite feature: insert, or overwrite if the key exists.
- `try (... )` is **try-with-resources** — it auto-closes the statement.

---

## 8. Step 6 — The main menu

This is the program the user actually runs. It keeps the data in memory (AVL tree,
routes list, passenger list), shows a **menu of actions**, reads keyboard input
with `Scanner`, and **saves every change to the database**.

> The full `main.java` is long. Below is its **skeleton + the important parts**.
> The complete file is in your project at `src/airlink/main.java` — read it
> alongside this explanation.

### 8.1 The skeleton
```java
package airlink;

import airlink.tress.AVLTree;
import airlink.tress.SegmentTree;
import airlink.graph.*;
import airlink.sorting.MergeSort;
import airlink.model.Passenger;
import airlink.model.flight;
import airlink.db.Database;
import java.util.*;

public class main {

    static Scanner sc = new Scanner(System.in);

    // session data (in memory while the program runs)
    static AVLTree flights = new AVLTree();
    static List<String> airports = new ArrayList<>();   // airport code per index
    static List<int[]> routes = new ArrayList<>();       // {fromId, toId, distance}
    static List<Passenger> passengers = new ArrayList<>();

    public static void main(String[] args) {
        Database.init();          // 1. connect to SQLite
        loadFromDatabase();       // 2. pull saved data into memory

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1: addFlight(); break;
                case 2: searchFlight(); break;
                // ... cases 3–13 ...
                case 0: running = false; break;
                default: System.out.println("Invalid choice.");
            }
        }
        Database.close();         // 3. close on exit
        sc.close();
    }
}
```

### 8.2 The two patterns that make it work

**Pattern 1 — bulletproof input.** Always read a whole line, then parse. This
never crashes on bad input:
```java
static int readInt(String prompt) {
    while (true) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        try { return Integer.parseInt(line); }
        catch (NumberFormatException e) { System.out.println("  Enter a valid number."); }
    }
}
static String readLine(String prompt) {
    System.out.print(prompt);
    return sc.nextLine().trim();
}
```

**Pattern 2 — write-through.** Every time you change memory, also save to the DB:
```java
static void addFlight() {
    int id = readInt("Flight number: ");
    String src = readLine("Source airport: ");
    String dst = readLine("Destination airport: ");
    int dep = readInt("Departure time: ");
    flight f = new flight(id, src, dst, dep);
    flights.insert(id, f);     // update the AVL tree (memory)
    Database.saveFlight(f);    // update SQLite (disk)
    System.out.println("Flight " + id + " added.");
}
```

**And at startup — read-through** (load DB into memory):
```java
static void loadFromDatabase() {
    for (flight f : Database.loadFlights())
        flights.insert(f.getFlightId(), f);
    for (String[] r : Database.loadRoutes())
        addRouteToMemory(r[0], r[1], Integer.parseInt(r[2]));
    passengers.addAll(Database.loadPassengers());
}
```

### 8.3 Connecting airport names to the integer algorithms
The shortest-path algorithms use **integer node indices**, but users type airport
**codes**. Bridge them with a list where the index *is* the node number:
```java
static int airportId(String name) {            // returns index, creating if new
    int id = existingAirportId(name);
    if (id >= 0) return id;
    airports.add(name);
    return airports.size() - 1;
}
static int existingAirportId(String name) {
    for (int i = 0; i < airports.size(); i++)
        if (airports.get(i).equalsIgnoreCase(name)) return i;
    return -1;
}
static void addRouteToMemory(String from, String to, int dist) {
    int u = airportId(from), v = airportId(to);
    routes.add(new int[]{u, v, dist});         // both directions (routes work 2 ways)
    routes.add(new int[]{v, u, dist});
}
```
Then "cheapest route" builds a Dijkstra graph from `routes` and prints a legend so
the user can read the numbers:
```java
static void cheapestRoute() {
    // print "Airports: 0=HYD, 1=DEL, ..."
    int n = airports.size();
    List<List<Dijkstra.Edge>> g = new ArrayList<>();
    for (int i = 0; i < n; i++) g.add(new ArrayList<>());
    for (int[] e : routes) g.get(e[0]).add(new Dijkstra.Edge(e[1], e[2]));
    Dijkstra.shortestPath(g, /* source index */ 0);
}
```

> The other menu actions follow the same shape: read input → call the right data
> structure/algorithm → (if it changed data) save to the DB. Use the complete
> `main.java` in your project as the reference implementation.

---

## 9. Step 7 — Compile & run

### Command line (Windows PowerShell)
From inside the `AirLink` folder:
```powershell
# compile every .java file, with the SQLite jar on the classpath
javac -cp "lib\sqlite-jdbc-3.36.0.3.jar" -d bin (Get-ChildItem -Recurse src -Filter *.java).FullName

# run (note: bin AND the jar are both on the classpath, separated by ;)
java --enable-native-access=ALL-UNNAMED -cp "bin;lib\sqlite-jdbc-3.36.0.3.jar" airlink.main
```
- On **macOS/Linux** the classpath separator is `:` not `;`, and use
  `$(find src -name "*.java")`.
- `--enable-native-access=ALL-UNNAMED` just hides a harmless SQLite warning on
  Java 22+. You can leave it off.

### Make a one-click script — `run.ps1`
```powershell
$ErrorActionPreference = "Stop"
$proj = $PSScriptRoot
$lib  = "$proj\lib\sqlite-jdbc-3.36.0.3.jar"
Write-Host "Compiling..." -ForegroundColor Cyan
$sources = (Get-ChildItem -Path "$proj\src" -Recurse -Filter *.java).FullName
if (Test-Path "$proj\bin") { Remove-Item -Recurse -Force "$proj\bin" }
New-Item -ItemType Directory -Force -Path "$proj\bin" | Out-Null
& javac -cp "$lib" -d "$proj\bin" $sources
Write-Host "Running...`n" -ForegroundColor Cyan
& java --enable-native-access=ALL-UNNAMED -cp "$proj\bin;$lib" airlink.main
```
Then just run `.\run.ps1`.

### Eclipse
1. Make sure the jar is on the Build Path (Step 7.2).
2. Right-click `main.java` → **Run As → Java Application**.

---

## 10. Step 8 — Test everything

Run the program and try this sequence:
1. **Add a flight** (e.g. number 101, HYD→DEL, 600). Add two more.
2. **Search** for one, **delete** one, **display all** — confirm it's sorted by number.
3. **Add routes:** HYD-DEL 10, DEL-MUM 10, HYD-MUM 30, MUM-BLR 20.
4. **Cheapest route from HYD** → expect `0, 10, 20, 40`.
5. **Distance table**, **minimum network** (cost 40), **reachable from HYD**.
6. **Book** two passengers, **display** (sorted by ID).
7. **Exit**, then **run again** → it should print *"Loaded from database: …"* and
   your flights/routes/passengers are still there. ✅ persistence works!

---

## 11. Common errors & fixes

| Error | Cause | Fix |
|-------|-------|-----|
| `error: class X is public, should be declared in a file named X.java` | filename ≠ class name | rename file to match the class exactly |
| `package airlink.model does not exist` | wrong folder / package line | folder path must match the `package` line |
| `ClassNotFoundException: org.sqlite.JDBC` or `No suitable driver` | jar not on classpath | add the jar to `-cp` / Build Path |
| `Edge is not public in Dijkstra` | nested class not public | make `Edge` and its constructor `public` |
| `NoSuchElementException: No line found` | reading past end of input | only happens with piped input; type input normally |
| `NullPointerException` in `bfs` | start airport not in graph | add a route using it first (the menu guards this) |
| SQLite `WARNING: restricted method...` | Java 22+ native check | harmless; add `--enable-native-access=ALL-UNNAMED` |

**Golden rule:** compile after every file or two. Fixing one error at a time is
much easier than fixing fifty.

---

## 12. How to extend it

Once it works, easy upgrades that score well:
- **AVL search by route**, or sort flights by departure time.
- **Delete a passenger / route** (add a DB delete + remove from memory).
- A **Prim's MST** alongside Kruskal's, for comparison.
- Store **airport details** (`Airport` objects) in the DB too.
- A **login screen** or simple **fare calculation**.

---

## 13. Build order recap

```
1. model/   Airport, Passenger, flight           (data holders)
2. sorting/ MergeSort, QuickSort, HeapSort        (standalone utilities)
3. tress/   AVLTree, SegmentTree, FenwickTree     (tree structures)
4. graph/   AirportGraph, Dijkstra, BellmanFord,
            FloydWarshall, mst                    (graph algorithms)
5. lib/     download sqlite-jdbc jar
   db/      Database.java                         (persistence)
6. main.java                                      (menu that ties it together)
7. compile + run (run.ps1)
8. test, including quit-and-reopen for persistence
```

Build bottom-up: each layer only depends on the ones above it, so you can compile
and test as you go. By the time you reach `main.java`, every piece it needs already
works.

---

*You now have a complete airline management system: classic data structures and
algorithms as the engine, a clean action-based menu as the interface, and SQLite
for persistence. Build it once by hand and you'll understand every line.*
