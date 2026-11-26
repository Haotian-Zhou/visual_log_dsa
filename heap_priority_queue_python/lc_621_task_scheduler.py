from typing import List
from collections import Counter, deque
import heapq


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


class Solution:
    def leastInterval(self, tasks: List[str], n: int) -> int:
        # each task 1 unit time
        # minimize idle time

        # ------------------------------------------------------------------
        # Classic pattern: Greedy + Max Heap (priority queue) + Queue (cooldown)
        #
        # Greedy idea: at every time unit, run the task that has the MOST
        # copies left. The most frequent tasks are the "bottleneck" because
        # they need the most cooldown gaps, so working on them first keeps
        # the CPU busy and reduces idle time.
        #
        # Max heap: Python's heapq is a MIN heap, so counts are stored as
        # NEGATIVE numbers. The smallest negative (e.g. -3) is the biggest
        # count (3), so it is popped first.
        #
        # Queue: after a task runs, it cannot run again for n time units.
        # It waits in a queue together with the time its cooldown ends.
        # Tasks enter the queue in time order, so the front of the queue is
        # always the one whose cooldown ends first (simple FIFO works).
        #
        # The clock is simulated one unit at a time until no work is left.
        # ------------------------------------------------------------------

        # Count how many times each task appears, e.g. {"A": 3, "B": 3}.
        # Task names don't matter for the answer - only the counts do.
        count = Counter(tasks)

        # Store counts as negatives so the min heap behaves like a max heap
        maxHeap = [-cnt for cnt in count.values()]
        heapq.heapify(maxHeap)

        print(f"tasks = {tasks}, n = {n}")
        print(f"task counts: {dict(count)}")
        print("Initial max heap (negative numbers: -3 means 3 copies left):")
        print_heap(maxHeap)

        time = 0
        q = deque() # pairs of [-cnt, idleTime]
        # idleTime = the time when this task's cooldown ends; at that moment
        # it goes back into the heap and can run in the next time unit.

        # Keep going while there are tasks ready to run (heap)
        # OR tasks still waiting out their cooldown (queue)
        while maxHeap or q:
            # Move the clock forward by one unit
            time += 1
            print(f"\n=== time {time} ===")
            print("  heap has a ready task -> run one" if maxHeap
                  else "  heap is empty, every task is cooling down -> CPU is IDLE")

            if maxHeap:
                # Pop the most frequent ready task and run one copy of it.
                # Adding 1 moves the negative count toward 0,
                # e.g. -3 + 1 = -2 means 2 copies are left.
                cnt = 1 + heapq.heappop(maxHeap)
                print(f"  ran 1 copy -> {-cnt} copies of this task left"
                      + ("" if cnt else " (task finished, no cooldown needed)"))

                # cnt != 0 means copies remain, so the task must cool down
                # for n units before it is allowed back into the heap
                if cnt:
                    q.append([cnt, time + n])
                    print(f"  copies remain -> cooldown until time {time + n}")

            # If the task at the front of the queue finishes its cooldown
            # right now, move it back into the heap so it can be picked again
            if q and q[0][1] == time:
                print(f"  cooldown over for {q[0]} -> push {q[0][0]} back into heap")
                heapq.heappush(maxHeap, q.popleft()[0])

            # Show the state at the end of this time unit
            print(f"  cooldown queue [-cnt, idleTime]: {list(q)}")
            print_heap(maxHeap)

        # Every time unit (working or idle) was counted, so time is the answer
        print(f"\nAll tasks done -> total time = {time}")
        return time


"""
// Java Solution
class Solution {
    public int leastInterval(char[] tasks, int n) {
        Map<Character, Integer> count = new HashMap<>();
        for (char task : tasks) {
            count.put(task, count.getOrDefault(task, 0) + 1);
        }
        PriorityQueue<Integer> maxHeap = new PriorityQueue<>();
        for (int cnt : count.values()) {
            maxHeap.add(-cnt);
        }

        int time = 0;
        Deque<int[]> q = new ArrayDeque<>();
        while (!maxHeap.isEmpty() || !q.isEmpty()) {
            time += 1;
            if (!maxHeap.isEmpty()) {
                int cnt = 1 + maxHeap.poll();
                if (cnt != 0) {
                    q.addLast(new int[]{cnt, time + n});
                }
            }
            if (!q.isEmpty() && q.peekFirst()[1] == time) {
                maxHeap.add(q.pollFirst()[0]);
            }
        }
        return time;
    }
}
"""
if __name__ == "__main__":
    solution = Solution()

    tasks1 = ["A", "A", "A", "B", "B", "B"]
    n1 = 2
    print(f"Test 1: {solution.leastInterval(tasks1, n1)}")    # 8
    print("-----------------")

    tasks2 = ["A", "C", "A", "B", "D", "B"]
    n2 = 1
    print(f"Test 2: {solution.leastInterval(tasks2, n2)}")    # 6
    print("-----------------")

    tasks3 = ["A", "A", "A", "B", "B", "B"]
    n3 = 3
    print(f"Test 3: {solution.leastInterval(tasks3, n3)}")    # 10
    print("-----------------")

    tasks4 = ["A", "A", "A", "B", "B", "B"]
    n4 = 0
    print(f"Test 4: {solution.leastInterval(tasks4, n4)}")    # 6
    print("-----------------")

    tasks5 = ["A", "A", "A", "A", "A", "A", "B", "C", "D", "E", "F", "G"]
    n5 = 2
    print(f"Test 5: {solution.leastInterval(tasks5, n5)}")    # 16
    print("-----------------")