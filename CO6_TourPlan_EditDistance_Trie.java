// CO6 - TourPlan: Smart Search & Optimization Engine
// Edit Distance (DP), Trie-Based Autocomplete, Greedy vs Dynamic Programming
// Compile:  javac CO6_TourPlan_EditDistance_Trie.java
// Run:      java CO6_TourPlan_EditDistance_Trie

import java.util.*;

public class CO6_TourPlan_EditDistance_Trie {

    // ---- EDIT DISTANCE (Levenshtein DP) -----------------------------------
    static int editDistance(String a, String b) {
        int m = a.length(), n = b.length();
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) dp[i][j] = dp[i - 1][j - 1];
                else dp[i][j] = 1 + Math.min(dp[i - 1][j - 1],
                                    Math.min(dp[i - 1][j], dp[i][j - 1]));
            }
        return dp[m][n];
    }

    // ---- TRIE -------------------------------------------------------------
    static class TrieNode {
        // TreeMap keeps children sorted -> lexicographic autocomplete
        TreeMap<Character, TrieNode> child = new TreeMap<>();
        boolean end;
    }
    static class Trie {
        TrieNode root = new TrieNode();
        void insert(String w) {
            TrieNode cur = root;
            for (char c : w.toCharArray())
                cur = cur.child.computeIfAbsent(c, k -> new TrieNode());
            cur.end = true;
        }
        List<String> autocomplete(String prefix) {
            List<String> res = new ArrayList<>();
            TrieNode cur = root;
            for (char c : prefix.toCharArray()) {
                cur = cur.child.get(c);
                if (cur == null) return res;
            }
            dfs(cur, new StringBuilder(prefix), res);
            return res;
        }
        void dfs(TrieNode n, StringBuilder sb, List<String> res) {
            if (n.end) res.add(sb.toString());
            for (Map.Entry<Character, TrieNode> e : n.child.entrySet()) {
                sb.append(e.getKey());
                dfs(e.getValue(), sb, res);
                sb.deleteCharAt(sb.length() - 1);
            }
        }
    }

    // ---- COIN-CHANGE : GREEDY vs DP ---------------------------------------
    static List<Integer> greedyCoins(int[] coins, int amount) {
        Integer[] c = Arrays.stream(coins).boxed().toArray(Integer[]::new);
        Arrays.sort(c, Collections.reverseOrder());
        List<Integer> used = new ArrayList<>();
        for (int coin : c)
            while (amount >= coin) { used.add(coin); amount -= coin; }
        return used;
    }
    static List<Integer> dpCoins(int[] coins, int amount) {
        int[] dp = new int[amount + 1];
        int[] pick = new int[amount + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++)
            for (int c : coins)
                if (c <= a && dp[a - c] != Integer.MAX_VALUE && dp[a - c] + 1 < dp[a]) {
                    dp[a] = dp[a - c] + 1; pick[a] = c;
                }
        List<Integer> used = new ArrayList<>();
        for (int a = amount; a > 0; a -= pick[a]) used.add(pick[a]);
        return used;
    }
    static String join(List<Integer> xs) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < xs.size(); i++) {
            sb.append(xs.get(i));
            if (i < xs.size() - 1) sb.append(" + ");
        }
        return sb.toString();
    }

    // ---- MAIN -------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("=== TourPlan : Smart Search & Optimization Engine (CO6) ===");
        System.out.println();

        // Edit Distance auto-correct
        System.out.println("EDIT DISTANCE (DP)  -  Auto-correct search queries");
        String[][] pairs = {
            {"Hydrabad", "Hyderabad", "insert 'e'"},
            {"Channai",  "Chennai",   "substitute"},
            {"Banglore", "Bangalore", "insert 'a'"},
        };
        for (String[] p : pairs) {
            String q = "'" + p[0] + "'", t = "'" + p[1] + "'";
            System.out.printf("  %-10s  -> %-11s   distance = %d  (%s)%n",
                    q, t, editDistance(p[0], p[1]), p[2]);
        }
        // closest dictionary match for a misspelled query
        String query = "Hydrabad";
        String[] dict = {"Hyderabad", "Chennai", "Bangalore"};
        String best = dict[0]; int bestD = Integer.MAX_VALUE;
        for (String d : dict) {
            int dd = editDistance(query, d);
            if (dd < bestD) { bestD = dd; best = d; }
        }
        System.out.println("Closest match for '" + query + "' : " + best);
        System.out.println();

        // Trie autocomplete
        System.out.println("TRIE AUTOCOMPLETE  -  Destination name suggestions");
        Trie trie = new Trie();
        String[] places = {"Goa", "Goalpara", "Gokarna", "Gulbarga", "Gangtok", "Guwahati"};
        for (String pl : places) trie.insert(pl);
        System.out.println("  Inserted : Goa, Goalpara, Gokarna, Gulbarga,");
        System.out.println("             Gangtok, Guwahati");
        System.out.println("  Prefix 'Go' -> " + trie.autocomplete("Go"));
        System.out.println("  Prefix 'Gu' -> " + trie.autocomplete("Gu"));
        System.out.println("  Prefix 'Ga' -> " + trie.autocomplete("Ga"));
        System.out.println();

        // Greedy vs DP
        int[] coins = {1, 3, 4};
        int amount = 6;
        List<Integer> g = greedyCoins(coins, amount);
        List<Integer> d = dpCoins(coins, amount);
        System.out.println("GREEDY vs DYNAMIC PROGRAMMING  -  Coin-Change");
        System.out.println("Coins = {1, 3, 4}   Target Amount = " + amount);
        System.out.printf("  %-6s : %-17s-> %d coins%n", "Greedy", join(g), g.size());
        System.out.printf("  %-6s : %-17s-> %d coins%n", "DP",     join(d), d.size());
        System.out.println("Greedy FAILS here - DP gives the optimal answer (" + d.size() + ")");
        System.out.println();

        System.out.println("DECISION:");
        System.out.println("  Use GREEDY when greedy-choice property holds (faster O(n))");
        System.out.println("  Use DP when overlapping sub-problems + optimal");
        System.out.println("     substructure exist (guaranteed optimal)");
        System.out.println();

        // Complexity
        System.out.println("Time Complexity:");
        System.out.println("  Edit Distance (DP)  : O(m * n)");
        System.out.println("  Trie insert/search  : O(L)   (L = word length)");
        System.out.println("  Coin-Change DP      : O(amount * coins)");
        System.out.println("  Coin-Change Greedy  : O(coins)");
    }
}
