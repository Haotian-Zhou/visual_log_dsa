from typing import List


class Solution:
    def productExceptSelf(self, nums: List[int]) -> List[int]:

        print('nums:')
        print(*nums)
        print(*list(range(len(nums))))
        # Create a result array initialized with 1s.
        # Each position will eventually contain the product
        # of all numbers except nums[i].
        res = [1] * len(nums)
        print('res init:')
        print(*res)
        print(*list(range(len(res))))
        # -------------------------
        # First pass: Prefix products
        # -------------------------
        # prefix stores the product of all elements to the
        # LEFT of the current index.
        prefix = 1
        prefix_visual = [-100] * len(nums)

        for i in range(len(nums)):
            # Store the product of everything to the left of nums[i].
            res[i] = prefix

            # Include the current number in the prefix product
            # for the next iteration.
            prefix *= nums[i]
            prefix_visual[i] = prefix

        print('prefix_visual:')
        print(*prefix_visual)
        print(*list(range(len(prefix_visual))))
        print('res after prefix:')
        print(*res)
        print(*list(range(len(res))))
        # -------------------------
        # Second pass: Postfix products
        # -------------------------
        # postfix stores the product of all elements to the
        # RIGHT of the current index.
        postfix = 1
        postfix_visual = [-100] * len(nums)
        res_without_prefix = [1] * len(nums)

        # Traverse the array from right to left.
        for i in range(len(nums) - 1, -1, -1):
            res_without_prefix[i] = postfix

            # Multiply the existing prefix product by the
            # product of everything to the right.
            res[i] *= postfix

            # Include the current number in the postfix product
            # for the next iteration.
            postfix *= nums[i]
            postfix_visual[i] = postfix

        print('postfix_visual:')
        print(*postfix_visual)
        print(*list(range(len(postfix_visual))))

        print('res_without_prefix:')
        print(*res_without_prefix)
        print(*list(range(len(res_without_prefix))))
        print('---')
        print('res after postfix:')
        print(*res)
        print(*list(range(len(res))))

        # At this point, each res[i] contains:
        # (product of everything to the left)
        # * (product of everything to the right)


        return res


# Test cases
if __name__ == "__main__":
    solution = Solution()

    # Test 1: Normal case with positive numbers
    nums1 = [1, 2, 3, 4]
    print(f"Test 1: {solution.productExceptSelf(nums1)}")    # [24, 12, 8, 6]
    print("-----------------")

    # # Test 2: Contains a single zero
    # nums2 = [1, 2, 0, 4]
    # print(f"Test 2: {solution.productExceptSelf(nums2)}")    # [0, 0, 8, 0]
    # print("-----------------")

    # # Test 3: Contains two zeros
    # nums3 = [0, 1, 0, 3]
    # print(f"Test 3: {solution.productExceptSelf(nums3)}")    # [0, 0, 0, 0]
    # print("-----------------")

    # # Test 4: Negative numbers
    # nums4 = [-1, 1, 0, -3, 3]
    # print(f"Test 4: {solution.productExceptSelf(nums4)}")    # [0, 0, 9, 0, 0]
    # print("-----------------")

    # # Test 5: Array containing only negative numbers
    # nums5 = [-1, -2, -3, -4]
    # print(f"Test 5: {solution.productExceptSelf(nums5)}")    # [-24, -12, -8, -6]
    # print("-----------------")

    # # Test 6: Boundary case with the minimum valid array size
    # nums6 = [5, 7]
    # print(f"Test 6: {solution.productExceptSelf(nums6)}")    # [7, 5]
    # print("-----------------")

    # # Test 7: Single-element array
    # nums7 = [10]
    # print(f"Test 7: {solution.productExceptSelf(nums7)}")    # [1]
    # print("-----------------")

    # # Test 8: Includes negative numbers and zero
    # nums8 = [-2, 0, 4, -1]
    # print(f"Test 8: {solution.productExceptSelf(nums8)}")    # [0, -8, 0, 0]
    # print("-----------------")