from typing import List


class Solution:
    def combinationSum(self, candidates: List[int], target: int) -> List[List[int]]:
        res = []

        # Classic algorithm: Backtracking / Depth-First Search (DFS).
        #
        # At each position i, we have two choices:
        # 1. Choose candidates[i] and stay at the same index.
        #    Staying at i allows us to use the same number multiple times.
        # 2. Do not choose candidates[i] and move to i + 1.
        #
        # cur stores the combination we are currently building.
        # total stores the sum of the numbers currently in cur.
        def dfs(i, cur, total):

            # If the current sum reaches the target,
            # we found one valid combination.
            if total == target:
                # Make a copy because cur will continue to change
                # during the backtracking process.
                res.append(cur.copy())
                print(
                    f"FOUND: cur = {cur} | total = {total}"
                )
                return

            # Stop searching if:
            # - i is outside the candidates array, or
            # - the current sum is already greater than the target.
            if i >= len(candidates) or total > target:
                if i >= len(candidates):
                    print(f"STOP: i = {i} (out of bounds) | total = {total}")
                elif total > target:
                    print(f"STOP: total = {total} (exceeds target) | i = {i}")
                return

            # Choice 1: choose candidates[i].
            # We append it to the current combination.
            cur.append(candidates[i])

            print(
                f"CHOOSE: candidates[{i}] = {candidates[i]} | "
                f"cur = {cur} | total = {total + candidates[i]}"
            )

            # Stay at the same index i.
            # This is important because the same candidate can be used
            # more than once.
            dfs(i, cur, total + candidates[i])

            # Backtrack:
            # Remove the number we just chose so that we can try
            # the other possibility.
            cur.pop()

            print(
                f"BACKTRACK: remove candidates[{i}] = {candidates[i]} | "
                f"cur = {cur} | total = {total}"
            )

            # Choice 2: do not choose candidates[i].
            # Move to the next candidate.
            print(
                f"SKIP: candidates[{i}] = {candidates[i]} | "
                f"move from index {i} to index {i + 1} | "
                f"cur = {cur} | total = {total}"
            )

            dfs(i + 1, cur, total)

        # Start DFS from index 0 with an empty combination and sum 0.
        dfs(0, [], 0)

        return res


"""
// Java Solution
class Solution {
    private int[] candidates;
    private int target;
    private List<List<Integer>> res;

    public List<List<Integer>> combinationSum(int[] candidates, int target) {
        this.candidates = candidates;
        this.target = target;
        this.res = new ArrayList<>();

        dfs(0, new ArrayList<>(), 0);

        return res;
    }

    private void dfs(int i, List<Integer> cur, int total) {
        if (total == target) {
            res.add(new ArrayList<>(cur));
            return;
        }

        if (i >= candidates.length || total > target) {
            return;
        }

        cur.add(candidates[i]);
        dfs(i, cur, total + candidates[i]);
        cur.remove(cur.size() - 1);
        dfs(i + 1, cur, total);
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # candidates1 = [2, 3, 6, 7]
    # target1 = 7
    # print("Test 1:")
    # print(f"Result: {solution.combinationSum(candidates1, target1)}")
    # print("-----------------")

    candidates2 = [2, 3, 5]
    target2 = 8
    print("Test 2:")
    print(f"Result: {solution.combinationSum(candidates2, target2)}")
    print("-----------------")

    # candidates3 = [2]
    # target3 = 1
    # print("Test 3:")
    # print(f"Result: {solution.combinationSum(candidates3, target3)}")
    # print("-----------------")

    # candidates4 = [2, 3]
    # target4 = 6
    # print("Test 4:")
    # print(f"Result: {solution.combinationSum(candidates4, target4)}")
    # print("-----------------")