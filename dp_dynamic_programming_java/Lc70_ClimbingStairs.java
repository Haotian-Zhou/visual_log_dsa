// Run: java Lc70_ClimbingStairs.java

import java.util.*;

public class Lc70_ClimbingStairs {

    static class Solution {

        // Classic algorithm: Dynamic Programming (bottom-up tabulation).
        // Main idea: solve the small subproblems first, store each answer in a
        // table (dp), and build bigger answers from smaller ones instead of
        // recomputing them again and again.
        //
        // Why it works here: to stand on step i, your LAST move was either
        //   - a 1-step from step i-1, or
        //   - a 2-step from step i-2.
        // These two groups of paths never overlap, so:
        //   ways(i) = ways(i-1) + ways(i-2)
        // This is the same recurrence as the Fibonacci sequence.
        //
        // dp[i] = number of distinct ways to reach step i.
        // Time: O(n), Space: O(n) for the dp array.
        public int climbStairs(int n) {
            System.out.println("climbStairs(n = " + n + ")");

            // Base case: with 0 or 1 steps, the answer is just n
            // (1 step -> only 1 way: take a single 1-step).
            if (n <= 1) {
                System.out.println("n <= 1");
                System.out.println("  only " + n + " step(s) -> answer is n itself, no table needed");
                System.out.println("return n = " + n);
                return n;
            } else {
                // Print-only: explain why we did not return early
                System.out.println("n > 1");
                System.out.println("  " + n + " steps -> need to build the dp table");
            }

            // dp[i] will hold the number of ways to reach step i (indices 0..n),
            // so the array needs n + 1 slots.
            // Java note: a new int[] is filled with 0s automatically
            // (Python would need [0] * (n + 1)).
            int[] dp = new int[n + 1];
            System.out.println("int[] dp = new int[n + 1]");
            System.out.println("  created dp with n + 1 = " + (n + 1)
                    + " slots, all 0 (dp[i] = ways to reach step i)");
            System.out.println("  dp (ways to reach each step): " + Arrays.toString(dp));

            // Ground level (step 0): exactly 1 way to be there -> do nothing.
            dp[0] = 1;
            System.out.println("dp[0] = 1");
            System.out.println("  step 0 (the ground): 1 way -> take no steps (0 -> 1)");
            System.out.println("  dp (ways to reach each step): " + Arrays.toString(dp));

            // Step 1: exactly 1 way -> a single 1-step from the ground.
            dp[1] = 1;
            System.out.println("dp[1] = 1");
            System.out.println("  step 1: 1 way -> a single 1-step from the ground (0 -> 1)");
            System.out.println("  dp (ways to reach each step): " + Arrays.toString(dp));

            // Fill the table from left to right. When we compute dp[i],
            // dp[i-1] and dp[i-2] are already known.
            for (int i = 2; i < n + 1; i++) {
                System.out.println("\n=== i = " + i + " ===");
                System.out.println("  dp before: " + Arrays.toString(dp));

                // The last move was a 1-step (from i-1) or a 2-step (from i-2),
                // so add the two counts together.
                // Java note: the answer for n = 45 (LeetCode's max) is 1,836,311,903,
                // which still fits in an int (max 2,147,483,647), so no long is needed.
                dp[i] = dp[i - 1] + dp[i - 2];
                System.out.println("dp[i] = dp[i - 1] + dp[i - 2]");
                System.out.println("  ways to step " + i
                        + " = ways to step " + (i - 1) + " (" + dp[i - 1] + ", then a 1-step)"
                        + " + ways to step " + (i - 2) + " (" + dp[i - 2] + ", then a 2-step)"
                        + " = " + dp[i]);
                System.out.println("  dp[" + i + "]: 0 -> " + dp[i]);
                System.out.println("  dp (ways to reach each step): " + Arrays.toString(dp));

                System.out.println("  end of i = " + i + " -> steps 0.." + i + " are filled: "
                        + Arrays.toString(dp));
            }

            System.out.println("\nloop finished: every step 0.." + n + " is filled");

            // The last slot holds the answer for the top of the staircase.
            System.out.println("return dp[n] = dp[" + n + "] = " + dp[n]);
            System.out.println("  there are " + dp[n] + " distinct ways to climb " + n + " steps");
            return dp[n];
        }
    }

    /*
    # Python Solution
    class Solution:
        def climbStairs(self, n: int) -> int:
            if n <= 1:
                return n
            dp = [0] * (n + 1)
            dp[0] = 1
            dp[1] = 1
            for i in range(2, n + 1):
                dp[i] = dp[i - 1] + dp[i - 2]
            return dp[n]
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        int n1 = 4;
        System.out.println("Test 1: " + solution.climbStairs(n1));    // 5
        System.out.println("-----------------");

        // int n2 = 2;
        // System.out.println("Test 2: " + solution.climbStairs(n2));    // 2
        // System.out.println("-----------------");

        // int n3 = 3;
        // System.out.println("Test 3: " + solution.climbStairs(n3));    // 3
        // System.out.println("-----------------");

        // int n4 = 1;
        // System.out.println("Test 4: " + solution.climbStairs(n4));    // 1
        // System.out.println("-----------------");

        // int n5 = 10;
        // System.out.println("Test 5: " + solution.climbStairs(n5));    // 89
        // System.out.println("-----------------");

        // int n6 = 45;
        // System.out.println("Test 6: " + solution.climbStairs(n6));    // 1836311903
        // System.out.println("-----------------");
    }
}