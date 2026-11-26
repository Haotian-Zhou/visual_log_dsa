import heapq
from typing import List


# Print-only helper: shows the heap as a list and as a binary tree.
# It does NOT take part in the solution logic; it only displays the state.
def print_heap(heap: List[int]) -> None:
    """
    Print a Python heap list as a visual binary tree (print-only helper).

    Example:
        print_heap([1, 3, 2, 7, 6, 5, 4])

    Output:
        heap as list: [1, 3, 2, 7, 6, 5, 4]
                 1
           3           2
        7     6     5     4
    """

    if not heap:
        print("(empty heap)")
        return

    print(f"heap as list: {heap}")

    # Split the list into tree levels: 1 node, then 2, then 4, ...
    n = len(heap)
    levels = []
    level = 0
    start = 0

    while start < n:
        count = 2 ** level
        levels.append(heap[start:start + count])
        start += count
        level += 1

    # Every value is printed inside a cell of the same width
    cell = max(len(str(x)) for x in heap) + 2

    # Print each level, centring each parent above its two children
    for level_index, nodes in enumerate(levels):
        indent = (2 ** (len(levels) - level_index - 1) - 1) * cell
        spacing = (2 ** (len(levels) - level_index) - 1) * cell

        print(" " * indent, end="")

        for i, value in enumerate(nodes):
            print(str(value).center(cell), end="")

            if i < len(nodes) - 1:
                print(" " * spacing, end="")

        print()


# Classic algorithm/pattern: Min-Heap of size K (a "Top K Elements" pattern).
#
# Main idea:
#   A min-heap always keeps its SMALLEST value at index 0.
#   If we keep only the K largest numbers seen so far inside a min-heap,
#   then the smallest number in that heap is exactly the Kth largest overall.
#
# Why it works for this problem:
#   Numbers keep arriving one at a time (a stream), and after each one we
#   need the Kth largest. Anything smaller than the K largest numbers can
#   never become the answer again, so we can safely throw it away.
#   That keeps the heap small (size K), so each add() costs only O(log K).
class KthLargest:

    def __init__(self, k: int, nums: List[int]):
        print(f"[init] k = {k}, nums = {nums}")

        # minHeap with K largest integers
        # Note: self.minHeap points to the same list as nums,
        # so the heap is built in place on that list.
        self.minHeap, self.k = nums, k

        # Rearrange the list so it follows the min-heap rule:
        # every parent is <= its children, so the smallest is at index 0.
        heapq.heapify(self.minHeap)
        print("[init] after heapify:")
        print_heap(self.minHeap)

        # Keep removing the smallest value until only K values remain.
        # The values removed are too small to ever be the Kth largest.
        while len(self.minHeap) > k:
            print(f"[init] heap size {len(self.minHeap)} > k ({k}) "
                  f"-> remove smallest value {self.minHeap[0]}")
            heapq.heappop(self.minHeap)
            print_heap(self.minHeap)

        print(f"[init] done, heap now holds the {len(self.minHeap)} largest value(s):")
        print_heap(self.minHeap)
        print()

    def add(self, val: int) -> int:
        print(f"[add] new value = {val}")

        # Put the new value into the heap. The heap re-orders itself
        # so the smallest value is still at index 0.
        heapq.heappush(self.minHeap, val)
        print(f"[add] after pushing {val}:")
        print_heap(self.minHeap)

        # If we now have more than K values, the smallest one is no longer
        # among the K largest, so we remove it.
        if len(self.minHeap) > self.k:
            print(f"[add] heap size {len(self.minHeap)} > k ({self.k}) "
                  f"-> remove smallest value {self.minHeap[0]}")
            heapq.heappop(self.minHeap)
            print("[add] after removing:")
            print_heap(self.minHeap)
        else:
            print(f"[add] heap size {len(self.minHeap)} <= k ({self.k}) "
                  f"-> nothing to remove")

        # The top of the min-heap is the smallest of the K largest values,
        # which is the Kth largest value in the stream.
        print(f"[add] kth largest = top of heap = {self.minHeap[0]}")
        return self.minHeap[0]


"""
// Java Solution
import java.util.PriorityQueue;

class KthLargest {
    private PriorityQueue<Integer> minHeap;
    private int k;

    public KthLargest(int k, int[] nums) {
        this.k = k;
        this.minHeap = new PriorityQueue<>();
        for (int num : nums) {
            minHeap.offer(num);
        }
        while (minHeap.size() > k) {
            minHeap.poll();
        }
    }

    public int add(int val) {
        minHeap.offer(val);
        if (minHeap.size() > k) {
            minHeap.poll();
        }
        return minHeap.peek();
    }
}
"""

if __name__ == "__main__":
    kthLargest1 = KthLargest(3, [4, 5, 8, 2])
    print(f"Test 1: {kthLargest1.add(3)}")    # 4
    print("-----------------")
    print(f"Test 2: {kthLargest1.add(5)}")    # 5
    print("-----------------")
    print(f"Test 3: {kthLargest1.add(10)}")   # 5
    print("-----------------")
    print(f"Test 4: {kthLargest1.add(9)}")    # 8
    print("-----------------")
    print(f"Test 5: {kthLargest1.add(4)}")    # 8
    print("-----------------")

    # kthLargest2 = KthLargest(4, [7, 7, 7, 7, 8, 3])
    # print(f"Test 6: {kthLargest2.add(2)}")    # 7
    # print("-----------------")
    # print(f"Test 7: {kthLargest2.add(10)}")   # 7
    # print("-----------------")
    # print(f"Test 8: {kthLargest2.add(9)}")    # 7
    # print("-----------------")
    # print(f"Test 9: {kthLargest2.add(9)}")    # 8
    # print("-----------------")

    # kthLargest3 = KthLargest(1, [])
    # print(f"Test 10: {kthLargest3.add(-3)}")  # -3
    # print("-----------------")
    # print(f"Test 11: {kthLargest3.add(-2)}")  # -2
    # print("-----------------")
    # print(f"Test 12: {kthLargest3.add(-4)}")  # -2
    # print("-----------------")
    # print(f"Test 13: {kthLargest3.add(0)}")   # 0
    # print("-----------------")