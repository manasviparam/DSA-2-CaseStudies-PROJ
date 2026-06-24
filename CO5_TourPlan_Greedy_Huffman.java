// CO5 - TourPlan: Smart Daily Itinerary Planner
// Greedy Activity Selection, Huffman Coding, Coin-Change DP, Heap Priority Queue
// Compile:  javac CO5_TourPlan_Greedy_Huffman.java
// Run:      java CO5_TourPlan_Greedy_Huffman

import java.util.*;

public class CO5_TourPlan_Greedy_Huffman {

    // ---- GREEDY ACTIVITY SELECTION ---------------------------------------
    static class Activity {
        String name, shortName; int start, finish;
        Activity(String n, String s, int st, int f) { name = n; shortName = s; start = st; finish = f; }
    }

    static List<Activity> activitySelection(List<Activity> acts) {
        acts.sort(Comparator.comparingInt(a -> a.finish));
        List<Activity> chosen = new ArrayList<>();
        int lastFinish = -1;
        for (Activity a : acts)
            if (a.start >= lastFinish) { chosen.add(a); lastFinish = a.finish; }
        return chosen;
    }

    // ---- HUFFMAN CODING ---------------------------------------------------
    static class Node {
        String sym; int freq; Node left, right;
        Node(String s, int f) { sym = s; freq = f; }
        Node(Node l, Node r) { freq = l.freq + r.freq; left = l; right = r; }
        boolean isLeaf() { return left == null && right == null; }
    }

    static void buildCodes(Node n, String code, Map<String, String> map) {
        if (n.isLeaf()) { map.put(n.sym, code.isEmpty() ? "0" : code); return; }
        buildCodes(n.left,  code + "0", map);
        buildCodes(n.right, code + "1", map);
    }

    static Map<String, String> huffman(String[] syms, int[] freqs) {
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a.freq));
        for (int i = 0; i < syms.length; i++) pq.add(new Node(syms[i], freqs[i]));
        while (pq.size() > 1) {
            Node a = pq.poll();   // smaller -> left (0)
            Node b = pq.poll();   // larger  -> right (1)
            pq.add(new Node(a, b));
        }
        Map<String, String> map = new HashMap<>();
        buildCodes(pq.poll(), "", map);
        return map;
    }

    // ---- COIN-CHANGE (DP) -------------------------------------------------
    static List<Integer> coinChangeDP(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        int[] pick = new int[amount + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins)
                if (c <= a && dp[a - c] != Integer.MAX_VALUE && dp[a - c] + 1 < dp[a]) {
                    dp[a] = dp[a - c] + 1;
                    pick[a] = c;
                }
        List<Integer> used = new ArrayList<>();
        for (int a = amount; a > 0; a -= pick[a]) used.add(pick[a]);
        used.sort(Collections.reverseOrder());   // largest notes first
        return used;
    }

    // ---- MAIN -------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("=== TourPlan : Smart Daily Itinerary Planner (CO5) ===");
        System.out.println();

        // Greedy Activity Selection
        List<Activity> acts = new ArrayList<>(List.of(
            new Activity("Fort Visit",   "Fort",         9, 10),
            new Activity("Museum",       "Museum",       9, 12),
            new Activity("Boat Ride",    "Boat",        10, 11),
            new Activity("Lunch Tour",   "Lunch",       11, 12),
            new Activity("Garden",       "Garden",      12, 14),
            new Activity("Light Show",   "Light Show",  13, 15),
            new Activity("Night Market", "Night Market",14, 16)
        ));
        System.out.println("GREEDY ACTIVITY SELECTION  -  Maximise sightseeing in a day");
        for (Activity a : acts)
            System.out.printf("  %-14s%02d:00 - %02d:00%n", a.name, a.start, a.finish);
        List<Activity> chosen = activitySelection(new ArrayList<>(acts));
        List<String> names = new ArrayList<>();
        for (Activity a : chosen) names.add(a.shortName);
        System.out.println("Selected : " + String.join(" -> ", names));
        System.out.println("Maximum Activities Scheduled : " + chosen.size());
        System.out.println();

        // Huffman Coding
        String[] syms  = {"GOA", "CHN", "HYD", "MUM", "DEL", "BLR"};
        int[]    freqs = {  45,    16,   13,    12,     9,     5};
        Map<String, String> codes = huffman(syms, freqs);
        System.out.println("HUFFMAN CODING  -  Compress Destination Tag Stream");
        System.out.printf("  %-10s%-10s%s%n",
                "GOA=" + codes.get("GOA"), "HYD=" + codes.get("HYD"), "MUM=" + codes.get("MUM"));
        System.out.printf("  %-10s%-10s%s%n",
                "CHN=" + codes.get("CHN"), "DEL=" + codes.get("DEL"), "BLR=" + codes.get("BLR"));
        int total = 0;
        for (int i = 0; i < syms.length; i++) total += freqs[i] * codes.get(syms[i]).length();
        int fixed = 0; for (int f : freqs) fixed += f * 3;   // 3-bit fixed code for 6 symbols
        System.out.println("Fixed 3-bit encoding : " + fixed + " bits");
        System.out.println("Huffman encoding     : " + total + " bits");
        int saved = fixed - total;
        System.out.println("Space Saved          : " + saved + " bits  (~"
                + Math.round(saved * 100.0 / fixed) + "%)");
        System.out.println();

        // Coin-Change DP
        int[] notes = {1, 2, 5, 10, 20, 50};
        int refund = 63;
        List<Integer> used = coinChangeDP(notes, refund);
        System.out.println("COIN-CHANGE (DP)  -  Min notes for tour refund");
        System.out.println("Denominations : {1, 2, 5, 10, 20, 50}");
        System.out.println("Refund Amount : Rs. " + refund);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < used.size(); i++) {
            sb.append(used.get(i));
            if (i < used.size() - 1) sb.append(" + ");
        }
        System.out.println("Notes Used    : " + sb);
        System.out.println("Minimum Number of Notes : " + used.size());
        System.out.println();

        // Max-Heap priority queue (next best-rated destination)
        String[] dest = {"Goa", "Manali", "Jaipur", "Ooty"};
        double[] rate = {4.8, 4.6, 4.7, 4.5};
        System.out.println("MIN-HEAP PRIORITY QUEUE  -  Next best-rated destination");
        StringBuilder ins = new StringBuilder("  Insert : ");
        for (int i = 0; i < dest.length; i++) {
            ins.append(dest[i]).append("(").append(String.format("%.1f", rate[i])).append(")");
            if (i < dest.length - 1) ins.append(" ");
        }
        System.out.println(ins);
        PriorityQueue<double[]> pq = new PriorityQueue<>((a, b) -> Double.compare(b[1], a[1]));
        for (int i = 0; i < dest.length; i++) pq.add(new double[]{i, rate[i]});
        for (int k = 0; k < 3; k++) {
            double[] top = pq.poll();
            System.out.printf("  extractMax -> %s(%.1f)%n", dest[(int) top[0]], top[1]);
        }
        System.out.println();

        // Complexity
        System.out.println("Time Complexity:");
        System.out.println("  Greedy Activity Selection : O(n log n)");
        System.out.println("  Huffman Tree Build        : O(n log n)");
        System.out.println("  Coin-Change DP            : O(amount * coins)");
        System.out.println("  Min-Heap insert / extract : O(log n)");
    }
}
