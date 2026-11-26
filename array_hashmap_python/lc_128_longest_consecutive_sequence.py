from typing import List


class Solution:
    def longestConsecutive(self, nums: List[int]) -> int:
        print()
        print("========================================")
        print(f"Input: {nums}")

        # Convert the list to a set so we can check whether a number
        # exists in O(1) average time.
        numSet = set(nums)

        print(f"Set:   {numSet}")
        print()

        # Keep track of the longest consecutive sequence found so far.
        longest = 0

        # Check every unique number in the set.
        for num in numSet:
            print(f"Checking num = {num}")

            # Only start counting when 'num' is the first number
            # in a consecutive sequence.
            # If (num - 1) exists, then 'num' is not the start.
            if (num - 1) not in numSet:
                print(f"  {num - 1} is NOT in the set")
                print(f"  -> {num} is the START of a sequence")

                # Start the sequence with the current number.
                length = 1

                print(f"  Starting length = {length}")

                # Keep checking for the next consecutive number.
                # For example, if num = 3, check 4, then 5, then 6, etc.
                while (num + length) in numSet:
                    print(f"  Found {num + length}")

                    length += 1

                    print(f"  -> length is now {length}")

                print(f"  Sequence starting at {num} has length {length}")

                # Update the longest sequence length if this sequence
                # is longer than the previous best.
                old_longest = longest
                longest = max(length, longest)

                print(f"  longest: {old_longest} -> {longest}")

            else:
                print(f"  {num - 1} IS in the set")
                print(f"  -> {num} is NOT the start, so skip it")

            print("----------------------------------------")

        # Return the length of the longest consecutive sequence.
        print(f"Final answer: {longest}")
        print("========================================")
        print()

        return longest


if __name__ == "__main__":
    solution = Solution()

    # # Test 1: Standard case with a consecutive sequence in the middle.
    # nums1 = [100, 4, 200, 1, 3, 2]
    # print(f"Test 1: {solution.longestConsecutive(nums1)}")  # 4
    # print("-----------------")

    # # Test 2: Multiple consecutive sequences; the longest has length 9.
    # nums2 = [0, 3, 7, 2, 5, 8, 4, 6, 0, 1]
    # print(f"Test 2: {solution.longestConsecutive(nums2)}")  # 9
    # print("-----------------")

    # # Test 3: No consecutive numbers, so the longest sequence has length 1.
    # nums3 = [10, 20, 30, 40]
    # print(f"Test 3: {solution.longestConsecutive(nums3)}")  # 1
    # print("-----------------")

    # # Test 4: Empty input.
    # nums4 = []
    # print(f"Test 4: {solution.longestConsecutive(nums4)}")  # 0
    # print("-----------------")

    # # Test 5: A single number.
    # nums5 = [5]
    # print(f"Test 5: {solution.longestConsecutive(nums5)}")  # 1
    # print("-----------------")

    # # Test 6: Duplicate numbers should not affect the sequence length.
    # nums6 = [1, 2, 2, 3, 3, 4, 4]
    # print(f"Test 6: {solution.longestConsecutive(nums6)}")  # 4
    # print("-----------------")

    # # Test 7: Negative numbers forming a consecutive sequence.
    # nums7 = [-3, -2, -1, 0, 1]
    # print(f"Test 7: {solution.longestConsecutive(nums7)}")  # 5
    # print("-----------------")

    # Test 8: Consecutive numbers at the boundary of integer values.
    nums8 = [-5, -4, -3, 10, 11, 12]
    print(f"Test 8: {solution.longestConsecutive(nums8)}")  # 3
    print("-----------------")

    # # Test 9: The entire input forms one consecutive sequence.
    # nums9 = [1, 2, 3, 4, 5, 6, 7]
    # print(f"Test 9: {solution.longestConsecutive(nums9)}")  # 7
    # print("-----------------")

    # # Test 10: A long sequence mixed with unrelated numbers and duplicates.
    # nums10 = [9, 1, 4, 7, 3, 2, 6, 8, 5, 5, 10, 50]
    # print(f"Test 10: {solution.longestConsecutive(nums10)}")  # 10
    # print("-----------------")
