from typing import List


class Solution:
    def threeSum(self, nums: List[int]) -> List[List[int]]:
        # Store all valid triplets here.
        res = []

        # Sorting lets us use the two-pointer technique.
        # It also puts duplicate values next to each other,
        # which makes it possible to skip duplicate triplets.
        nums.sort()

        print(f"Sorted nums: {nums}")
        print(*list(range(len(nums))))

        # Treat nums[i] as the first number of the triplet.
        for i, a in enumerate(nums):
            print(f"\nChecking i={i}, a={a}")

            # If this value is the same as the previous value,
            # skip it so we do not produce the same triplet again.
            if i > 0 and a == nums[i - 1]:
                print(f"  Skipping duplicate value a={a}")
                continue

            # l starts immediately after i.
            # r starts at the end of the array.
            # We move these two pointers toward each other.
            l, r = i + 1, len(nums) - 1

            print(f"  Starting pointers: l={l}, r={r}")

            while l < r:
                # Calculate the sum of the three current values.
                threeSum = a + nums[l] + nums[r]

                print(
                    f"  l={l}, r={r} | "
                    f"values=({a}, {nums[l]}, {nums[r]}) | "
                    f"sum={threeSum}"
                )

                # Because the array is sorted:
                # - If the sum is too large, move r left to use a smaller value.
                if threeSum > 0:
                    print("    Sum > 0, moving r left")
                    r -= 1

                # If the sum is too small, move l right to use a larger value.
                elif threeSum < 0:
                    print("    Sum < 0, moving l right")
                    l += 1

                # The sum is exactly zero, so we found a valid triplet.
                else:
                    print(
                        f"    Found triplet: "
                        f"[{a}, {nums[l]}, {nums[r]}]"
                    )

                    res.append([a, nums[l], nums[r]])

                    # Move l forward so we can search for another triplet.
                    print("    Moving l right to find next triplet")
                    l += 1

                    # Skip duplicate values at the left pointer.
                    # This prevents adding the same triplet again.
                    while nums[l] == nums[l - 1] and l < r:
                        print(f"    Skipping duplicate nums[{l}]={nums[l]}")
                        print("    Moving l right")
                        l += 1
            if l >= r:
                print(f"  Pointers crossed: l={l}, r={r}, moving to next i")

            print(f"  Results so far: {res}")

        print(f"\nFinal result: {res}")
        return res


if __name__ == "__main__":
    solution = Solution()

    # nums1 = [-1, 0, 1, 2, -1, -4]
    # print(f"Test 1: {solution.threeSum(nums1)}")  # [[-1, -1, 2], [-1, 0, 1]]
    # print("-----------------")

    # nums2 = [0, 0, 0, 0]
    # print(f"Test 2: {solution.threeSum(nums2)}")  # [[0, 0, 0]]
    # print("-----------------")

    # nums3 = [3, -2, 1, 0, -1, 2, -3]
    # print(f"Test 3: {solution.threeSum(nums3)}")  # [[-3, 0, 3], [-3, 1, 2], [-2, -1, 3], [-2, 0, 2], [-1, 0, 1]]
    # print("-----------------")

    # nums4 = []
    # print(f"Test 4: {solution.threeSum(nums4)}")  # []
    # print("-----------------")

    # nums5 = [5]
    # print(f"Test 5: {solution.threeSum(nums5)}")  # []
    # print("-----------------")

    # nums6 = [-5, -4, -3, -2, -1]
    # print(f"Test 6: {solution.threeSum(nums6)}")  # []
    # print("-----------------")

    # nums7 = [-10, -5, 0, 5, 10]
    # print(f"Test 7: {solution.threeSum(nums7)}")  # [[-10, 0, 10], [-5, 0, 5]]
    # print("-----------------")

    # # Test 8:
    # # After finding [-1, 0, 1], l moves through duplicate 0s.
    # # This makes the duplicate-skipping while loop execute multiple times.
    # nums8 = [-1, 0, 0, 0, 1]
    # print(f"Test 8: {solution.threeSum(nums8)}")
    # # Expected: [[-1, 0, 1]]
    # print("-----------------")

    # Test 9:
    # Many duplicate 0s.
    # After finding [0, 0, 0], the left pointer encounters more 0s.
    # This is useful for watching the duplicate-skipping logic closely.
    nums9 = [0, 0, 0, 0, 0, 0]
    print(f"Test 9: {solution.threeSum(nums9)}")
    # Expected: [[0, 0, 0]]
    print("-----------------")

    # # Test 10:
    # # Several repeated values appear after a valid triplet.
    # # This gives the duplicate-skipping loop a chance to move l
    # # through several equal values while l is still less than r.
    # nums10 = [-2, 0, 0, 0, 0, 2, 2, 2]
    # print(f"Test 10: {solution.threeSum(nums10)}")
    # # Expected: [[-2, 0, 2]]
    # print("-----------------")