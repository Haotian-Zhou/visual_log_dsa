from typing import List

class Solution:
    def permute(self, nums: List[int]) -> List[List[int]]:
        # Classic pattern: Recursion / Divide and Conquer.
        # The idea is to first generate all permutations of nums[1:].
        # Then take nums[0] and insert it into every possible position
        # of each smaller permutation.
        #
        # Example:
        # nums = [1, 2, 3]
        #
        # First solve [2, 3] -> [[2, 3], [3, 2]]
        # Then insert 1 into every possible position:
        #
        # [2, 3] -> [1, 2, 3], [2, 1, 3], [2, 3, 1]
        # [3, 2] -> [1, 3, 2], [3, 1, 2], [3, 2, 1]
        #
        # Time complexity: O(n! * n^2)
        # Space complexity: O(n! * n)
        #
        # These were the original complexity notes from the screenshot:
        # n! * n^2
        # n! * n

        # Base case:
        # If there are no numbers left, there is exactly one permutation:
        # the empty permutation [].
        #
        # We return [[]] rather than [] because the recursive step needs
        # one empty permutation into which it can insert a number.
        if len(nums) == 0:
            print("Base case reached: nums = []")
            print("Returning: [[]]")
            return [[]]

        # Recursively generate all permutations except the first number.
        #
        # Example:
        # nums = [1, 2, 3]
        # nums[1:] = [2, 3]

        print(f"Recursively calling permute on nums[1:]: {nums[1:]}")
        perms = self.permute(nums[1:])
        print(f"finished recursive call for nums[1:]: {nums[1:]}")

        print(f"\nCurrent nums: {nums}")
        print(f"Permutations of nums[1:]: {perms}")
        print(f"Now inserting nums[0] = {nums[0]}")

        # This will store the new permutations after inserting nums[0].
        res = []

        # Go through every permutation generated from nums[1:].
        for p in perms:
            print(f"\n  Current permutation: {p}")

            # There are len(p) + 1 possible positions where nums[0]
            # can be inserted.
            #
            # For example, if p = [2, 3], the possible positions are:
            # index 0 -> [1, 2, 3]
            # index 1 -> [2, 1, 3]
            # index 2 -> [2, 3, 1]
            for i in range(len(p) + 1):
                print(f"    Trying insertion index i = {i}")

                # Make a copy so that the original permutation p
                # is not modified.
                p_copy = p.copy()

                # Insert nums[0] at position i.
                p_copy.insert(i, nums[0])

                print(f"    After inserting {nums[0]} at index {i}: {p_copy}")

                # Add the newly created permutation to the result.
                res.append(p_copy)

        print(f"\nFinished nums = {nums}")
        print(f"Result: {res}")

        return res


"""
// Java Solution
class Solution {
    public List<List<Integer>> permute(List<Integer> nums) {
        if (nums.size() == 0) {
            return new ArrayList<>(Arrays.asList(new ArrayList<>()));
        }

        List<List<Integer>> perms = permute(nums.subList(1, nums.size()));
        List<List<Integer>> res = new ArrayList<>();

        for (List<Integer> p : perms) {
            for (int i = 0; i < p.size() + 1; i++) {
                List<Integer> pCopy = new ArrayList<>(p);
                pCopy.add(i, nums.get(0));
                res.add(pCopy);
            }
        }

        return res;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    nums1 = [1, 2, 3]
    print("\n========== Test 1 ==========")
    print(f"Input: {nums1}")
    print(f"Output: {solution.permute(nums1)}")
    print("-----------------------------")

    # nums2 = [0, 1]
    # print("\n========== Test 2 ==========")
    # print(f"Input: {nums2}")
    # print(f"Output: {solution.permute(nums2)}")
    # print("-----------------------------")

    # nums3 = [1]
    # print("\n========== Test 3 ==========")
    # print(f"Input: {nums3}")
    # print(f"Output: {solution.permute(nums3)}")
    # print("-----------------------------")