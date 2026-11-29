// Run: java Lc621_TaskScheduler.java

import java.util.*;

public class Lc621_TaskScheduler_2 {

    // Print-only helper: shows the heap as a list and as a binary tree.
    // It does NOT take part in the solution logic; it only displays the state.
    // Iterating a PriorityQueue follows its internal array order, which is
    // exactly the heap layout (index 0 = root, children of i at 2i+1 and 2i+2).
    static void printHeap(Collection<?> heap) {
        if (heap.isEmpty()) {
            System.out.println("(empty heap)");
            return;
        }

        // Turn every element into text (array elements need Arrays.toString)
        List<String> values = new ArrayList<>();
        for (Object x : heap) {
            if (x instanceof int[]) {
                values.add(Arrays.toString((int[]) x));
            } else if (x instanceof Object[]) {
                values.add(Arrays.deepToString((Object[]) x));
            } else {
                values.add(String.valueOf(x));
            }
        }
        System.out.println("heap as list: " + values);

        // Split the list into tree levels: 1 node, then 2, then 4, ...
        int n = values.size();
        List<List<String>> levels = new ArrayList<>();
        int start = 0;
        int count = 1;
        while (start < n) {
            levels.add(values.subList(start, Math.min(start + count, n)));
            start += count;
            count *= 2;
        }

        // Every value is printed inside a cell of the same width
        int cell = 0;
        for (String v : values) {
            cell = Math.max(cell, v.length());
        }
        cell += 2;

        // Print each level, centring each parent above its two children
        int depth = levels.size();
        for (int levelIndex = 0; levelIndex < depth; levelIndex++) {
            int indent = ((1 << (depth - levelIndex - 1)) - 1) * cell;
            int spacing = ((1 << (depth - levelIndex)) - 1) * cell;

            StringBuilder line = new StringBuilder(" ".repeat(indent));
            List<String> nodes = levels.get(levelIndex);
            for (int i = 0; i < nodes.size(); i++) {
                line.append(center(nodes.get(i), cell));
                if (i < nodes.size() - 1) {
                    line.append(" ".repeat(spacing));
                }
            }
            System.out.println(line);
        }
    }

    // Print-only helper: shows a queue of int[] entries, front of the queue first.
    // It does NOT take part in the solution logic; it only displays the state.
    static void printQueue(String label, Collection<int[]> queue) {
        List<String> items = new ArrayList<>();
        for (int[] item : queue) {
            items.add(Arrays.toString(item));
        }
        System.out.println("  " + label + ": " + items);
    }

    // Print-only helper used by printHeap: centres text inside a fixed-width cell.
    static String center(String s, int width) {
        int total = Math.max(0, width - s.length());
        int left = total / 2;
        return " ".repeat(left) + s + " ".repeat(total - left);
    }

    static class Solution {
        // Java note: LeetCode's Java signature gives the tasks as char[]
        // (the Python version receives a List[str]).
        public int leastInterval(char[] tasks, int n) {
            // each task 1 unit time
            // minimize idle time

            // ------------------------------------------------------------------
            // Classic pattern: Greedy + Max Heap (priority queue) + Queue (cooldown)
            //
            // Greedy idea: at every time unit, run the task that has the MOST
            // copies left. The most frequent tasks are the "bottleneck" because
            // they need the most cooldown gaps, so working on them first keeps
            // the CPU busy and reduces idle time.
            //
            // Max heap: always gives us the task with the biggest remaining count.
            //
            // Queue: after a task runs, it cannot run again for n time units.
            // It waits in a queue together with the time its cooldown ends.
            // Tasks enter the queue in time order, so the front of the queue is
            // always the one whose cooldown ends first (simple FIFO works).
            //
            // The clock is simulated one unit at a time until no work is left.
            // ------------------------------------------------------------------

            // Count how many times each task appears, e.g. {A=3, B=3}.
            // Task names don't matter for the answer - only the counts do.
            // Java note: Python's Counter becomes a HashMap. getOrDefault returns 0
            // for a task we haven't seen yet, so the first occurrence becomes 1.
            Map<Character, Integer> count = new HashMap<>();
            for (char task : tasks) {
                // Java note: same as count.merge(task, 1, Integer::sum)
                count.put(task, count.getOrDefault(task, 0) + 1);
            }

            // Java note: the Python original stores NEGATED counts in a min heap
            // to fake a max heap. Java's PriorityQueue accepts a comparator, so we
            // use Collections.reverseOrder() and keep the counts positive instead.
            PriorityQueue<Integer> maxHeap = new PriorityQueue<>(Collections.reverseOrder());

            // Java note: Java has no heapify that takes a comparator, so each count
            // is offered one by one (same as maxHeap.addAll(count.values())).
            // There are at most 26 distinct tasks, so this is tiny.
            for (int cnt : count.values()) {
                maxHeap.offer(cnt);
            }

            int time = 0;
            // pairs of [cnt, idleTime]
            // idleTime = the time when this task's cooldown ends; at that moment
            // it goes back into the heap and can run in the next time unit.
            // Java note: Python's deque used as a queue becomes Queue + ArrayDeque
            // (offer/poll/peek). The original stored -cnt here; in Java cnt is positive.
            Queue<int[]> q = new ArrayDeque<>();

            System.out.println("tasks = " + Arrays.toString(tasks) + ", n = " + n);
            System.out.println("task counts: " + count);
            System.out.println("Initial state (heap holds copies left of each ready task, biggest on top):");
            printHeap(maxHeap);
            printQueue("cooldown queue [cnt, idleTime]", q);

            // Keep going while there are tasks ready to run (heap)
            // OR tasks still waiting out their cooldown (queue)
            while (!maxHeap.isEmpty() || !q.isEmpty()) {
                // Move the clock forward by one unit
                time += 1;
                System.out.println("\n=== time " + time + " ===");
                System.out.println("state at the start of time " + time + ":");
                printHeap(maxHeap);
                printQueue("cooldown queue [cnt, idleTime]", q);

                if (!maxHeap.isEmpty()) {
                    System.out.println("!maxHeap.isEmpty()");
                    System.out.println("  heap has a ready task -> run one");

                    // Take the most frequent ready task and run one copy of it.
                    // Python did 1 + heappop() on a negative count; with positive
                    // counts the same step is "count minus 1".
                    int cnt = maxHeap.poll() - 1;
                    System.out.println("maxHeap.poll()");
                    System.out.println("  picked the task with the most copies left (" + (cnt + 1)
                            + ") -> ran 1 copy -> " + cnt + " copies left");
                    printHeap(maxHeap);

                    // cnt != 0 means copies remain, so the task must cool down
                    // for n units before it is allowed back into the heap.
                    // Java note: Python's "if cnt:" must be written as cnt != 0,
                    // because a Java int cannot be used as a boolean.
                    if (cnt != 0) {
                        System.out.println("cnt != 0");
                        // q.offer(new int[]{cnt, time + n});
                        // The new queue entry: [copies left, time its cooldown ends]
                        int[] entry = new int[]{cnt, time + n};
                        q.offer(entry);
                        System.out.println("q.offer(new int[]{cnt, time + n})");
                        System.out.println("  still has copies left -> added [cnt, idleTime] = "
                                + Arrays.toString(entry) + " to cooldown queue");
                        printQueue("cooldown queue [cnt, idleTime]", q);
                    } else {
                        // Print-only: explain why this task is not added to the cooldown queue
                        System.out.println("cnt == 0");
                        System.out.println("  no copies left -> task finished, no cooldown needed");
                    }
                } else {
                    // Print-only: explain why nothing runs this time unit
                    System.out.println("maxHeap.isEmpty()");
                    System.out.println("  heap is empty, every task is cooling down -> CPU is IDLE");
                }

                // If the task at the front of the queue finishes its cooldown
                // right now, move it back into the heap so it can be picked again
                if (!q.isEmpty() && q.peek()[1] == time) {
                    System.out.println("!q.isEmpty() && q.peek()[1] == time");
                    System.out.println("  front of queue " + Arrays.toString(q.peek())
                            + " finishes its cooldown now (time " + time + ") -> move it back into the heap");
                    maxHeap.offer(q.poll()[0]);
                    System.out.println("maxHeap.offer(q.poll()[0])");
                    System.out.println("  removed the front entry from the queue and pushed its count back into the heap");
                    printQueue("cooldown queue [cnt, idleTime]", q);
                    printHeap(maxHeap);
                } else {
                    // Print-only: explain why nothing returns to the heap this time unit
                    if (q.isEmpty()) {
                        System.out.println("q.isEmpty()");
                        System.out.println("  cooldown queue is empty -> nothing to bring back");
                    } else {
                        System.out.println("q.peek()[1] != time");
                        System.out.println("  front of queue " + Arrays.toString(q.peek())
                                + " is still cooling down -> cooldown ends at time " + q.peek()[1]
                                + " (" + (q.peek()[1] - time) + " more unit(s))");
                    }
                }

                // Show the state at the end of this time unit
                System.out.println("state at the end of time " + time + ":");
                printHeap(maxHeap);
                printQueue("cooldown queue [cnt, idleTime]", q);
            }

            // Every time unit (working or idle) was counted, so time is the answer
            System.out.println("\nAll tasks done -> total time = " + time
                    + " (every time unit, working or idle, was counted)");
            return time;
        }
    }

    /*
    # Python Solution
    class Solution:
        def leastInterval(self, tasks: List[str], n: int) -> int:
            count = Counter(tasks)
            maxHeap = [-cnt for cnt in count.values()]
            heapq.heapify(maxHeap)

            time = 0
            q = deque()
            while maxHeap or q:
                time += 1
                if maxHeap:
                    cnt = 1 + heapq.heappop(maxHeap)
                    if cnt:
                        q.append([cnt, time + n])
                if q and q[0][1] == time:
                    heapq.heappush(maxHeap, q.popleft()[0])
            return time
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        char[] tasks1 = {'A', 'A', 'A', 'B', 'B', 'B'};
        int n1 = 2;
        System.out.println("Test 1: " + solution.leastInterval(tasks1, n1));    // 8
        System.out.println("-----------------");

        // char[] tasks2 = {'A', 'A', 'A', 'B', 'B', 'C', 'C'};
        // int n2 = 1;
        // System.out.println("Test 2: " + solution.leastInterval(tasks2, n2));    // 7
        // System.out.println("-----------------");

        // char[] tasks3 = {'A', 'C', 'A', 'B', 'D', 'B'};
        // int n3 = 1;
        // System.out.println("Test 3: " + solution.leastInterval(tasks3, n3));    // 6
        // System.out.println("-----------------");

        // char[] tasks4 = {'A', 'A', 'A', 'B', 'B', 'B'};
        // int n4 = 3;
        // System.out.println("Test 4: " + solution.leastInterval(tasks4, n4));    // 10
        // System.out.println("-----------------");

        // char[] tasks5 = {'A', 'A', 'A', 'B', 'B', 'B'};
        // int n5 = 0;
        // System.out.println("Test 5: " + solution.leastInterval(tasks5, n5));    // 6
        // System.out.println("-----------------");

        // char[] tasks6 = {'A', 'A', 'A', 'A', 'A', 'A', 'B', 'C', 'D', 'E', 'F', 'G'};
        // int n6 = 2;
        // System.out.println("Test 6: " + solution.leastInterval(tasks6, n6));    // 16
        // System.out.println("-----------------");
    }
}