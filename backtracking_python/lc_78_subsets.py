from typing import List


class Solution:
    def subsets(self, nums: List[int]) -> List[List[int]]:
        # Classic pattern: Backtracking + Depth-First Search (DFS).
        #
        # The main idea is that for every number, we make exactly two decisions:
        # 1. Include nums[i] in the current subset.
        # 2. Do NOT include nums[i] in the current subset.
        #
        # These two choices create a decision tree containing every possible subset.
        res = []

        # 'subset' stores the subset we are currently building.
        #
        # Important:
        # This is one shared list that gets modified during backtracking.
        subset = []

        def dfs(i):
            # When we have processed every number, the current 'subset'
            # represents one complete subset.
            if i >= len(nums):
                # We must copy the current subset.
                #
                # Without .copy(), every entry in res would reference the
                # same mutable 'subset' list.
                res.append(subset.copy())

                print(f"Reached end: i={i}, subset={subset}")
                print(f"  -> Saved copy: {subset.copy()}")
                return

            # ---------------------------------------------------------
            # Decision 1: INCLUDE nums[i]
            # ---------------------------------------------------------
            #
            # Add the current number to our subset.
            print(f"i={i}, nums[i]={nums[i]}")
            print(f"  INCLUDE {nums[i]} -> subset before append: {subset}")

            subset.append(nums[i])

            print(f"  subset after append: {subset}")
            print(f"  -> dfs(i + 1), next i={i + 1}")

            dfs(i + 1)

            # ---------------------------------------------------------
            # Decision 2: DO NOT INCLUDE nums[i]
            # ---------------------------------------------------------
            #
            # We first remove nums[i] that we added above.
            #
            # This is the "backtracking" step:
            # restore 'subset' to the state it had before the INCLUDE choice.
            subset.pop()

            print(f" BACKTRACK i={i} after INCLUDE: removed {nums[i]}")
            print(f"  subset restored: {subset}")
            print(f"  NOT INCLUDE {nums[i]} -> dfs(i + 1), next i={i + 1}")

            dfs(i + 1)

        # Start DFS from the first element.
        dfs(0)

        return res


"""
// Java Solution
class Solution {
    private List<List<Integer>> res = new ArrayList<>();
    private List<Integer> subset = new ArrayList<>();
    private int[] nums;

    public List<List<Integer>> subsets(int[] nums) {
        this.nums = nums;
        dfs(0);
        return res;
    }

    private void dfs(int i) {
        if (i >= nums.length) {
            res.add(new ArrayList<>(subset));
            return;
        }

        subset.add(nums[i]);
        dfs(i + 1);

        subset.remove(subset.size() - 1);
        dfs(i + 1);
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    nums1 = [1, 2, 3]
    print("Test 1:")
    print(f"Input: {nums1}")
    print(f"Result: {solution.subsets(nums1)}")
    print("-----------------")

    # nums2 = [0]
    # print("Test 2:")
    # print(f"Input: {nums2}")
    # print(f"Result: {solution.subsets(nums2)}")
    # print("-----------------")

    # nums3 = []
    # print("Test 3:")
    # print(f"Input: {nums3}")
    # print(f"Result: {solution.subsets(nums3)}")
    # print("-----------------")