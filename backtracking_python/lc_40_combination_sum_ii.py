from typing import List


class Solution:
    def combinationSum2(self, candidates: List[int], target: int) -> List[List[int]]:
        # Classic algorithm: Backtracking / Depth-First Search (DFS).
        #
        # The idea is to build one possible combination step-by-step.
        # At each index, we have two choices:
        #   1. Include candidates[i].
        #   2. Skip candidates[i].
        #
        # Each candidate can only be used once, so after including
        # candidates[i], we call dfs(i + 1, ...).
        #
        # candidates is sorted first so that duplicate values are next
        # to each other. This allows the while loop below to skip
        # duplicate choices and avoid producing duplicate combinations.

        res = []

        # Sort the candidates so duplicate values are next to each other.
        candidates.sort()

        print(f"Sorted candidates: {candidates}")
        print(f"Target: {target}")

        def dfs(i, cur, total):
            # Print the current DFS state so we can visualize
            # how the backtracking process explores combinations.
            print(f"DFS: i={i}, cur={cur}, total={total}")

            # If the current total reaches the target,
            # we found one valid combination.
            if total == target:
                print(f"  FOUND: {cur}")
                res.append(cur.copy())
                return

            # Stop exploring this path if:
            #   - the total has already exceeded the target, or
            #   - there are no more candidates to consider.
            if total > target or i == len(candidates):
                if total > target:
                    print(f"  STOP: total {total} > target {target}")
                else:
                    print(f"  STOP: no more candidates at i={i}")
                return

            # include candidates[i]
            #
            # Add the current candidate to the current combination.
            cur.append(candidates[i])
            print(f"  INCLUDE {candidates[i]} -> cur={cur}")

            # Move to i + 1 because each candidate can only
            # be used once in Combination Sum II.
            dfs(i + 1, cur, total + candidates[i])

            # Backtracking:
            # Remove the candidate that we just added so that
            # we can try another possibility.
            cur.pop()
            print(f"  BACKTRACK i = {i} -> cur={cur}")

            # skip candidates[i]
            #
            # Because the array is sorted, duplicate values are
            # next to each other.
            #
            # If candidates[i] == candidates[i + 1], skipping the
            # duplicate prevents generating the same combination
            # more than once at this recursion level.
            while i + 1 < len(candidates) and candidates[i] == candidates[i + 1]:
                print(f"  i+1 = {i+1} SKIP DUPLICATE candidates[i + 1] = {candidates[i + 1]}")
                i += 1
            print(f"  i = {i} finished while loop")
            # Try the next different candidate without adding
            # candidates[i] to the current combination.
            dfs(i + 1, cur, total)

        # Start DFS from index 0 with an empty combination
        # and a total of 0.
        dfs(0, [], 0)

        return res


"""
// Java Solution
class Solution {
    public List<List<Integer>> combinationSum2(int[] candidates, int target) {
        List<List<Integer>> res = new ArrayList<>();
        Arrays.sort(candidates);

        dfs(0, new ArrayList<>(), 0, candidates, target, res);

        return res;
    }

    private void dfs(int i, List<Integer> cur, int total, int[] candidates, int target, List<List<Integer>> res) {
        if (total == target) {
            res.add(new ArrayList<>(cur));
            return;
        }

        if (total > target || i == candidates.length) {
            return;
        }

        cur.add(candidates[i]);
        dfs(i + 1, cur, total + candidates[i], candidates, target, res);
        cur.remove(cur.size() - 1);

        while (i + 1 < candidates.length && candidates[i] == candidates[i + 1]) {
            i += 1;
        }

        dfs(i + 1, cur, total, candidates, target, res);
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # candidates1 = [10, 1, 2, 7, 6, 1, 5]
    # print("Test 1:")
    # print(f"Result: {solution.combinationSum2(candidates1, 8)}")
    # # Expected: [[1, 1, 6], [1, 2, 5], [1, 7], [2, 6]]
    # print("-----------------")

    candidates2 = [2, 5, 2, 1, 2]
    print("Test 2:")
    print(f"Result: {solution.combinationSum2(candidates2, 5)}")
    # Expected: [[1, 2, 2], [5]]
    print("-----------------")

    # candidates3 = [2, 2, 2, 2, 2]
    # print("Test 3:")
    # print(f"Result: {solution.combinationSum2(candidates3, 4)}")
    # # Expected: [[2, 2]]
    # print("-----------------")

    # candidates4 = [1, 2, 3]
    # print("Test 4:")
    # print(f"Result: {solution.combinationSum2(candidates4, 7)}")
    # # Expected: []
    # print("-----------------")