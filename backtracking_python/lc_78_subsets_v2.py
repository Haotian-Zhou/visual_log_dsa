from typing import List


class Solution:
    def subsets(self, nums: List[int]) -> List[List[int]]:
        # Classic algorithm: Backtracking.
        #
        # The main idea is to make a decision for each remaining number:
        # 1. Include the number in the current subset.
        # 2. Recursively explore the next numbers.
        # 3. Remove the number (backtrack) so we can try another choice.
        #
        # Every time backtrack() is called, current_subset represents
        # one valid subset, so we add a copy of it to result.

        result = []

        def backtrack(start_index, current_subset):
            print(f"backtrack called with start_index={start_index}, current_subset={current_subset}")
            # Record the subset formed so far.
            #
            # list(current_subset) creates a copy because current_subset
            # will later be changed by append() and pop().
            result.append(list(current_subset))

            print(f"  Record subset: {current_subset}")

            # Explore decisions for all remaining elements.
            for i in range(start_index, len(nums)):
                print(
                    f"  Choose nums[{i}] = {nums[i]} "
                    f"(start_index={start_index})"
                )

                current_subset.append(nums[i])      # Include nums[i]

                print(f"    After append: {current_subset}")

                # Recursively build subsets using elements after i.
                # i + 1 prevents us from using the same element again
                # and keeps the elements in their original order.
                backtrack(i + 1, current_subset)

                # Undo the previous choice.
                # This is the "backtracking" step that allows us to
                # try the next possible element.
                current_subset.pop()

                print(f"    After pop/backtrack i={i} : {current_subset}")
                print(f"     current for loop with start_index={start_index}")

        print(f"Input: {nums}")
        print("Start backtracking...")

        backtrack(0, [])

        print(f"Final result: {result}")

        return result


"""
// Java Solution
class Solution {
    public List<List<Integer>> subsets(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();

        backtrack(0, new ArrayList<>(), nums, result);

        return result;
    }

    private void backtrack(
        int startIndex,
        List<Integer> currentSubset,
        int[] nums,
        List<List<Integer>> result
    ) {
        result.add(new ArrayList<>(currentSubset));

        for (int i = startIndex; i < nums.length; i++) {
            currentSubset.add(nums[i]);
            backtrack(i + 1, currentSubset, nums, result);
            currentSubset.remove(currentSubset.size() - 1);
        }
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    nums1 = [1, 2, 3]
    print(f"Test 1: {solution.subsets(nums1)}")
    # Expected:
    # [[], [1], [1, 2], [1, 2, 3], [1, 3], [2], [2, 3], [3]]
    print("-----------------")

    # nums2 = [0]
    # print(f"Test 2: {solution.subsets(nums2)}")
    # # Expected:
    # # [[], [0]]
    # print("-----------------")

    # nums3 = [1, 2]
    # print(f"Test 3: {solution.subsets(nums3)}")
    # # Expected:
    # # [[], [1], [1, 2], [2]]
    # print("-----------------")