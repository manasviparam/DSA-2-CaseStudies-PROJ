// CO4 - TourPlan: Advanced Sorting & Optimization
// Heap Sort, Counting Sort, Radix Sort, 0/1 Knapsack, LCS, Matrix Chain Multiplication
// Compile:  javac CO4_TourPlan_Sorting_DP.java
// Run:      java CO4_TourPlan_Sorting_DP

import java.util.*;

public class CO4_TourPlan_Sorting_DP {

    // ---- HEAP SORT --------------------------------------------------------
    static void heapSort(int[] a) {
        int n = a.length;
        for (int i = n / 2 - 1; i >= 0; i--) heapify(a, n, i);
        for (int i = n - 1; i > 0; i--) {
            int t = a[0]; a[0] = a[i]; a[i] = t;
            heapify(a, i, 0);
        }
    }
    static void heapify(int[] a, int n, int i) {
        int largest = i, l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && a[l] > a[largest]) largest = l;
        if (r < n && a[r] > a[largest]) largest = r;
        if (largest != i) {
            int t = a[i]; a[i] = a[largest]; a[largest] = t;
            heapify(a, n, largest);
        }
    }

    // ---- COUNTING SORT ----------------------------------------------------
    static int[] countingSort(int[] a, int maxVal) {
        int[] count = new int[maxVal + 1];
        for (int v : a) count[v]++;
        int[] out = new int[a.length];
        int idx = 0;
        for (int v = 0; v <= maxVal; v++)
            while (count[v]-- > 0) out[idx++] = v;
        return out;
    }

    // ---- RADIX SORT (prints array after each digit pass) ------------------
    static void radixSort(int[] a) {
        int max = Arrays.stream(a).max().getAsInt();
        String[] labels = {"After 1's", "After 10's", "After 100's"};
        int li = 0;
        for (int exp = 1; max / exp > 0; exp *= 10) {
            countingByDigit(a, exp);
            System.out.printf("%-12s : %s%n", labels[li++], Arrays.toString(a));
        }
    }
    static void countingByDigit(int[] a, int exp) {
        int n = a.length;
        int[] out = new int[n];
        int[] count = new int[10];
        for (int v : a) count[(v / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int d = (a[i] / exp) % 10;
            out[--count[d]] = a[i];
        }
        System.arraycopy(out, 0, a, 0, n);
    }

    // ---- 0/1 KNAPSACK -----------------------------------------------------
    static void knapsack(String[] name, int[] wt, int[] val, int W) {
        int n = name.length;
        int[][] dp = new int[n + 1][W + 1];
        for (int i = 1; i <= n; i++)
            for (int w = 0; w <= W; w++) {
                dp[i][w] = dp[i - 1][w];
                if (wt[i - 1] <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - wt[i - 1]] + val[i - 1]);
            }
        // backtrack chosen items
        List<Integer> chosen = new ArrayList<>();
        int w = W;
        for (int i = n; i > 0; i--)
            if (dp[i][w] != dp[i - 1][w]) { chosen.add(i - 1); w -= wt[i - 1]; }
        // display items by descending value (matches report ordering)
        chosen.sort((x, y) -> val[y] - val[x]);
        StringBuilder sb = new StringBuilder();
        int usedTime = 0;
        for (int k = 0; k < chosen.size(); k++) {
            int i = chosen.get(k);
            sb.append(name[i]);
            usedTime += wt[i];
            if (k < chosen.size() - 1) sb.append(" + ");
        }
        System.out.println("Chosen : " + sb + "  (" + usedTime + " hrs)");
        System.out.println("Max Satisfaction Value : " + dp[n][W]);
    }

    // ---- LCS --------------------------------------------------------------
    static List<String> lcs(String[] A, String[] B) {
        int m = A.length, n = B.length;
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = A[i - 1].equals(B[j - 1])
                        ? dp[i - 1][j - 1] + 1
                        : Math.max(dp[i - 1][j], dp[i][j - 1]);
        LinkedList<String> res = new LinkedList<>();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (A[i - 1].equals(B[j - 1])) { res.addFirst(A[i - 1]); i--; j--; }
            else if (dp[i - 1][j] >= dp[i][j - 1]) i--;
            else j--;
        }
        return res;
    }

    // ---- MATRIX CHAIN MULTIPLICATION --------------------------------------
    static int[][] split;
    static int matrixChain(int[] p) {
        int n = p.length - 1;            // number of matrices
        int[][] m = new int[n + 1][n + 1];
        split = new int[n + 1][n + 1];
        for (int len = 2; len <= n; len++)
            for (int i = 1; i <= n - len + 1; i++) {
                int j = i + len - 1;
                m[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) {
                    int cost = m[i][k] + m[k + 1][j] + p[i - 1] * p[k] * p[j];
                    if (cost < m[i][j]) { m[i][j] = cost; split[i][j] = k; }
                }
            }
        return m[1][n];
    }
    static String parenthesize(int i, int j) {
        if (i == j) return "A" + i;
        return "(" + parenthesize(i, split[i][j]) + " x " + parenthesize(split[i][j] + 1, j) + ")";
    }

    // ---- MAIN -------------------------------------------------------------
    public static void main(String[] args) {
        System.out.println("=== TourPlan : Advanced Sorting & Optimization (CO4) ===");
        System.out.println();

        // Heap Sort
        int[] prices = {8500, 12000, 4500, 9900, 15000, 6700, 11200, 5300};
        System.out.println("HEAP SORT  -  Tour Package Prices (Rs.)");
        System.out.println("Input  : " + Arrays.toString(prices));
        heapSort(prices);
        System.out.println("Sorted : " + Arrays.toString(prices));
        System.out.println();

        // Counting Sort
        int[] days = {3, 5, 2, 7, 5, 3, 1, 6, 2, 4};
        System.out.println("COUNTING SORT  -  Trip Duration (days, range 1-7)");
        System.out.println("Input  : " + Arrays.toString(days));
        int[] sortedDays = countingSort(days, 7);
        System.out.println("Sorted : " + Arrays.toString(sortedDays));
        System.out.println();

        // Radix Sort
        int[] dist = {170, 45, 75, 90, 802, 24, 2, 66};
        System.out.println("RADIX SORT  -  Route Distances (km)");
        System.out.printf("%-12s : %s%n", "Input", Arrays.toString(dist));
        radixSort(dist);
        System.out.printf("%-12s : %s%n", "Sorted", Arrays.toString(dist));
        System.out.println();

        // 0/1 Knapsack
        String[] act = {"City Tour", "Beach", "Museum", "Adventure Park", "Local Market"};
        int[] hrs   = {3, 2, 4, 5, 1};
        int[] sat   = {60, 45, 75, 95, 25};
        System.out.println("0/1 KNAPSACK  -  Activity Selection (Time budget = 8 hrs)");
        for (int i = 0; i < act.length; i++)
            System.out.printf("  %-15s%dh  val %d%n", act[i], hrs[i], sat[i]);
        knapsack(act, hrs, sat, 8);
        System.out.println();

        // LCS
        String[] tourA = {"Hyderabad", "Goa", "Mumbai", "Pune", "Chennai"};
        String[] tourB = {"Goa", "Delhi", "Mumbai", "Bengaluru", "Chennai"};
        System.out.println("LONGEST COMMON SUB-ITINERARY (LCS)");
        System.out.println("Tourist A : " + String.join(", ", tourA));
        System.out.println("Tourist B : " + String.join(", ", tourB));
        List<String> common = lcs(tourA, tourB);
        System.out.println("Common Route (LCS) : " + String.join(" -> ", common)
                + "   (len = " + common.size() + ")");
        System.out.println();

        // Matrix Chain Multiplication
        int[] p = {10, 30, 5, 60};   // A1(10x30) A2(30x5) A3(5x60)
        System.out.println("MATRIX CHAIN MULTIPLICATION  -  Fare Segment Matrices");
        System.out.println("Dimensions : A1(10x30) A2(30x5) A3(5x60)");
        int minMul = matrixChain(p);
        System.out.println("Optimal Order : " + parenthesize(1, p.length - 1));
        System.out.println("Minimum Scalar Multiplications : " + minMul);
        System.out.println();

        // Complexity
        System.out.println("Time Complexity:");
        System.out.println("  Heap Sort        : O(n log n)");
        System.out.println("  Counting Sort    : O(n + k)");
        System.out.println("  Radix Sort       : O(d*(n + b))");
        System.out.println("  0/1 Knapsack     : O(n * W)");
        System.out.println("  LCS              : O(m * n)");
        System.out.println("  Matrix Chain     : O(n^3)");
    }
}
