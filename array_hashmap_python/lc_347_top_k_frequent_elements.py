from typing import List


class Solution:
    def topKFrequent(self, nums: List[int], k: int) -> List[int]:
        print(*nums)
        print(*list(range(len(nums))))
        # Dictionary to store the frequency (count) of each number.
        count = {}

        # Create a list of buckets where the index represents
        # the frequency of a number.
        #
        # The maximum possible frequency is len(nums), so we need
        # len(nums) + 1 buckets (indices 0 through len(nums)).
        freq = [[] for i in range(len(nums) + 1)]
        print('init freq:')
        print(freq)

        # Count how many times each number appears in nums.
        for n in nums:
            count[n] = 1 + count.get(n, 0)

        print('count:')
        print(count)

        # Put each number into the bucket corresponding to its frequency.
        #
        # For example, if n appears 3 times, it is placed in freq[3].
        for n, c in count.items():
            freq[c].append(n)

        print('filled freq')
        print(freq)

        # Store the final top-k frequent elements here.
        res = []

        # Start from the highest-frequency bucket and work down to
        # the lowest-frequency bucket.
        for i in range(len(freq) - 1, 0, -1):
            print('---for i iteration')
            print(f'i = {i}')
            print('freq[i]:')
            print(freq[i])
            # There may be multiple numbers with the same frequency.
            for n in freq[i]:
                print('---for n iteration')
                res.append(n)

                print('res:')
                print(res)

                # Once we have collected k elements, we are done.
                if len(res) == k:
                    print('len(res) == k IS True, return res')
                    return res
                print('---end for n')
            print('---end for i')


if __name__ == "__main__":
    solution = Solution()

    # Test 1: Normal case with several different frequencies.
    nums1 = [1, 1, 1, 2, 2, 3]
    k1 = 2
    print(f"Test 1: {solution.topKFrequent(nums1, k1)}")    # [1, 2]
    print("-----------------")

    # # Test 2: Only one element in the array.
    # nums2 = [1]
    # k2 = 1
    # print(f"Test 2: {solution.topKFrequent(nums2, k2)}")    # [1]
    # print("-----------------")

    # # Test 3: All elements are unique.
    # # Since all frequencies are equal, the bucket order follows
    # # the order in which the numbers were inserted into the count dictionary.
    # nums3 = [1, 2, 3, 4]
    # k3 = 2
    # print(f"Test 3: {solution.topKFrequent(nums3, k3)}")    # [1, 2]
    # print("-----------------")

    # # Test 4: One element is clearly the most frequent.
    # nums4 = [5, 5, 5, 6, 6, 7]
    # k4 = 1
    # print(f"Test 4: {solution.topKFrequent(nums4, k4)}")    # [5]
    # print("-----------------")

    # # Test 5: k equals the number of unique elements.
    # nums5 = [4, 4, 1, 1, 2, 3]
    # k5 = 4
    # print(f"Test 5: {solution.topKFrequent(nums5, k5)}")    # [4, 1, 2, 3]
    # print("-----------------")

    # # Test 6: Negative numbers are also valid elements.
    # nums6 = [-1, -1, -2, -2, -2, 3]
    # k6 = 2
    # print(f"Test 6: {solution.topKFrequent(nums6, k6)}")    # [-2, -1]
    # print("-----------------")

    # # Test 7: Boundary case where every element is the same.
    # nums7 = [7, 7, 7, 7, 7]
    # k7 = 1
    # print(f"Test 7: {solution.topKFrequent(nums7, k7)}")    # [7]
    # print("-----------------")

    # # Test 8: Two elements have the highest frequency.
    # nums8 = [1, 1, 2, 2, 2, 3, 3, 3]
    # k8 = 2
    # print(f"Test 8: {solution.topKFrequent(nums8, k8)}")    # [2, 3]
    # print("-----------------")