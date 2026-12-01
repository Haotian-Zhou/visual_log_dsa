// Run: java Lc739_DailyTemperatures.java

import java.util.*;

public class Lc739_DailyTemperatures {

    // Print-only helper: shows a queue of int[] entries, front of the queue first.
    // It does NOT take part in the solution logic; it only displays the state.
    static void printQueue(String label, Collection<int[]> queue) {
        List<String> items = new ArrayList<>();
        for (int[] item : queue) {
            items.add(Arrays.toString(item));
        }
        System.out.println("  " + label + ": " + items);
    }

    // Print-only helper: shows each value with its index, e.g. [0]=72  [1]=72  [2]=71,
    // so pointers such as l and r can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String indexedView(int[] arr) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < arr.length; k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + arr[k]);
        }
        return view.toString();
    }

    // LeetCode 739. Daily Temperatures
    // For each day, return how many days you must wait until a warmer temperature
    // (0 if no warmer day ever comes).
    static class Solution {

        // Classic pattern: Monotonic Stack (decreasing).
        // The stack holds the days that are still waiting for a warmer day.
        // Their temperatures never increase from bottom to top, because a warmer
        // day pops every colder day above it before it is pushed itself.
        // When today's temperature t is higher than the top of the stack, today is
        // the first warmer day for that waiting day: pop it and record i - stackidx.
        // Keep popping while t is still warmer; then push today so it can wait too.
        // Why a stack fits: the day that waits the shortest (the most recent, coldest
        // one) is always the first to be answered, which is last-in, first-out.
        // This is the classic "next greater element" problem, applied to temperatures.
        // Time: O(n): each day is pushed once and popped at most once.
        // Space: O(n): in the worst case (temperatures only go down) every day waits on the stack.
        public int[] dailyTemperatures(int[] temperatures) {
            // Print-only: index-labelled view so each day's index can be read off directly
            String temperaturesWithIndex = indexedView(temperatures);
            System.out.println("Input temperatures: " + Arrays.toString(temperatures));
            System.out.println("temperatures with index: " + temperaturesWithIndex);

            // Days that never see a warmer day keep their answer of 0.
            // Python: res = [0] * len(temperatures)
            // Java note: a new int[] is already filled with 0, like [0] * n in Python.
            int[] res = new int[temperatures.length];

            // Each entry is [index, temperature] of a day still waiting for a warmer day.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
            // is synchronized (slower) and extends Vector, so it is avoided.
            // Java note: the Python [i, t] lists become int[] pairs.
            // Original quirk: the stack stores the temperature next to the index. The common
            // interview form stores only the index and reads temperatures[stack.peek()];
            // both give the same answer, and the original pair form is kept here.
            Deque<int[]> stack = new ArrayDeque<>();
            System.out.println("res (days to wait): " + Arrays.toString(res));
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            // A Python list prints the other way round (bottom first, top last).
            printQueue("stack (top first) [index, temp]", stack);

            // Python: for i, t in enumerate(temperatures):
            for (int i = 0; i < temperatures.length; i++) {
                int t = temperatures[i];
                System.out.println("\n=== i = " + i + " (t = " + t + ") ===");
                System.out.println("temperatures with index: " + temperaturesWithIndex);
                printQueue("stack (top first) [index, temp]", stack);
                System.out.println("  res (days to wait): " + Arrays.toString(res));

                // Today is warmer than the day on top of the stack -> that day's wait is over.
                // Strictly greater: an equal temperature is not "warmer", so that day keeps waiting.
                // Python: while stack and t > stack[-1][1]:
                // Java note: stack[-1] (the last item of a Python list) is the top of the
                // stack, which is stack.peek() in Java.
                while (!stack.isEmpty() && t > stack.peek()[1]) {
                    // Print-only: echo the loop condition for this pass
                    System.out.println("!stack.isEmpty() && t > stack.peek()[1]");
                    System.out.println("  " + t + " > " + stack.peek()[1]
                            + " -> today is warmer than day " + stack.peek()[0]);

                    // Python: stackidx, stackT = stack.pop()
                    int[] top = stack.pop();
                    int stackidx = top[0];
                    int stackT = top[1];
                    System.out.println("stackidx, stackT = stack.pop()");
                    System.out.println("  day " + stackidx + " (" + stackT + ") found its warmer day: day "
                            + i + " (" + t + ") -> it stops waiting");
                    printQueue("stack (top first) [index, temp]", stack);

                    res[stackidx] = (i - stackidx);
                    System.out.println("res[stackidx] = (i - stackidx)");
                    System.out.println("  " + i + " - " + stackidx + " = " + res[stackidx]
                            + " -> res[" + stackidx + "]: 0 -> " + res[stackidx]);
                    System.out.println("  res (days to wait): " + Arrays.toString(res));
                }

                // Print-only: explain why the while loop ended
                if (stack.isEmpty()) {
                    System.out.println("stack.isEmpty()");
                    System.out.println("  no earlier day is waiting -> nothing more to pop");
                } else {
                    System.out.println("t <= stack.peek()[1]");
                    System.out.println("  " + t + " <= " + stack.peek()[1] + " -> today is not warmer than day "
                            + stack.peek()[0] + ", so it (and every day below it) keeps waiting");
                }

                // Today now waits for its own warmer day.
                // stack.push(new int[]{i, t});
                int[] entry = new int[]{i, t};
                stack.push(entry);
                System.out.println("stack.push(new int[]{i, t})");
                System.out.println("  pushed day " + i + " as " + Arrays.toString(entry)
                        + " -> it waits for a warmer day");
                printQueue("stack (top first) [index, temp]", stack);

                System.out.println("End of i = " + i + ":");
                printQueue("stack (top first) [index, temp]", stack);
                System.out.println("  res (days to wait): " + Arrays.toString(res));
            }

            // Print-only: days still on the stack never saw a warmer day
            System.out.println("\nLoop finished");
            printQueue("stack (top first) [index, temp]", stack);
            System.out.println("  days still on the stack never get a warmer day -> their res stays 0");
            System.out.println("\nFinal result: " + Arrays.toString(res));
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def dailyTemperatures(self, temperatures: List[int]) -> List[int]:
            res = [0] * len(temperatures)
            stack = []
            for i, t in enumerate(temperatures):
                while stack and t > stack[-1][1]:
                    stackidx, stackT = stack.pop()
                    res[stackidx] = (i - stackidx)
                stack.append([i, t])
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // // Test 1 hits every branch: loop ends on stack.isEmpty() (i = 0 and i = 3),
        // // loop ends on t <= stack.peek()[1] with an equal temperature (i = 1) and a colder one
        // // (i = 2, i = 4), several pops in one day (i = 3), one pop and then a stop on
        // // t <= stack.peek()[1] (i = 5), and days left on the stack with res 0.
        // int[] temperatures1 = {72, 72, 71, 75, 71, 72};
        // System.out.println("Test 1: " + Arrays.toString(solution.dailyTemperatures(temperatures1)));    // [3, 2, 1, 0, 1, 0]
        // System.out.println("-----------------");

        int[] temperatures2 = {73, 74, 75, 71, 69, 72, 76, 73};
        System.out.println("Test 2: " + Arrays.toString(solution.dailyTemperatures(temperatures2)));    // [1, 1, 4, 2, 1, 1, 0, 0]
        System.out.println("-----------------");

        // // Always getting warmer: every day waits exactly 1 day, except the last
        // int[] temperatures3 = {30, 40, 50, 60};
        // System.out.println("Test 3: " + Arrays.toString(solution.dailyTemperatures(temperatures3)));    // [1, 1, 1, 0]
        // System.out.println("-----------------");

        // int[] temperatures4 = {30, 60, 90};
        // System.out.println("Test 4: " + Arrays.toString(solution.dailyTemperatures(temperatures4)));    // [1, 1, 0]
        // System.out.println("-----------------");

        // // Always getting colder: nothing is ever popped, every answer is 0
        // int[] temperatures5 = {90, 80, 70};
        // System.out.println("Test 5: " + Arrays.toString(solution.dailyTemperatures(temperatures5)));    // [0, 0, 0]
        // System.out.println("-----------------");

        // // Single day: no later day exists
        // int[] temperatures6 = {50};
        // System.out.println("Test 6: " + Arrays.toString(solution.dailyTemperatures(temperatures6)));    // [0]
        // System.out.println("-----------------");
    }
}
