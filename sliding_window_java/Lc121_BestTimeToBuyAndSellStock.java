// Run: java Lc121_BestTimeToBuyAndSellStock.java

import java.util.*;

public class Lc121_BestTimeToBuyAndSellStock {

    // Print-only helper: shows each value with its index, e.g. [0]=7  [1]=1  [2]=5,
    // so pointers such as l and r can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedView(int[] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // LeetCode 121. Best Time to Buy and Sell Stock
    // Pick one day to buy and a later day to sell; return the largest profit (0 if none).
    static class Solution {

        // Classic pattern: Sliding Window / Two Pointers (l = buy day, r = sell day).
        // Main idea: r walks over every day as a possible sell day. l always points at the
        // cheapest day seen so far, which is the best day to buy for any later sell day.
        // If prices[r] is higher than prices[l], selling on day r makes a profit: compare it
        // with the best so far. Otherwise day r is at least as cheap as day l, so it becomes
        // the new buy day (the window restarts at r).
        // Why it works: for every sell day, the best buy day is the cheapest earlier day, and
        // l always holds that day, so each sell day is checked against its best buy day once.
        // Time: O(n): r moves forward one step per pass and l only ever jumps forward to r.
        // Space: O(1): only l, r and maxP are stored.
        public int maxProfit(int[] prices) {
            // Print-only: index-labelled view so l and r can be read off directly
            String pricesWithIndex = indexedView(prices);
            System.out.println("Input prices: " + Arrays.toString(prices));
            System.out.println("prices with index: " + pricesWithIndex);

            // Best profit found so far. 0 means "don't trade", which is the answer when
            // prices only go down.
            int maxP = 0;
            System.out.println("int maxP = 0");
            System.out.println("  no profit found yet");

            // Buy on day 0, try selling on day 1 first.
            // Python: l, r = 0, 1
            int l = 0;
            int r = 1;
            System.out.println("int l = 0; int r = 1");
            System.out.println("  buy on day l = 0, first sell day r = 1");

            while (r < prices.length) {
                System.out.println("\n=== r = " + r + " (prices[r] = " + prices[r] + "), l = " + l
                        + " (prices[l] = " + prices[l] + ") ===");
                System.out.println("prices with index: " + pricesWithIndex);
                System.out.println("  maxP = " + maxP);

                // Selling on day r (after buying on day l) makes a profit.
                if (prices[l] < prices[r]) {
                    System.out.println("prices[l] < prices[r]");
                    System.out.println("  " + prices[l] + " < " + prices[r] + " -> buying on day " + l
                            + " and selling on day " + r + " makes a profit");

                    // Print-only: maxP before this step, to show before -> after
                    int prevMaxP = maxP;
                    // Python: maxP = max(maxP, prices[r] - prices[l])
                    maxP = Math.max(maxP, prices[r] - prices[l]);
                    System.out.println("maxP = Math.max(maxP, prices[r] - prices[l])");
                    System.out.println("  profit = " + prices[r] + " - " + prices[l] + " = "
                            + (prices[r] - prices[l]) + " -> max(" + prevMaxP + ", "
                            + (prices[r] - prices[l]) + ") = " + maxP);
                    // Print-only: say whether the best profit changed
                    if (maxP > prevMaxP) {
                        System.out.println("  new best profit -> maxP: " + prevMaxP + " -> " + maxP);
                    } else {
                        System.out.println("  not better than the best so far -> maxP stays " + maxP);
                    }
                } else {
                    // Day r is at least as cheap as day l, so it is a better (or equally good)
                    // day to buy for every later sell day. Move the buy day to r.
                    // Original quirk: an equal price (prices[l] == prices[r]) also lands here and
                    // moves l. That changes nothing, because both days cost the same.
                    System.out.println("prices[l] >= prices[r]");
                    System.out.println("  " + prices[l] + " >= " + prices[r] + " -> day " + r
                            + " is at least as cheap as day " + l + " -> buy on day " + r + " instead");

                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = r;
                    System.out.println("l = r");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                }

                // Try the next day as the sell day.
                // Python: r += 1
                r++;
                System.out.println("r++");
                System.out.println("  next sell day -> r: " + (r - 1) + " -> " + r + ", l = " + l);

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", maxP = " + maxP);
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nr >= prices.length");
            System.out.println("  r = " + r + " is past the last day (" + (prices.length - 1)
                    + ") -> every sell day has been checked");

            System.out.println("\nFinal result: " + maxP + " (largest profit from one buy and one later sell)");
            return maxP;
        }
    }

    /*
    # Python Solution
    class Solution:
        def maxProfit(self, prices: List[int]) -> int:
            maxP = 0
            l, r = 0, 1

            while r < len(prices):
                if prices[l] < prices[r]:
                    maxP = max(maxP, prices[r] - prices[l])
                else:
                    l = r
                r += 1
            return maxP
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: prices[l] >= prices[r] with a lower price (r = 1) and with an
        // equal price (r = 3), prices[l] < prices[r] with a new best (r = 2, r = 4) and with a
        // profit that is not better (r = 5), and the loop ending on r >= prices.length.
        int[] prices1 = {7, 1, 5, 1, 6, 4};
        System.out.println("Test 1: " + solution.maxProfit(prices1));    // 5
        System.out.println("-----------------");

        // int[] prices2 = {7, 1, 5, 3, 6, 4};
        // System.out.println("Test 2: " + solution.maxProfit(prices2));    // 5
        // System.out.println("-----------------");

        // // Prices only go down: l moves every day, no profit is possible
        // int[] prices3 = {7, 6, 4, 3, 1};
        // System.out.println("Test 3: " + solution.maxProfit(prices3));    // 0
        // System.out.println("-----------------");

        // // A later, lower buy day does not beat the earlier profit (4 - 2 = 2 vs 3 - 1 = 2)
        // int[] prices4 = {2, 4, 1, 3};
        // System.out.println("Test 4: " + solution.maxProfit(prices4));    // 2
        // System.out.println("-----------------");

        // // Single day: the loop never runs, so no trade is possible
        // int[] prices5 = {5};
        // System.out.println("Test 5: " + solution.maxProfit(prices5));    // 0
        // System.out.println("-----------------");
    }
}
