class Solution:
    def climbStairs(self, n: int) -> int:
        # Classic algorithm: Dynamic Programming (bottom-up tabulation).
        # Main idea: solve the small subproblems first, store each answer in a
        # table (dp), and build bigger answers from smaller ones instead of
        # recomputing them again and again.
        #
        # Why it works here: to stand on step i, your LAST move was either
        #   - a 1-step from step i-1, or
        #   - a 2-step from step i-2.
        # These two groups of paths never overlap, so:
        #   ways(i) = ways(i-1) + ways(i-2)
        # This is the same recurrence as the Fibonacci sequence.
        #
        # dp[i] = number of distinct ways to reach step i.
        # Time: O(n), Space: O(n) for the dp list.
        print(f"climbStairs(n = {n})")

        # Base case: with 0 or 1 steps, the answer is just n
        # (1 step -> only 1 way: take a single 1-step).
        if n <= 1:
            print(f"  n = {n} <= 1 -> answer is n itself, no table needed")
            return n

        print(f"  n = {n} > 1 -> need to build the dp table")

        # dp[i] will hold the number of ways to reach step i (indices 0..n),
        # so the list needs n + 1 slots, all starting at 0.
        dp = [0] * (n + 1)
        print(f"  created dp with n + 1 = {n + 1} slots: {dp}")

        # Ground level (step 0): exactly 1 way to be there -> take no steps.
        dp[0] = 1
        # Step 1: exactly 1 way -> a single 1-step from the ground.
        dp[1] = 1
        print("  base cases: dp[0] = 1 (stay on the ground), dp[1] = 1 (one 1-step)")
        print(f"  dp (ways to reach each step): {dp}")

        # Fill the table from left to right. When we compute dp[i],
        # dp[i-1] and dp[i-2] are already known.
        for i in range(2, n + 1):
            # The last move was a 1-step (from i-1) or a 2-step (from i-2),
            # so add the two counts together.
            dp[i] = dp[i - 1] + dp[i - 2]

            print(f"\n  i = {i}")
            print(f"    dp[{i}] = dp[{i - 1}] + dp[{i - 2}] = {dp[i - 1]} + {dp[i - 2]} = {dp[i]}")
            print(f"    ({dp[i - 1]} way(s) end with a 1-step from step {i - 1}, "
                  f"{dp[i - 2]} way(s) end with a 2-step from step {i - 2})")
            print(f"    dp (ways to reach each step): {dp}")

        # The last slot holds the answer for the top of the staircase.
        print(f"\n  answer: dp[{n}] = {dp[n]} distinct ways to climb {n} steps")
        return dp[n]


"""
// Java Solution
class Solution {
    public int climbStairs(int n) {
        if (n <= 1) return n;
        int[] dp = new int[n + 1];
        dp[0] = 1;
        dp[1] = 1;
        for (int i = 2; i < n + 1; i++) {
            dp[i] = dp[i - 1] + dp[i - 2];
        }
        return dp[n];
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    n1 = 2
    print(f"Test 1: {solution.climbStairs(n1)}")    # 2
    print("-----------------")

    n2 = 3
    print(f"Test 2: {solution.climbStairs(n2)}")    # 3
    print("-----------------")

    n3 = 5
    print(f"Test 3: {solution.climbStairs(n3)}")    # 8
    print("-----------------")

    n4 = 1
    print(f"Test 4: {solution.climbStairs(n4)}")    # 1
    print("-----------------")

    n5 = 10
    print(f"Test 5: {solution.climbStairs(n5)}")    # 89
    print("-----------------")