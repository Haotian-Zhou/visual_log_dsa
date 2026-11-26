from typing import List


class Solution:
    def subsetsWithDup(self, nums: List[int]) -> List[List[int]]:
        # Classic algorithm: Backtracking.
        #
        # We build each subset one element at a time.
        # At every index, there are two choices:
        # 1. Include nums[i] in the current subset.
        # 2. Do not include nums[i].
        #
        # Because this is "Subsets II", nums may contain duplicates.
        # We sort nums first so that duplicate values are next to each other.
        # Then, when we choose NOT to include nums[i], we skip over
        # consecutive duplicate values to avoid generating the same subset
        # more than once.
        res = []

        # Sorting puts duplicate values next to each other.
        # Example: [2, 1, 2] -> [1, 2, 2]
        nums.sort()

        print(f"Sorted nums: {nums}")
        print()

        def backtrack(i, subset):
            # If we have processed every number, the current subset
            # is one complete valid answer.
            if i == len(nums):
                # Use [:] to make a copy of the current subset.
                # This is important because 'subset' will continue
                # changing during backtracking.
                res.append(subset[:])

                print(f"Reached end -> add subset: {subset}")
                print(f"Current results: {res}")
                print()

                return

            print(f"backtrack(i={i}, subset={subset})")
            print(f"  Current value: nums[{i}] = {nums[i]}")

            # ---------------------------------------------------------
            # Choice 1: Include nums[i]
            # ---------------------------------------------------------
            # Add nums[i] to the current subset.
            print(f"  INCLUDE nums[{i}] = {nums[i]}")
            subset.append(nums[i])

            # Continue building the subset using the next index.
            backtrack(i + 1, subset)

            # Undo the previous choice.
            # This is the "backtrack" step.
            subset.pop()

            print(f"  BACKTRACK i = {i} -> remove {nums[i]}, subset becomes {subset}")

            # ---------------------------------------------------------
            # Choice 2: Do NOT include nums[i]
            # ---------------------------------------------------------
            #
            # Since nums is sorted, duplicates are next to each other.
            #
            # Example:
            # nums = [1, 2, 2]
            #
            # If we decide not to use the first 2, we also skip the
            # second 2 at this same decision level.
            #
            # Otherwise, we could generate duplicate subsets.
            print(f"  EXCLUDE nums[{i}] = {nums[i]}")

            while i + 1 < len(nums) and nums[i] == nums[i + 1]:
                print(
                    f"    Skip duplicate: nums[{i}] = nums[{i + 1}] = {nums[i]}"
                )
                i += 1

            # Continue from the next non-duplicate value.
            backtrack(i + 1, subset)

        # Start backtracking from index 0 with an empty subset.
        backtrack(0, [])

        print(f"Final results: {res}")
        return res


"""
// Java Solution
class Solution {
    private List<List<Integer>> res;
    private int[] nums;

    public List<List<Integer>> subsetsWithDup(int[] nums) {
        res = new ArrayList<>();
        this.nums = nums;

        Arrays.sort(nums);

        backtrack(0, new ArrayList<>());

        return res;
    }

    private void backtrack(int i, List<Integer> subset) {
        if (i == nums.length) {
            res.add(new ArrayList<>(subset));
            return;
        }

        subset.add(nums[i]);
        backtrack(i + 1, subset);
        subset.remove(subset.size() - 1);

        while (i + 1 < nums.length && nums[i] == nums[i + 1]) {
            i += 1;
        }

        backtrack(i + 1, subset);
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # nums1 = [1, 2, 2]
    # print("========== Test 1 ==========")
    # print(f"Input: {nums1}")
    # print(f"Answer: {solution.subsetsWithDup(nums1)}")
    # print("-----------------------------")

    # nums2 = [0]
    # print("========== Test 2 ==========")
    # print(f"Input: {nums2}")
    # print(f"Answer: {solution.subsetsWithDup(nums2)}")
    # print("-----------------------------")

    # nums3 = [4, 4, 4, 1, 4]
    # print("========== Test 3 ==========")
    # print(f"Input: {nums3}")
    # print(f"Answer: {solution.subsetsWithDup(nums3)}")
    # print("-----------------------------")

    nums4 = [1, 2, 2, 3]
    print("========== Test 4 ==========")
    print(f"Input: {nums4}")
    print(f"Answer: {solution.subsetsWithDup(nums4)}")
    print("-----------------------------")