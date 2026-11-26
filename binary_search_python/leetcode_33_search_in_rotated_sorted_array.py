from typing import List


class Solution:
    def search(self, nums: List[int], target: int) -> int:
        # Initialize the left and right pointers for binary search.
        l, r = 0, len(nums) - 1
        print(*nums)
        print(*list(range(len(nums))))

        print(f'l = {l} ; r = {r}')

        # Continue searching while there is a valid search range.
        while l <= r:
            # Find the middle index.
            mid = (l + r) // 2
            print('----------------')
            print(f'l = {l} ; r = {r} ; nums[l] = {nums[l]} ; nums[r] = {nums[r]}')
            print(f'mid = {mid} ; nums[m] = {nums[mid]}')
            print(f'target = {target}')


            # If the target is found, return its index immediately.
            if target == nums[mid]:
                print('target == nums[mid]')
                print('return mid')
                return mid

            # -------------------------
            # Left sorted portion
            # -------------------------
            # If the left half is sorted...
            if nums[l] <= nums[mid]:
                print(f'nums[l] <= nums[mid] = {nums[l] <= nums[mid]}')
                print('mid in left sorted list')
                # If the target is NOT inside the sorted left half,
                # search the right half.
                if target > nums[mid] or target < nums[l]:
                    print('target > nums[mid] or target < nums[l]')
                    print('the target is NOT inside the sorted left half, search the right half')
                    print('l = mid + 1')
                    l = mid + 1
                else:
                    # Otherwise, continue searching in the left half.
                    print('not (target > nums[mid] or target < nums[l])')
                    print('the target is inside the sorted left half, search the left half')
                    print('r = mid - 1')
                    r = mid - 1

            # -------------------------
            # Right sorted portion
            # -------------------------
            else:
                print(f'nums[l] <= nums[mid] = {nums[l] <= nums[mid]}')
                print('mid in right sorted list')
                # If the target is NOT inside the sorted right half,
                # search the left half.
                if target < nums[mid] or target > nums[r]:
                    print('target < nums[mid] or target > nums[r]')
                    print('the target is NOT inside the sorted right half, search the left half')
                    print('r = mid - 1')
                    r = mid - 1
                else:
                    # Otherwise, continue searching in the right half.
                    print('not (target < nums[mid] or target > nums[r])')
                    print('the target is NOT inside the sorted right half, search the right half')
                    print('l = mid + 1')
                    l = mid + 1

        # Target was not found.
        print('return -1')
        return -1

if __name__ == "__main__":
    solution = Solution()

    # # Test 1: Target found in rotated array.
    # nums1 = [4, 5, 6, 7, 0, 1, 2]
    # print(f"Test 1: {solution.search(nums1, 0)}")    # 4
    # print("-----------------")

    # # Test 2: Target not present.
    # nums2 = [4, 5, 6, 7, 0, 1, 2]
    # print(f"Test 2: {solution.search(nums2, 3)}")    # -1
    # print("-----------------")

    # # Test 3: Single-element array, target found.
    # nums3 = [1]
    # print(f"Test 3: {solution.search(nums3, 1)}")    # 0
    # print("-----------------")

    # # Test 4: Single-element array, target not found.
    # nums4 = [1]
    # print(f"Test 4: {solution.search(nums4, 0)}")    # -1
    # print("-----------------")

    # # Test 5: Two-element rotated array, target is first element.
    # nums5 = [3, 1]
    # print(f"Test 5: {solution.search(nums5, 3)}")    # 0
    # print("-----------------")

    # # Test 6: Two-element rotated array, target is second element.
    # nums6 = [3, 1]
    # print(f"Test 6: {solution.search(nums6, 1)}")    # 1
    # print("-----------------")

    # # Test 7: Small rotated array, target at beginning.
    # nums7 = [5, 1, 3]
    # print(f"Test 7: {solution.search(nums7, 5)}")    # 0
    # print("-----------------")

    # # Test 8: Small rotated array, target at end.
    # nums8 = [5, 1, 3]
    # print(f"Test 8: {solution.search(nums8, 3)}")    # 2
    # print("-----------------")

    # # Test 9: Larger rotated array, target before pivot.
    # nums9 = [6, 7, 8, 1, 2, 3, 4, 5]
    # print(f"Test 9: {solution.search(nums9, 8)}")    # 2
    # print("-----------------")

    # # Test 10: Larger rotated array, target after pivot.
    # nums10 = [6, 7, 8, 1, 2, 3, 4, 5]
    # print(f"Test 10: {solution.search(nums10, 2)}")  # 4
    # print("-----------------")

    # # Test 11: Empty array.
    # nums11 = []
    # print(f"Test 11: {solution.search(nums11, 1)}")  # -1
    # print("-----------------")

    # # Test 12: Two-element sorted array.
    # nums12 = [1, 3]
    # print(f"Test 12: {solution.search(nums12, 3)}")  # 1
    # print("-----------------")

    # Test 13: Three-element rotated array.
    nums13 = [3, 5, 1]
    print(f"Test 13: {solution.search(nums13, 1)}")  # 2