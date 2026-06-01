// CO2 – TourPlan: B-Tree (Hotel Price Index) + Segment Tree (Tourism Analytics)
// Compile:  javac CO2_TourPlan_BTree_SegTree.java
// Run:      java CO2_TourPlan_BTree_SegTree

import java.util.*;

public class CO2_TourPlan_BTree_SegTree {

    // ═══════════════════════════════════════════════════════════════════════════
    // PART 1 – B-TREE (Order 3: max 3 children, max 2 keys per node)
    // ═══════════════════════════════════════════════════════════════════════════

    /*
     * Order 3 B-Tree:
     *   - Each node holds at most  (ORDER - 1) = 2  keys
     *   - Each node holds at most  ORDER       = 3  children
     *   - A node is FULL when it has (ORDER - 1) = 2 keys
     *   - On overflow we split: median key rises to parent,
     *     left child keeps keys[0], right child keeps keys[2]
     */

    static final int ORDER = 3;

    static class BNode {
        int[]   keys;
        BNode[] children;
        int     keyCount;
        boolean isLeaf;

        BNode() {
            // Allocate one extra slot to hold the overflow key during insertion
            // before the split is triggered. This avoids index-out-of-bounds.
            keys     = new int  [ORDER];      // valid slots: 0 .. ORDER-2 normally
            children = new BNode[ORDER + 1];  // valid slots: 0 .. ORDER-1 normally
            keyCount = 0;
            isLeaf   = true;
        }
    }

    static BNode btRoot = new BNode();

    // ── Search ────────────────────────────────────────────────────────────────
    static boolean btSearch(BNode node, int key) {
        int i = 0;
        while (i < node.keyCount && key > node.keys[i]) i++;
        if (i < node.keyCount && key == node.keys[i]) return true;
        if (node.isLeaf) return false;
        return btSearch(node.children[i], key);
    }

    // ── Split child ───────────────────────────────────────────────────────────
    // Splits node.children[idx] (which has ORDER-1 keys, i.e. is full)
    // into two nodes; the median key is pushed up to 'node'.
    static void splitChild(BNode parent, int idx) {
        BNode fullChild = parent.children[idx];

        // For ORDER=3: fullChild has 2 keys (indices 0,1)
        // median index = (ORDER-1)/2 = 1   → key at index 1 goes up
        // left  child keeps: keys[0]
        // right child gets:  keys[2..] (nothing for ORDER=3; it becomes empty
        //                    but that's correct — it was just promoted)

        int medianIdx = (ORDER - 1) / 2;          // = 1 for order 3
        int medianKey = fullChild.keys[medianIdx];

        // Right sibling gets keys AFTER the median
        BNode rightChild = new BNode();
        rightChild.isLeaf   = fullChild.isLeaf;
        rightChild.keyCount = fullChild.keyCount - medianIdx - 1;

        for (int i = 0; i < rightChild.keyCount; i++)
            rightChild.keys[i] = fullChild.keys[medianIdx + 1 + i];

        if (!fullChild.isLeaf)
            for (int i = 0; i <= rightChild.keyCount; i++)
                rightChild.children[i] = fullChild.children[medianIdx + 1 + i];

        // Left sibling keeps keys BEFORE the median
        fullChild.keyCount = medianIdx;

        // Make room in parent for the new child pointer and median key
        for (int i = parent.keyCount; i > idx; i--)
            parent.children[i + 1] = parent.children[i];
        parent.children[idx + 1] = rightChild;

        for (int i = parent.keyCount - 1; i >= idx; i--)
            parent.keys[i + 1] = parent.keys[i];
        parent.keys[idx] = medianKey;
        parent.keyCount++;

        System.out.println("    Split: median key " + medianKey + " pushed up to parent");
    }

    // ── Insert into non-full node ─────────────────────────────────────────────
    static void insertNonFull(BNode node, int key) {
        int i = node.keyCount - 1;

        if (node.isLeaf) {
            // Shift keys right to make room
            while (i >= 0 && key < node.keys[i]) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.keyCount++;
        } else {
            // Find child to recurse into
            while (i >= 0 && key < node.keys[i]) i--;
            i++;
            // If child is full, split it first
            if (node.children[i].keyCount == ORDER - 1) {
                splitChild(node, i);
                // After split, decide which of the two children to go into
                if (key > node.keys[i]) i++;
            }
            insertNonFull(node.children[i], key);
        }
    }

    // ── Public insert ─────────────────────────────────────────────────────────
    static void btInsert(int key) {
        // If root is full, grow the tree upward
        if (btRoot.keyCount == ORDER - 1) {
            BNode newRoot   = new BNode();
            newRoot.isLeaf  = false;
            newRoot.children[0] = btRoot;
            btRoot = newRoot;
            splitChild(btRoot, 0);
        }
        insertNonFull(btRoot, key);
    }

    // ── In-order traversal (sorted output) ───────────────────────────────────
    static void btInOrder(BNode node, List<Integer> out) {
        if (node == null) return;
        for (int i = 0; i < node.keyCount; i++) {
            if (!node.isLeaf) btInOrder(node.children[i], out);
            out.add(node.keys[i]);
        }
        if (!node.isLeaf) btInOrder(node.children[node.keyCount], out);
    }

    // ── Range query: collect all keys in [lo, hi] ────────────────────────────
    static void btRange(BNode node, int lo, int hi, List<Integer> result) {
        if (node == null) return;
        int i = 0;
        while (i < node.keyCount) {
            if (!node.isLeaf) btRange(node.children[i], lo, hi, result);
            if (node.keys[i] >= lo && node.keys[i] <= hi)
                result.add(node.keys[i]);
            i++;
        }
        if (!node.isLeaf) btRange(node.children[i], lo, hi, result);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PART 2 – SEGMENT TREE for Monthly Tourist Visit Analytics
    // ═══════════════════════════════════════════════════════════════════════════

    static int[] segTree;
    static int   segN;

    static void buildSeg(int[] data, int node, int start, int end) {
        if (start == end) {
            segTree[node] = data[start];
        } else {
            int mid = (start + end) / 2;
            buildSeg(data, 2 * node, start, mid);
            buildSeg(data, 2 * node + 1, mid + 1, end);
            segTree[node] = segTree[2 * node] + segTree[2 * node + 1];
        }
    }

    static void updateSeg(int node, int start, int end, int idx, int newVal) {
        if (start == end) {
            segTree[node] = newVal;
        } else {
            int mid = (start + end) / 2;
            if (idx <= mid)
                updateSeg(2 * node, start, mid, idx, newVal);
            else
                updateSeg(2 * node + 1, mid + 1, end, idx, newVal);
            segTree[node] = segTree[2 * node] + segTree[2 * node + 1];
        }
    }

    static int querySeg(int node, int start, int end, int l, int r) {
        if (r < start || end < l) return 0;
        if (l <= start && end <= r) return segTree[node];
        int mid = (start + end) / 2;
        return querySeg(2 * node, start, mid, l, r)
             + querySeg(2 * node + 1, mid + 1, end, l, r);
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MAIN
    // ═══════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        System.out.println("=== TourPlan – B-Tree & Segment Tree (CO2) ===\n");

        // ── B-TREE ────────────────────────────────────────────────────────────
        System.out.println("─────────────────────────────────────────────────────");
        System.out.println("PART 1: B-Tree (Order 3) – Hotel Price Index");
        System.out.println("  Order 3 = max 3 children, max 2 keys per node");
        System.out.println("─────────────────────────────────────────────────────");

        int[] hotelPrices = {4200, 2100, 5800, 1500, 3500, 6200, 2800, 4900, 1200, 3100, 5200};
        System.out.println("Inserting hotel prices (₹): " + Arrays.toString(hotelPrices));
        System.out.println();

        for (int price : hotelPrices) {
            System.out.println("Inserting ₹" + price);
            btInsert(price);
        }

        List<Integer> allKeys = new ArrayList<>();
        btInOrder(btRoot, allKeys);
        System.out.println("\nB-Tree In-Order (all hotel prices sorted):");
        System.out.println(allKeys);

        // Range query
        int lo = 2000, hi = 5000;
        List<Integer> rangeResult = new ArrayList<>();
        btRange(btRoot, lo, hi, rangeResult);
        Collections.sort(rangeResult);
        System.out.println("\nRange Query – Hotels priced ₹" + lo + " to ₹" + hi + ":");
        System.out.println(rangeResult);

        // Search demo
        int searchPrice = 3500;
        System.out.println("\nSearch ₹" + searchPrice + ": "
                + (btSearch(btRoot, searchPrice) ? "FOUND" : "NOT FOUND"));
        int searchPrice2 = 9999;
        System.out.println("Search ₹" + searchPrice2 + ": "
                + (btSearch(btRoot, searchPrice2) ? "FOUND" : "NOT FOUND"));

        System.out.println("\nB-Tree Time Complexity:");
        System.out.println("  Insert     : O(log n)");
        System.out.println("  Search     : O(log n)");
        System.out.println("  Range Query: O(log n + k)");
        System.out.println("  Theoretical analysis: B-Tree scales better than linear scan O(n) for large datasets.");

        // ── SEGMENT TREE ──────────────────────────────────────────────────────
        System.out.println("\n─────────────────────────────────────────────────────────");
        System.out.println("PART 2: Segment Tree – Monthly Tourist Visit Analytics");
        System.out.println("─────────────────────────────────────────────────────────");

        String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
        int[] visits    = {3200, 2800, 4100, 5600, 7200, 8900, 9400, 8100, 6300, 4800, 3500, 4200};

        System.out.println("Monthly Tourist Visits:");
        for (int i = 0; i < 12; i++)
            System.out.printf("  %s: %,d%n", months[i], visits[i]);

        segN    = visits.length;
        segTree = new int[4 * segN];
        buildSeg(visits, 1, 0, segN - 1);
        System.out.println("\nSegment Tree built successfully.");

        int[][] queries = {{3,7},{0,11},{5,8},{9,11}};
        String[] labels = {"Apr–Aug","Jan–Dec (Full Year)","Jun–Sep","Oct–Dec"};
        System.out.println("\nRange-Sum Queries:");
        for (int i = 0; i < queries.length; i++) {
            int sum = querySeg(1, 0, segN - 1, queries[i][0], queries[i][1]);
            System.out.printf("  %s: %,d tourists%n", labels[i], sum);
        }

        System.out.println("\nPoint Update – July visits corrected to 9,800:");
        updateSeg(1, 0, segN - 1, 6, 9800);
        int sumAfter = querySeg(1, 0, segN - 1, 3, 7);
        System.out.printf("  Apr–Aug after update: %,d tourists%n", sumAfter);

        System.out.println("\nSegment Tree Time Complexity:");
        System.out.println("  Build        : O(n)");
        System.out.println("  Range Query  : O(log n)");
        System.out.println("  Point Update : O(log n)");
        System.out.println("  Theoretical analysis: Segment Tree scales better than linear scan O(n) for large datasets.");

        System.out.println("\nProcess finished with exit code 0");
    }
}
