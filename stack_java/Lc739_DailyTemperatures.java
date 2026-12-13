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

    // Print-only helper: names one day with its temperature, e.g. day 2 (temp 75).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String dayText(int index, int temp) {
        return "day " + index + " (temp " + temp + ")";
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
            // Original-code quirk: the stack stores each day's temperature next to its index.
            // This is still correct because the stored temperature is always exactly
            // temperatures[index], so reading it from the pair gives the same value as
            // reading it from the array.
            // Usual interview form (store only the index):
            //     Deque<Integer> stack = new ArrayDeque<>();
            //     while (!stack.isEmpty() && t > temperatures[stack.peek()]) {
            //         int stackidx = stack.pop();
            //         res[stackidx] = i - stackidx;
            //     }
            //     stack.push(i);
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
                // > (not >=) matters when t == stack.peek()[1]:
                //  - Equality happens when today has the same temperature as the day on top of
                //    the stack, i.e. two days share a temperature and the earlier one is still waiting.
                //  - The problem asks for a strictly WARMER day, so an equal day must not end the
                //    wait: > stops the loop and the top day keeps waiting for a really warmer day.
                //  - With >=, [72, 72] would pop day 0 at i = 1 and return [1, 0]
                //    (wrong: the answer is [0, 0]).
                // Python: while stack and t > stack[-1][1]:
                // Java note: stack[-1] (the last item of a Python list) is the top of the
                // stack, which is stack.peek() in Java.
                while (!stack.isEmpty() && t > stack.peek()[1]) {
                    // Print-only: echo the loop condition for this pass, one line per part
                    System.out.println("!stack.isEmpty() && t > stack.peek()[1]");
                    System.out.println("  stack is not empty: " + stack.size() + " day(s) still waiting");
                    System.out.println("  t = " + t + " > stack.peek()[1] = " + stack.peek()[1]
                            + " (temperature of day " + stack.peek()[0] + ", top of stack) -> today is warmer");

                    // Python: stackidx, stackT = stack.pop()
                    int[] top = stack.pop();
                    int stackidx = top[0];
                    int stackT = top[1];
                    System.out.println("int[] top = stack.pop(); int stackidx = top[0]; int stackT = top[1];");
                    System.out.println("  popped " + dayText(stackidx, stackT) + " -> its first warmer day is "
                            + dayText(i, t) + ", so it stops waiting");
                    printQueue("stack (top first) [index, temp]", stack);

                    // Each day is popped at most once, so res[stackidx] is still 0 before this line.
                    res[stackidx] = (i - stackidx);
                    System.out.println("res[stackidx] = (i - stackidx)");
                    System.out.println("  i - stackidx = " + i + " - " + stackidx + " = " + res[stackidx]
                            + " -> res[" + stackidx + "]: 0 -> " + res[stackidx]);
                    System.out.println("  res (days to wait): " + Arrays.toString(res));
                }

                // Print-only: explain why the while loop ended
                if (stack.isEmpty()) {
                    System.out.println("stack.isEmpty()");
                    System.out.println("  no earlier day is waiting -> nothing more to pop");
                } else {
                    System.out.println("t <= stack.peek()[1]");
                    if (t == stack.peek()[1]) {
                        System.out.println("  t = " + t + " == stack.peek()[1] = " + stack.peek()[1]
                                + " (temperature of day " + stack.peek()[0] + ") -> the same temperature is not warmer");
                    } else {
                        System.out.println("  t = " + t + " < stack.peek()[1] = " + stack.peek()[1]
                                + " (temperature of day " + stack.peek()[0] + ") -> today is colder");
                    }
                    System.out.println("  so " + dayText(stack.peek()[0], stack.peek()[1])
                            + " and every day below it keep waiting");
                }

                // Today now waits for its own warmer day.
                // stack.push(new int[]{i, t});
                int[] entry = new int[]{i, t};
                stack.push(entry);
                System.out.println("stack.push(new int[]{i, t})");
                System.out.println("  pushed " + dayText(i, t) + " as " + Arrays.toString(entry)
                        + " -> it waits for a warmer day");
                printQueue("stack (top first) [index, temp]", stack);

                System.out.println("End of i = " + i + ":");
                printQueue("stack (top first) [index, temp]", stack);
                System.out.println("  res (days to wait): " + Arrays.toString(res));
            }

            // Print-only: explain why the for loop ended
            System.out.println("\ni >= temperatures.length");
            System.out.println("  all " + temperatures.length + " day(s) processed");
            printQueue("stack (top first) [index, temp]", stack);
            // The last day is always pushed, so at least one day is left on the stack here.
            System.out.println("  days still on the stack never get a warmer day -> their res stays 0");
            System.out.println("\nFinal result: " + Arrays.toString(res)
                    + "  (res[i] = days day i waits for a warmer temperature)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int[] dailyTemperatures(int[] temperatures) {
            int[] res = new int[temperatures.length];
            Deque<int[]> stack = new ArrayDeque<>();

            for (int i = 0; i < temperatures.length; i++) {
                int t = temperatures[i];
                while (!stack.isEmpty() && t > stack.peek()[1]) {
                    int[] top = stack.pop();
                    int stackidx = top[0];
                    int stackT = top[1];
                    res[stackidx] = (i - stackidx);
                }
                stack.push(new int[]{i, t});
            }
            return res;
        }
    }
    */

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
        // >>> SUGGESTED ORDER: 4, 5 (rare: several pops, then a stop on an equal temperature), 6 (rare: equal is not warmer), 1, 2, 3, 7, 8, 9 <<<

        // Test 1 hits every branch: loop ends on stack.isEmpty() (i = 0, and i = 3 after
        // several pops), loop ends on t <= stack.peek()[1] with an equal temperature (i = 1)
        // and a colder one (i = 2, i = 4), one pop and then a stop on a colder top (i = 5),
        // and days left on the stack at the end with res 0.
        // Not reached: a stop on an EQUAL temperature right after a pop (Test 5).
        int[] temperatures1 = {72, 72, 71, 75, 71, 72};
        System.out.println("Test 1: " + Arrays.toString(solution.dailyTemperatures(temperatures1)));    // [3, 2, 1, 0, 1, 0]
        System.out.println("-----------------");

        // int[] temperatures2 = {73, 74, 75, 71, 69, 72, 76, 73};
        // System.out.println("Test 2: " + Arrays.toString(solution.dailyTemperatures(temperatures2)));    // [1, 1, 4, 2, 1, 1, 0, 0]
        // System.out.println("-----------------");

        // // Always getting warmer: every day waits exactly 1 day, except the last
        // int[] temperatures3 = {30, 40, 50, 60};
        // System.out.println("Test 3: " + Arrays.toString(solution.dailyTemperatures(temperatures3)));    // [1, 1, 1, 0]
        // System.out.println("-----------------");

        // // Smallest run through the common branches: push on an empty stack, pop, stop on empty
        // int[] temperatures4 = {30, 60, 90};
        // System.out.println("Test 4: " + Arrays.toString(solution.dailyTemperatures(temperatures4)));    // [1, 1, 0]
        // System.out.println("-----------------");

        // Rare branches (ordinary inputs rarely reach them):
        //  - Stop on an equal temperature (t == stack.peek()[1]): needs two days with the same
        //    temperature, and the earlier one must still be waiting when the later one comes.
        //    Most examples use different temperatures, so the loop usually stops on a colder top.
        //  - Several pops in one day, then that equal stop: today must be warmer than a few
        //    waiting days and exactly equal to the next one below them. This shows that an
        //    equal day is not "warmer", even after today has already popped other days.

        // // Best test to start with: one day (i = 3) pops two days and then stops on an equal
        // // temperature, the hardest part of the loop in a single step.
        // // At i = 3, t = 72 pops day 2 (70) and day 1 (71), then stops: t = 72 == stack.peek()[1] = 72 (day 0)
        // int[] temperatures5 = {72, 71, 70, 72};
        // System.out.println("Test 5: " + Arrays.toString(solution.dailyTemperatures(temperatures5)));    // [0, 2, 1, 0]
        // System.out.println("-----------------");

        // // At i = 1, t = 72 == stack.peek()[1] = 72 (day 0) -> the loop stops, day 0 keeps waiting.
        // // With >= instead of >, this would return [1, 0].
        // int[] temperatures6 = {72, 72};
        // System.out.println("Test 6: " + Arrays.toString(solution.dailyTemperatures(temperatures6)));    // [0, 0]
        // System.out.println("-----------------");

        // // Always getting colder: nothing is ever popped, every answer is 0
        // int[] temperatures7 = {90, 80, 70};
        // System.out.println("Test 7: " + Arrays.toString(solution.dailyTemperatures(temperatures7)));    // [0, 0, 0]
        // System.out.println("-----------------");

        // // Single day: no later day exists
        // int[] temperatures8 = {50};
        // System.out.println("Test 8: " + Arrays.toString(solution.dailyTemperatures(temperatures8)));    // [0]
        // System.out.println("-----------------");

        // // Longer input: several multi-pop days and days left waiting at the end
        // int[] temperatures9 = {55, 38, 53, 81, 61, 93, 97, 32, 43, 78};
        // System.out.println("Test 9: " + Arrays.toString(solution.dailyTemperatures(temperatures9)));    // [3, 1, 1, 2, 1, 1, 0, 1, 1, 0]
        // System.out.println("-----------------");
    }
}
