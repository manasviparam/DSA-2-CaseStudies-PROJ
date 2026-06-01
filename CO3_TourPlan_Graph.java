// CO3 – TourPlan: Graph-Based Route Optimization (BFS, DFS, Prim's MST)
// Compile:  javac CO3_TourPlan_Graph.java
// Run:      java CO3_TourPlan_Graph

import java.util.*;

public class CO3_TourPlan_Graph {

    static final int V = 8; // 8 tourist destinations

    static String[] cities = {
        "Hyderabad", "Vijayawada", "Chennai", "Bengaluru",
        "Mumbai", "Pune", "Goa", "Mysuru"
    };

    // Adjacency list: each entry = {neighborIndex, travelCost}
    static List<int[]>[] adj;

    @SuppressWarnings("unchecked")
    static void buildGraph() {
        adj = new ArrayList[V];
        for (int i = 0; i < V; i++) adj[i] = new ArrayList<>();

        // addEdge(u, v, cost in ₹hundreds)
        addEdge(0, 1, 275);  // Hyderabad – Vijayawada
        addEdge(0, 4, 720);  // Hyderabad – Mumbai
        addEdge(1, 2, 350);  // Vijayawada – Chennai
        addEdge(1, 3, 560);  // Vijayawada – Bengaluru
        addEdge(2, 3, 340);  // Chennai – Bengaluru
        addEdge(2, 7, 150);  // Chennai – Mysuru
        addEdge(3, 5, 165);  // Bengaluru – Pune
        addEdge(3, 7, 130);  // Bengaluru – Mysuru
        addEdge(4, 5, 150);  // Mumbai – Pune
        addEdge(5, 6, 470);  // Pune – Goa
        addEdge(6, 3, 550);  // Goa – Bengaluru
    }

    static void addEdge(int u, int v, int w) {
        adj[u].add(new int[]{v, w});
        adj[v].add(new int[]{u, w});
    }

    // ─── BFS ──────────────────────────────────────────────────────────────────
    static void bfs(int src) {
        boolean[] visited = new boolean[V];
        Queue<Integer> queue = new LinkedList<>();
        visited[src] = true;
        queue.add(src);

        System.out.println("BFS Traversal from " + cities[src] + ":");
        List<String> order = new ArrayList<>();

        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(cities[u]);
            for (int[] edge : adj[u]) {
                int nbr = edge[0];
                if (!visited[nbr]) {
                    visited[nbr] = true;
                    queue.add(nbr);
                }
            }
        }
        System.out.println("  " + String.join(" → ", order));
    }

    // ─── DFS ──────────────────────────────────────────────────────────────────
    static boolean[] dfsVisited;
    static List<String> dfsOrder;

    static void dfsHelper(int u) {
        dfsVisited[u] = true;
        dfsOrder.add(cities[u]);
        for (int[] edge : adj[u]) {
            if (!dfsVisited[edge[0]]) dfsHelper(edge[0]);
        }
    }

    static void dfs(int src) {
        dfsVisited = new boolean[V];
        dfsOrder   = new ArrayList<>();
        dfsHelper(src);
        System.out.println("DFS Traversal from " + cities[src] + ":");
        System.out.println("  " + String.join(" → ", dfsOrder));
    }

    // ─── Prim's MST ───────────────────────────────────────────────────────────
    static void primsMST() {
        int[] parent = new int[V];
        int[] key    = new int[V];
        boolean[] inMST = new boolean[V];

        Arrays.fill(key, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        key[0] = 0;

        // Min-heap: {cost, vertex}
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.add(new int[]{0, 0});

        while (!pq.isEmpty()) {
            int u = pq.poll()[1];
            if (inMST[u]) continue;
            inMST[u] = true;

            for (int[] edge : adj[u]) {
                int v = edge[0], w = edge[1];
                if (!inMST[v] && w < key[v]) {
                    key[v] = w;
                    parent[v] = u;
                    pq.add(new int[]{w, v});
                }
            }
        }

        System.out.println("Prim's MST – Minimum Spanning Tree (Optimal Tourism Circuit):");
        System.out.printf("  %-20s %-20s %s%n", "From", "To", "Cost (₹)");
        System.out.println("  " + "─".repeat(50));
        int total = 0;
        for (int v = 1; v < V; v++) {
            System.out.printf("  %-20s %-20s ₹%d%n",
                    cities[parent[v]], cities[v], key[v]);
            total += key[v];
        }
        System.out.println("  " + "─".repeat(50));
        System.out.println("  Total Minimum Travel Cost: ₹" + total);
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== TourPlan – Graph Route Optimization (CO3) ===\n");

        buildGraph();

        System.out.println("Graph – Tourist Destinations & Routes:");
        System.out.println("  Vertices (destinations): " + Arrays.toString(cities));
        System.out.println("  Edges (travel routes with cost ₹):");
        for (int u = 0; u < V; u++) {
            for (int[] edge : adj[u]) {
                if (u < edge[0])
                    System.out.printf("    %s ──(₹%d)── %s%n", cities[u], edge[1], cities[edge[0]]);
            }
        }
        System.out.println();

        // BFS
        bfs(0);
        System.out.println();

        // DFS
        dfs(0);
        System.out.println();

        // Prim's MST
        primsMST();
        System.out.println();

        System.out.println("Time Complexity:");
        System.out.println("  BFS / DFS                : O(V + E)");
        System.out.println("  Prim's MST (PQ + adj list): O(E log V)");
        System.out.println("\nConclusion: MST gives the cheapest circuit connecting all tourist destinations.");
    }
}
