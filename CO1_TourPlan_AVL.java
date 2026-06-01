// CO1 – TourPlan: AVL Tree-Based Destination Booking Index
// Compile:  javac CO1_TourPlan_AVL.java
// Run:      java CO1_TourPlan_AVL

import java.util.*;

public class CO1_TourPlan_AVL {

    // ─── Node ────────────────────────────────────────────────────────────────
    static class Node {
        int destinationId;
        int height;
        Node left, right;

        Node(int id) {
            destinationId = id;
            height = 1;
        }
    }

    // ─── AVL Utilities ────────────────────────────────────────────────────────
    static int height(Node n) {
        return n == null ? 0 : n.height;
    }

    static int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    static void updateHeight(Node n) {
        if (n != null)
            n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    // LL Rotation (Right Rotate)
    static Node rotateRight(Node y) {
        Node x  = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left  = T2;
        updateHeight(y);
        updateHeight(x);
        System.out.println("    LL Rotation at pivot " + y.destinationId);
        System.out.println("    Balances after: " + y.destinationId + "(bf=" + balanceFactor(y) + "), "
                                                   + x.destinationId + "(bf=" + balanceFactor(x) + ")");
        return x;
    }

    // RR Rotation (Left Rotate)
    static Node rotateLeft(Node x) {
        Node y  = x.right;
        Node T2 = y.left;
        y.left  = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        System.out.println("    RR Rotation at pivot " + x.destinationId);
        System.out.println("    Balances after: " + x.destinationId + "(bf=" + balanceFactor(x) + "), "
                                                   + y.destinationId + "(bf=" + balanceFactor(y) + ")");
        return y;
    }

    // ─── Insert ───────────────────────────────────────────────────────────────
    static Node insert(Node node, int id) {
        if (node == null) return new Node(id);

        if (id < node.destinationId)
            node.left  = insert(node.left,  id);
        else if (id > node.destinationId)
            node.right = insert(node.right, id);
        else
            return node; // duplicate – ignore

        updateHeight(node);
        int bf = balanceFactor(node);

        // LL
        if (bf > 1 && id < node.left.destinationId)
            return rotateRight(node);
        // RR
        if (bf < -1 && id > node.right.destinationId)
            return rotateLeft(node);
        // LR
        if (bf > 1 && id > node.left.destinationId) {
            System.out.println("    LR Rotation at pivot " + node.destinationId);
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // RL
        if (bf < -1 && id < node.right.destinationId) {
            System.out.println("    RL Rotation at pivot " + node.destinationId);
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // ─── Search ───────────────────────────────────────────────────────────────
    static boolean search(Node node, int id) {
        if (node == null) return false;
        if (id == node.destinationId) return true;
        if (id < node.destinationId)  return search(node.left,  id);
        return search(node.right, id);
    }

    // ─── Delete ───────────────────────────────────────────────────────────────
    static Node minValueNode(Node node) {
        while (node.left != null) node = node.left;
        return node;
    }

    static Node delete(Node node, int id) {
        if (node == null) return null;

        if (id < node.destinationId)
            node.left  = delete(node.left,  id);
        else if (id > node.destinationId)
            node.right = delete(node.right, id);
        else {
            // Node found
            if (node.left == null || node.right == null) {
                node = (node.left != null) ? node.left : node.right;
            } else {
                Node successor = minValueNode(node.right);
                node.destinationId = successor.destinationId;
                node.right = delete(node.right, successor.destinationId);
            }
        }
        if (node == null) return null;

        updateHeight(node);
        int bf = balanceFactor(node);

        // LL
        if (bf > 1 && balanceFactor(node.left) >= 0)
            return rotateRight(node);
        // LR
        if (bf > 1 && balanceFactor(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // RR
        if (bf < -1 && balanceFactor(node.right) <= 0)
            return rotateLeft(node);
        // RL
        if (bf < -1 && balanceFactor(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    // ─── Traversals ───────────────────────────────────────────────────────────
    static void inOrder(Node node, List<Integer> result) {
        if (node == null) return;
        inOrder(node.left, result);
        result.add(node.destinationId);
        inOrder(node.right, result);
    }

    // Top-K Destination IDs in descending order (reverse in-order, early stop)
    static void topKDescending(Node node, int k, List<Integer> result) {
        if (node == null || result.size() == k) return;
        topKDescending(node.right, k, result);
        if (result.size() < k) result.add(node.destinationId);
        topKDescending(node.left, k, result);
    }

    // ─── Print Tree Structure ─────────────────────────────────────────────────
    static void printTree(Node node, String prefix, boolean isLeft) {
        if (node == null) return;
        System.out.println(prefix + (isLeft ? "├── " : "└── ")
                + node.destinationId + "(bf=" + balanceFactor(node) + ")");
        printTree(node.left,  prefix + (isLeft ? "│   " : "    "), true);
        printTree(node.right, prefix + (isLeft ? "│   " : "    "), false);
    }

    // ─── Main ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        System.out.println("=== TourPlan – AVL Tree Destination Booking Index (CO1) ===\n");

        // Sample Destination IDs demonstrating AVL balancing
        int[] destinationIds = {30, 20, 10, 40, 50, 25, 35, 5, 60, 15, 45};

        System.out.println("Inserting Destination IDs (Arrival Order):");
        System.out.println(Arrays.toString(destinationIds));
        System.out.println();

        Node root = null;
        for (int i = 0; i < destinationIds.length; i++) {
            System.out.println((i + 1) + ") After inserting " + destinationIds[i] + ":");
            root = insert(root, destinationIds[i]);
            System.out.println();
        }

        System.out.println("FINAL AVL TREE STRUCTURE:");
        printTree(root, "", false);
        System.out.println();

        // In-Order → sorted itinerary
        List<Integer> sorted = new ArrayList<>();
        inOrder(root, sorted);
        System.out.println("Sorted Travel Itinerary (In-Order Traversal):");
        System.out.println(sorted);
        System.out.println();

        // Top-K Descending
        int K = 5;
        List<Integer> topDest = new ArrayList<>();
        topKDescending(root, K, topDest);
        System.out.println("TOP " + K + " Destination IDs (Descending Order):");
        System.out.println(topDest);
        System.out.println();

        // Search demo
        int searchId = 35;
        System.out.println("Search for Destination ID " + searchId + ": "
                + (search(root, searchId) ? "FOUND" : "NOT FOUND"));

        int searchId2 = 99;
        System.out.println("Search for Destination ID " + searchId2 + ": "
                + (search(root, searchId2) ? "FOUND" : "NOT FOUND"));
        System.out.println();

        // Delete demo
        int deleteId = 20;
        System.out.println("Deleting Destination ID " + deleteId + "...");
        root = delete(root, deleteId);
        System.out.println("AVL TREE STRUCTURE after deletion of " + deleteId + ":");
        printTree(root, "", false);
        System.out.println();

        List<Integer> afterDelete = new ArrayList<>();
        inOrder(root, afterDelete);
        System.out.println("In-Order after deletion: " + afterDelete);
        System.out.println();

        System.out.println("Time Complexity:");
        System.out.println("  AVL Insert : O(log n)");
        System.out.println("  AVL Search : O(log n)");
        System.out.println("  AVL Delete : O(log n)");
        System.out.println("  Top-K Query: O(h + k)  where h = tree height");
    }
}
