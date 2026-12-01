// Run: java Lc853_CarFleet.java

import java.util.*;

public class Lc853_CarFleet {

    // Print-only helper: shows a double with exactly 3 decimal places, rounding half up
    // (1.0005 -> 1.001, 1.0004 -> 1.000, 7.0 / 3 -> 2.333).
    // It does NOT take part in the solution logic; the solution keeps full precision.
    // Java note: Locale.ROOT makes the decimal point always '.', whatever the computer's
    // language settings (some would print 2,333).
    private static String fmt(double x) {
        return String.format(Locale.ROOT, "%.3f", x);
    }

    // Print-only helper: shows a collection of doubles like [1.000, 2.333], each value through fmt.
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: List.toString() adds the brackets and commas.
    private static String fmtList(Collection<Double> list) {
        List<String> items = new ArrayList<>();
        for (double x : list) {
            items.add(fmt(x));
        }
        return items.toString();
    }

    // LeetCode 853. Car Fleet
    // Cars drive toward target on a one-lane road and can never pass each other; a faster car
    // that catches a slower one ahead joins it as one fleet. Count the fleets that reach target.
    static class Solution {

        // Classic pattern: Sorting + Monotonic Stack (greedy, closest car first).
        // Main idea: sort the cars by position and walk from the car closest to the target
        // back to the car furthest away. For each car, compute the time it would need to
        // reach the target if the road were empty. The stack holds one arrival time per fleet.
        // A car that would arrive at or before the fleet directly ahead of it must catch
        // that fleet on the way (it cannot pass), so it merges: its time is popped and the
        // fleet keeps the slower lead time. Otherwise it arrives later and starts a new fleet.
        // Why a stack fits: the only fleet that can block the current car is the nearest one
        // ahead, which is always the most recently kept time (the top of the stack).
        // The kept times only grow from bottom to top (each new fleet arrives later than the
        // one ahead), so the stack is monotonic increasing.
        // Time: O(n log n): sorting the n cars; the scan after it is O(n).
        // Space: O(n): the pair array and the stack each hold up to n entries.
        public int carFleet(int target, int[] position, int[] speed) {
            System.out.println("Input target: " + target);
            System.out.println("position: " + Arrays.toString(position));
            System.out.println("speed:    " + Arrays.toString(speed));

            // Combine position and speed into one [position, speed] pair per car.
            // Python: pair = [[p, s] for p, s in zip(position, speed)]
            int[][] pair = new int[position.length][2];
            for (int i = 0; i < position.length; i++) {
                pair[i] = new int[]{position[i], speed[i]};
            }
            System.out.println("pair [position, speed]: " + Arrays.deepToString(pair));

            // One arrival time per fleet. The top (last item) is the fleet directly
            // ahead of the car being processed.
            // Java note: the rule of thumb is ArrayDeque for a stack, but the original reads
            // stack[-2] (the second item from the top), and ArrayDeque has no index access.
            // An ArrayList used as a stack (add / remove(size - 1) / get(size - 1)) keeps that
            // line one-to-one. Like a Python list, it prints bottom first, top last.
            List<Double> stack = new ArrayList<>();
            System.out.println("stack (fleet arrival times, bottom -> top): " + fmtList(stack));

            // Sort by position (ascending), so the car closest to the target ends up last.
            // Python: sorted(pair)
            // Java note: Python compares [p, s] lists field by field, so the comparator
            // compares position first and speed second. Positions are unique on LeetCode,
            // so the speed tie-break never actually decides anything.
            // Java note: Arrays.sort sorts in place, while Python's sorted() returns a copy.
            // pair is this method's own array, so the caller's position/speed are untouched.
            // Java note: the ternary reads "if positions differ, compare positions,
            // otherwise compare speeds"; it is the same as an if / return block.
            Arrays.sort(pair, (a, b) -> a[0] != b[0]
                    ? Integer.compare(a[0], b[0])
                    : Integer.compare(a[1], b[1]));
            System.out.println("Arrays.sort(pair, by position then speed)");
            System.out.println("  sorted pair [position, speed]: " + Arrays.deepToString(pair));
            System.out.println("  walk it from the last index back to 0 -> closest car to the target first");

            // Process cars from closest to the target to furthest, so each car is compared
            // with the fleet that is already ahead of it.
            // Python: for p, s in sorted(pair)[::-1]:
            // Java note: walking the sorted array backwards does the same job as [::-1]
            // without building a reversed copy.
            for (int i = pair.length - 1; i >= 0; i--) {
                int p = pair[i][0];
                int s = pair[i][1];
                System.out.println("\n=== i = " + i + " (p = " + p + ", s = " + s + ") ===");
                System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));

                // Time this car needs to reach the target on an empty road: distance / speed.
                // Java note: target - p and s are both int, so one side is cast to double first.
                // Without the cast, Java would do integer division and drop the fraction
                // (Python's / always gives a float).
                // Python: time_to_target = (target - p) / s
                // Java note: Java names use camelCase, so Python's time_to_target becomes timeToTarget.
                double timeToTarget = (double) (target - p) / s;
                System.out.println("double timeToTarget = (double) (target - p) / s");
                System.out.println("  (" + target + " - " + p + ") / " + s + " = " + fmt(timeToTarget));

                // Push first, then check whether this car merges with the fleet ahead.
                // Python: stack.append(time_to_target)
                stack.add(timeToTarget);
                System.out.println("stack.add(timeToTarget)");
                System.out.println("  car at position " + p + " pushed with arrival time " + fmt(timeToTarget));
                System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));

                // stack[-1] is this car, stack[-2] is the fleet directly ahead of it.
                // If this car would arrive at or before that fleet, it catches up on the way
                // (or exactly at the target) and is stuck behind it -> same fleet.
                // Original quirk: the common interview form checks first and pushes only when
                // the car starts a new fleet; here the car is always pushed and then popped
                // again if it merges. Both leave the same stack.
                // Original quirk: one `if` (not a `while`) is enough. Every time already on the
                // stack belongs to a fleet ahead, and the top is the nearest one; once this
                // car is blocked by it, the fleets further ahead no longer matter for it.
                // Python: if len(stack) >= 2 and stack[-1] <= stack[-2]:
                // Java note: stack.get(...) returns a boxed Double. <= unboxes both sides to
                // double, so it compares values (only == on two boxed values compares references).
                if (stack.size() >= 2 && stack.get(stack.size() - 1) <= stack.get(stack.size() - 2)) {
                    System.out.println("stack.size() >= 2 && stack.get(stack.size() - 1) <= stack.get(stack.size() - 2)");
                    System.out.println("  " + fmt(stack.get(stack.size() - 1)) + " <= " + fmt(stack.get(stack.size() - 2))
                            + " -> this car would arrive no later than the fleet ahead, so it catches up");

                    // The car joins the fleet ahead, which keeps its own (slower) arrival time.
                    // Python: stack.pop()
                    stack.remove(stack.size() - 1);
                    System.out.println("stack.remove(stack.size() - 1)");
                    System.out.println("  removed this car's time " + fmt(timeToTarget) + " -> merged into the fleet ahead (arrives at "
                            + fmt(stack.get(stack.size() - 1)) + ")");
                    System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
                } else {
                    // Print-only: explain why this car stays as its own fleet
                    if (stack.size() < 2) {
                        System.out.println("stack.size() < 2");
                        System.out.println("  no fleet ahead of this car -> it leads a new fleet");
                    } else {
                        System.out.println("stack.get(stack.size() - 1) > stack.get(stack.size() - 2)");
                        System.out.println("  " + fmt(stack.get(stack.size() - 1)) + " > " + fmt(stack.get(stack.size() - 2))
                                + " -> this car is slower to the target than the fleet ahead, so it never catches up"
                                + " -> new fleet");
                    }
                }

                System.out.println("End of i = " + i + ":");
                System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
            }

            // Each time left on the stack is one fleet that reaches the target.
            System.out.println("\nLoop finished");
            System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
            System.out.println("  each remaining time is one fleet -> " + stack.size() + " fleet(s)");
            System.out.println("\nFinal result: " + stack.size());
            return stack.size();
        }
    }

    /*
    # Python Solution
    class Solution:
        def carFleet(self, target: int, position: List[int], speed: List[int]) -> int:
            pair = [[p, s] for p, s in zip(position, speed)]
            stack = []
            for p, s in sorted(pair)[::-1]:
                time_to_target = (target - p) / s
                stack.append(time_to_target)
                if len(stack) >= 2 and stack[-1] <= stack[-2]:
                    stack.pop()
            return len(stack)
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // // Test 1 hits every branch: stack.size() < 2 (first car, position 10), merge with an
        // // equal time (position 8: 1.0 <= 1.0), new fleet because slower (position 5: 7.0 > 1.0),
        // // merge with a smaller time (position 3: 3.0 <= 7.0), new fleet again (position 0).
        // // The input is unsorted, so the sort step also matters.
        // int target1 = 12;
        // int[] position1 = {10, 8, 0, 5, 3};
        // int[] speed1 = {2, 4, 1, 1, 3};
        // System.out.println("Test 1: " + solution.carFleet(target1, position1, speed1));    // 3
        // System.out.println("-----------------");

        // // Single car: one fleet
        // int target2 = 10;
        // int[] position2 = {3};
        // int[] speed2 = {3};
        // System.out.println("Test 2: " + solution.carFleet(target2, position2, speed2));    // 1
        // System.out.println("-----------------");

        // // Every car catches the slow car in front: all merge into one fleet
        // int target3 = 100;
        // int[] position3 = {0, 2, 4};
        // int[] speed3 = {4, 2, 1};
        // System.out.println("Test 3: " + solution.carFleet(target3, position3, speed3));    // 1
        // System.out.println("-----------------");

        // // Fractional time: 4 / 3 = 1.33 > 1.0, so the back car never catches up
        // int target4 = 10;
        // int[] position4 = {6, 8};
        // int[] speed4 = {3, 2};
        // System.out.println("Test 4: " + solution.carFleet(target4, position4, speed4));    // 2
        // System.out.println("-----------------");

        // // Catching up exactly at the target still counts as one fleet (5.0 <= 5.0)
        // int target5 = 10;
        // int[] position5 = {0, 5};
        // int[] speed5 = {2, 1};
        // System.out.println("Test 5: " + solution.carFleet(target5, position5, speed5));    // 1
        // System.out.println("-----------------");

        // Chain merge: (5, 2) arrives at 2.5 <= 3.0 and merges, then (3, 3) arrives at 2.33 and is
        // compared with the lead fleet's 3.0 (not 2.5, which was popped), so it merges too
        int target6 = 10;
        int[] position6 = {3, 5, 7};
        int[] speed6 = {3, 2, 1};
        System.out.println("Test 6: " + solution.carFleet(target6, position6, speed6));    // 1
        System.out.println("-----------------");
    }
}
