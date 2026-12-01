// Run: java Lc853_CarFleet_2.java

import java.util.*;

public class Lc853_CarFleet_2 {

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

        // Alternative to Lc853_CarFleet.java, in the form most often written in Java interviews:
        //   - sort by position from largest to smallest, then walk the array forwards;
        //   - check first, and push only when the car starts a new fleet.
        // Lc853_CarFleet.java pushes every car and pops it again when it merges, which needs
        // stack[-2]. Checking first only ever reads the top, so an ArrayDeque with peek() works.
        //
        // Classic pattern: Sorting + Monotonic Stack (greedy, closest car first).
        // Main idea: walk from the car closest to the target back to the car furthest away.
        // For each car, compute the time it would need to reach the target on an empty road.
        // The stack holds one arrival time per fleet; its top is the fleet directly ahead.
        // A car that would arrive later than that fleet never catches it -> new fleet (push).
        // A car that would arrive at the same time or earlier catches it on the way and is
        // stuck behind it -> it joins that fleet, which keeps the slower lead time (no push).
        // Why a stack fits: only the nearest fleet ahead can block the current car, and that is
        // always the most recently pushed time. Every pushed time is larger than the one below
        // it, so the stack is monotonic increasing from bottom to top.
        // Only the top is ever read, so the stack could even be replaced by one "slowest time"
        // variable and a counter (O(1) extra space); the stack keeps every fleet visible.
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

            // One arrival time per fleet. The top is the fleet directly ahead of the current car.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class is
            // synchronized (slower) and extends Vector, so it is avoided.
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top
            // first. A Python list prints the other way round (bottom first, top last).
            Deque<Double> stack = new ArrayDeque<>();
            System.out.println("stack (fleet arrival times, top first): " + fmtList(stack));

            // Sort by position from largest to smallest, so the car closest to the target comes first.
            // Python: pair.sort(key=lambda x: x[0], reverse=True)
            // Java note: swapping a and b in Integer.compare sorts in descending order.
            // Positions are unique on LeetCode, so comparing positions alone is enough.
            // Java note: Arrays.sort sorts in place. pair is this method's own array, so the
            // caller's position/speed are untouched.
            Arrays.sort(pair, (a, b) -> Integer.compare(b[0], a[0]));
            System.out.println("Arrays.sort(pair, (a, b) -> Integer.compare(b[0], a[0]))");
            System.out.println("  sorted pair [position, speed], closest to the target first: "
                    + Arrays.deepToString(pair));

            // Python: for p, s in pair:
            for (int i = 0; i < pair.length; i++) {
                int p = pair[i][0];
                int s = pair[i][1];
                System.out.println("\n=== i = " + i + " (p = " + p + ", s = " + s + ") ===");
                System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));

                // Time this car needs to reach the target on an empty road: distance / speed.
                // Python: time_to_target = (target - p) / s
                // Java note: Java names use camelCase, so Python's time_to_target becomes timeToTarget.
                // Java note: target - p and s are both int, so one side is cast to double first.
                // Without the cast, Java would do integer division and drop the fraction
                // (Python's / always gives a float).
                double timeToTarget = (double) (target - p) / s;
                System.out.println("double timeToTarget = (double) (target - p) / s");
                System.out.println("  (" + target + " - " + p + ") / " + s + " = " + fmt(timeToTarget));

                // New fleet when there is no fleet ahead, or when this car would arrive strictly
                // later than the fleet ahead (it never catches up).
                // Equal times are NOT pushed: the car catches the fleet exactly at the target,
                // which still counts as one fleet.
                // Python: if not stack or time_to_target > stack[-1]:
                // Java note: stack.peek() returns a boxed Double. > unboxes it to double, so it
                // compares values. The isEmpty() check runs first, so peek() never returns null here.
                if (stack.isEmpty() || timeToTarget > stack.peek()) {
                    // Print-only: show which part of the condition holds
                    if (stack.isEmpty()) {
                        System.out.println("stack.isEmpty()");
                        System.out.println("  no fleet ahead of this car -> it leads a new fleet");
                    } else {
                        System.out.println("timeToTarget > stack.peek()");
                        System.out.println("  " + fmt(timeToTarget) + " > " + fmt(stack.peek())
                                + " -> this car is slower to the target than the fleet ahead,"
                                + " so it never catches up -> new fleet");
                    }

                    stack.push(timeToTarget);
                    System.out.println("stack.push(timeToTarget)");
                    System.out.println("  pushed arrival time " + fmt(timeToTarget)
                            + " for the new fleet led by the car at position " + p);
                    System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
                } else {
                    // Print-only: explain why this car is not pushed
                    System.out.println("timeToTarget <= stack.peek()");
                    System.out.println("  " + fmt(timeToTarget) + " <= " + fmt(stack.peek())
                            + " -> this car would arrive no later than the fleet ahead, so it catches up"
                            + " -> joins that fleet (arrives at " + fmt(stack.peek()) + "), nothing pushed");
                }

                System.out.println("End of i = " + i + ":");
                System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
            }

            // Each time on the stack is one fleet that reaches the target.
            System.out.println("\nLoop finished");
            System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
            System.out.println("  each time on the stack is one fleet -> " + stack.size() + " fleet(s)");
            System.out.println("\nFinal result: " + stack.size());
            return stack.size();
        }
    }

    /*
    # Python Solution
    class Solution:
        def carFleet(self, target: int, position: List[int], speed: List[int]) -> int:
            pair = [[p, s] for p, s in zip(position, speed)]
            pair.sort(key=lambda x: x[0], reverse=True)
            stack = []
            for p, s in pair:
                time_to_target = (target - p) / s
                if not stack or time_to_target > stack[-1]:
                    stack.append(time_to_target)
            return len(stack)
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: stack.isEmpty() (first car, position 10), joins with an
        // equal time (position 8: 1.000 <= 1.000), timeToTarget > stack.peek() (position 5:
        // 7.000 > 1.000), joins with a smaller time (position 3: 3.000 <= 7.000), and a new
        // fleet again (position 0). The input is unsorted, so the sort step also matters.
        int target1 = 12;
        int[] position1 = {10, 8, 0, 5, 3};
        int[] speed1 = {2, 4, 1, 1, 3};
        System.out.println("Test 1: " + solution.carFleet(target1, position1, speed1));    // 3
        System.out.println("-----------------");

        // // Single car: one fleet
        // int target2 = 10;
        // int[] position2 = {3};
        // int[] speed2 = {3};
        // System.out.println("Test 2: " + solution.carFleet(target2, position2, speed2));    // 1
        // System.out.println("-----------------");

        // // Every car catches the slow car in front: all join one fleet
        // int target3 = 100;
        // int[] position3 = {0, 2, 4};
        // int[] speed3 = {4, 2, 1};
        // System.out.println("Test 3: " + solution.carFleet(target3, position3, speed3));    // 1
        // System.out.println("-----------------");

        // // Fractional time: 4 / 3 = 1.333 > 1.000, so the back car never catches up
        // int target4 = 10;
        // int[] position4 = {6, 8};
        // int[] speed4 = {3, 2};
        // System.out.println("Test 4: " + solution.carFleet(target4, position4, speed4));    // 2
        // System.out.println("-----------------");

        // // Catching up exactly at the target still counts as one fleet (5.000 <= 5.000)
        // int target5 = 10;
        // int[] position5 = {0, 5};
        // int[] speed5 = {2, 1};
        // System.out.println("Test 5: " + solution.carFleet(target5, position5, speed5));    // 1
        // System.out.println("-----------------");

        // // Chain merge: (5, 2) arrives at 2.500 <= 3.000 and joins, then (3, 3) arrives at
        // // 2.333 and is compared with the lead fleet's 3.000 (2.500 was never pushed), so it joins too
        // int target6 = 10;
        // int[] position6 = {3, 5, 7};
        // int[] speed6 = {3, 2, 1};
        // System.out.println("Test 6: " + solution.carFleet(target6, position6, speed6));    // 1
        // System.out.println("-----------------");
    }
}
