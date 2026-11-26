from typing import List


class Solution:
    def findDuplicate(self, nums: List[int]) -> int:
        # Classic algorithm: Floyd's Cycle Detection (Tortoise and Hare).
        #
        # The idea is to treat the array like a linked list:
        # nums[index] tells us which index to visit next.
        #
        # The duplicate number causes a cycle in this structure.
        # The slow pointer moves one step at a time, while the fast
        # pointer moves two steps at a time. They will eventually meet
        # somewhere inside the cycle.

        slow, fast = 0, 0

        print(f"nums = {nums}")
        print(f"Start: slow = {slow}, fast = {fast}")
        print("\n--- Phase 1: Find the meeting point ---")

        while True:
            # Move slow by one step.
            slow = nums[slow]

            # Move fast by two steps.
            fast = nums[nums[fast]]

            print(f"slow -> {slow}, fast -> {fast}")

            # If both pointers are at the same value,
            # they have met inside the cycle.
            if slow == fast:
                print(f"Pointers met at {slow}")
                break

        # Start a second pointer from the beginning.
        # One pointer is at the meeting point and the other is at 0.
        slow2 = 0

        print("\n--- Phase 2: Find the duplicate ---")
        print(f"Start: slow = {slow}, slow2 = {slow2}")

        while True:
            # Move both pointers one step at a time.
            slow = nums[slow]
            slow2 = nums[slow2]

            print(f"slow -> {slow}, slow2 -> {slow2}")

            # When they meet again, that meeting value is
            # the duplicate number.
            if slow == slow2:
                print(f"Duplicate found: {slow}")
                return slow


"""
// Java Solution
class Solution {
    public int findDuplicate(int[] nums) {
        int slow, fast = 0;

        while (true) {
            slow = nums[slow];
            fast = nums[nums[fast]];

            if (slow == fast) {
                break;
            }
        }

        int slow2 = 0;

        while (true) {
            slow = nums[slow];
            slow2 = nums[slow2];

            if (slow == slow2) {
                return slow;
            }
        }
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    nums1 = [1, 3, 4, 2, 2]
    print(f"Test 1: {solution.findDuplicate(nums1)}")  # 2
    print("-----------------")

    # nums2 = [3, 1, 3, 4, 2]
    # print(f"Test 2: {solution.findDuplicate(nums2)}")  # 3
    # print("-----------------")

    # nums3 = [1, 1]
    # print(f"Test 3: {solution.findDuplicate(nums3)}")  # 1
    # print("-----------------")

    # nums4 = [2, 5, 9, 6, 9, 3, 8, 9, 7, 1]
    # print(f"Test 4: {solution.findDuplicate(nums4)}")  # 9
    # print("-----------------")