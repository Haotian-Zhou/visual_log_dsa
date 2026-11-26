from typing import List


class Solution:
    def findMin(self, nums: List[int]) -> int:
        # Store the smallest value found so far.
        # Initialize it with the first element.
        print(*nums)
        print(*list(range(len(nums))))

        res = nums[0]

        # Binary search pointers.
        l, r = 0, len(nums) - 1

        print('before while init')
        print(f'l = {l} ; r = {r} ; nums[l] = {nums[l]} ; nums[r] = {nums[r]}')
        print(f'res = {res}')

        # Continue searching while the search window is valid.
        while l <= r:
            print('----------------')
            print(f'l = {l} ; r = {r} ; nums[l] = {nums[l]} ; nums[r] = {nums[r]}')

            # If the current search window is already sorted,
            # then the leftmost element is the minimum in this window.
            if nums[l] < nums[r]:
                print("nums[l] < nums[r] = True")
                print('the current search window is already sorted, the leftmost element is the minimum in this window')
                res = min(res, nums[l])
                print(f'res = {res}')
                break

            # Find the middle index.
            m = (l + r) // 2

            print(f'm = {m} ; nums[m] = {nums[m]}')

            # Update the current minimum using the middle element.
            res = min(res, nums[m])

            print(f'res = {res}')

            # If the middle element belongs to the left sorted portion,
            # then the minimum must be in the right half.
            if nums[m] >= nums[l]:
                print('nums[m] >= nums[l] = True')
                print('the middle element belongs to the left sorted portion')
                print('search right')
                l = m + 1
            else:
                # Otherwise, the minimum is in the left half.
                print('nums[m] >= nums[l] = False')
                print('the middle element belongs to the right sorted portion')
                print('search left')
                r = m - 1
                

        # Return the smallest value found.
        return res

    def findMin01(self, nums: List[int]) -> int:
        res = nums[0]
        l, r = 0, len(nums) - 1

        while l <= r:
            res = min(res, nums[l])
            m = (l + r) // 2
            if nums[m] >= nums[l]:
                l = m + 1
            else:
                r = m

        return res
    
    def findMin02(self, nums: List[int]) -> int:
        res = nums[0]
        l, r = 0, len(nums) - 1
        while l <= r:
            if nums[l] < nums[r]:
                res = min(res, nums[l])
            m = (l + r) // 2
            res = min(res, nums[m])
            if nums[m] >= nums[l]:
                l = m + 1
            else:
                r = m - 1
        return res

if __name__ == "__main__":
    solution = Solution()

    # nums1 = [3, 4, 5, 1, 2]
    # print(f"Test 1: {solution.findMin(nums1)}")    # 1
    # print("-----------------")

    # nums2 = [4, 5, 6, 7, 0, 1, 2]
    # print(f"Test 2: {solution.findMin(nums2)}")    # 0
    # print("-----------------")

    # nums3 = [11, 13, 15, 17]
    # print(f"Test 3: {solution.findMin(nums3)}")    # 11
    # print("-----------------")

    # nums4 = [2, 1]
    # print(f"Test 4: {solution.findMin(nums4)}")    # 1
    # print("-----------------")

    # nums5 = [1]
    # print(f"Test 5: {solution.findMin(nums5)}")    # 1
    # print("-----------------")

    nums6 = [5, 1, 2, 3, 4]
    print(f"Test 6: {solution.findMin(nums6)}")    # 1
    print("-----------------")

    # nums7 = [2, 3, 4, 5, 6, 7, 8, 1]
    # print(f"Test 7: {solution.findMin(nums7)}")    # 1
    # print("-----------------")

    # nums8 = [1, 2]
    # print(f"Test 8: {solution.findMin(nums8)}")    # 1
    # print("-----------------")

    # nums9 = [6, 7, 8, 9, 10, 1, 2, 3, 4, 5]
    # print(f"Test 9: {solution.findMin(nums9)}")    # 1
    # print("-----------------")

    # nums10 = [2, 3, 4, 5, 1]
    # print(f"Test 10: {solution.findMin(nums10)}")  # 1