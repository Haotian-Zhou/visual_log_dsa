import heapq
from typing import List


class Solution:
    def topKFrequent(self, nums: List[int], k: int) -> List[int]:
        print('nums: ')
        print(nums)
        print(f'k : {k}')
        # Store the frequency of each number.
        # Example: [1, 1, 1, 2, 2, 3] -> {1: 3, 2: 2, 3: 1}
        map_ = {}

        for e in nums:
            map_[e] = map_.get(e, 0) + 1
        print('map_:')
        print(map_)

        # Create a min-heap.
        # Each element is stored as (frequency, number).
        # The smallest frequency will always be at the top.
        pri_que = []

        # Add each number and its frequency to the heap.
        for (key, freq) in map_.items():
            print('---for start')
            print(f'key: {key} ; freq: {freq}')
            heapq.heappush(pri_que, (freq, key))
            print(f'heappush: {(freq, key)}')
            print('pri_que: ')
            print(pri_que)
            print_heap(pri_que)

            # Keep the heap size at most k.
            # If it becomes larger than k, remove the element
            # with the smallest frequency.
            if len(pri_que) > k:
                print('len(pri_que) > k')
                heapq.heappop(pri_que)
                print('heappop')
                print_heap(pri_que)
            print('---for end')

        # The heap now contains the k most frequent numbers.
        # Create the result array with size k.
        result = [0] * k
        print('result:')
        print(result)

        # Remove elements from the heap one at a time.
        # Since this is a min-heap, the least frequent of the
        # remaining elements comes out first.
        #
        # Filling the result from right to left gives us the
        # elements in decreasing order of frequency.
        for i in range(k - 1, -1, -1):
            print('---start for')
            print('before heappop')
            print_heap(pri_que)
            result[i] = heapq.heappop(pri_que)[1]
            print('result:')
            print(result)

            print('after heappop')
            print_heap(pri_que)
            print('---end for')


        print('final result:')
        print(result)
        return result

"""
// Java Solution
import java.util.*;

class Solution {
    public int[] topKFrequent(int[] nums, int k) {
        Map<Integer, Integer> map = new HashMap<>();
        for (int num : nums) {
            map.put(num, map.getOrDefault(num, 0) + 1);
        }

        // Min-heap ordered by (freq, key), same as Python's tuple comparison
        PriorityQueue<int[]> priQ = new PriorityQueue<>((a, b) ->
            a[0] != b[0] ? Integer.compare(a[0], b[0]) : Integer.compare(a[1], b[1])
        );

        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            priQ.offer(new int[]{entry.getValue(), entry.getKey()});
            if (priQ.size() > k) {
                priQ.poll();
            }
        }

        int[] res = new int[k];
        for (int i = k - 1; i >= 0; i--) {
            res[i] = priQ.poll()[1];
        }
        return res;
    }
}

"""

def main():
    # heap = [1, 3, 2, 7, 6, 5, 4] 
    # print_heap(heap)

    solution = Solution()

    # # Normal case: 1 appears 3 times and 2 appears 2 times.
    # nums1 = [1, 1, 1, 2, 2, 3]
    # print(f"Test 1: {solution.topKFrequent(nums1, 2)}")    # [1, 2]
    # print("-----------------")

    # # Normal case with negative numbers.
    # nums2 = [-1, -1, -1, 2, 2, 3]
    # print(f"Test 2: {solution.topKFrequent(nums2, 2)}")    # [-1, 2]
    # print("-----------------")

    # # Boundary case: k = 1, so only the most frequent number is needed.
    # nums3 = [4, 4, 4, 5, 5, 6]
    # print(f"Test 3: {solution.topKFrequent(nums3, 1)}")    # [4]
    # print("-----------------")

    # # Boundary case: k equals the number of unique elements.
    # nums4 = [1, 2, 3, 4]
    # print(f"Test 4: {solution.topKFrequent(nums4, 4)}")    # [1, 2, 3, 4]
    # print("-----------------")

    # # Edge case: all elements are the same.
    # nums5 = [7, 7, 7, 7, 7]
    # print(f"Test 5: {solution.topKFrequent(nums5, 1)}")    # [7]
    # print("-----------------")

    # Normal case with different frequencies.
    nums6 = [5, 5, 5, 6, 6, 7, 8, 8, 8, 8]
    print(f"Test 6: {solution.topKFrequent(nums6, 2)}")    # [8, 5]
    print("-----------------")

    # # Edge case: negative and positive numbers with equal frequencies.
    # nums7 = [-2, -2, -1, -1, 0, 0, 3]
    # print(f"Test 7: {solution.topKFrequent(nums7, 3)}")    # [-2, -1, 0]
    # print("-----------------")

    # # Boundary case: two elements with k = 2.
    # nums8 = [10, 10, 20, 20]
    # print(f"Test 8: {solution.topKFrequent(nums8, 2)}")    # [10, 20]


def print_heap(heap):
    """
    Print a Python heap list as a visual binary tree.

    Example:
        heap = [1, 3, 2, 7, 6, 5, 4]

        print_heap(heap)

    Output:

                    1
             /             \
            3               2
         /     \         /     \
        7       6       5       4
    """

    if not heap:
        print("(empty heap)")
        return

    # Number of levels in the tree
    n = len(heap)
    levels = []
    level = 0
    start = 0

    while start < n:
        count = 2 ** level
        levels.append(heap[start:start + count])
        start += count
        level += 1

    # Width needed for the bottom level
    max_width = len(str(max(heap, key=lambda x: len(str(x)))))

    # Print each level
    for level_index, nodes in enumerate(levels):
        indent = 2 ** (len(levels) - level_index - 1) * max_width
        spacing = 2 ** (len(levels) - level_index) * max_width

        print(" " * indent, end="")

        for i, value in enumerate(nodes):
            print(str(value).center(max_width), end="")

            if i < len(nodes) - 1:
                print(" " * spacing, end="")

        print()


# Test cases
if __name__ == "__main__":
    main()