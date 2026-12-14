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
        // For each car, compute timeToTarget = (target - p) / s, the time it would need to
        // reach the target on an empty road. The stack holds one arrival time per fleet;
        // stack.peek() is the arrival time of the fleet directly ahead.
        //  - timeToTarget > stack.peek(): the car arrives later than that fleet and never
        //    catches it -> new fleet (push).
        //  - timeToTarget <= stack.peek(): the car catches that fleet on the way or exactly at
        //    the target and is stuck behind it -> it joins that fleet, which keeps its own,
        //    larger arrival time (no push).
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
            System.out.println("\n=== building pair: one [position, speed] per car"
                    + " (rows not filled yet show [0, 0]) ===");
            for (int i = 0; i < position.length; i++) {
                System.out.println("--- i = " + i + " ---");
                pair[i] = new int[]{position[i], speed[i]};
                System.out.println("pair[i] = new int[]{position[i], speed[i]}");
                System.out.println("  position[" + i + "] = " + position[i] + ", speed[" + i + "] = "
                        + speed[i] + " -> pair[" + i + "] = " + Arrays.toString(pair[i]));
                System.out.println("  pair: " + Arrays.deepToString(pair));
            }
            // Print-only: explain why the setup loop ended
            System.out.println("i >= position.length");
            System.out.println("  all " + position.length + " car(s) have a [position, speed] pair");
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
                //
                // > (not >=) matters when timeToTarget == stack.peek() (this car's time == the
                // time of the fleet ahead):
                //  - Equality happens when (target - p) / s is the same for both, e.g. target 10:
                //    the fleet at 5 with speed 1 needs 5 / 1 = 5.0, the car at 0 with speed 2
                //    needs 10 / 2 = 5.0. Equal fractions always give exactly the same double
                //    (division rounds the exact result to the nearest double), so a tie is never
                //    missed through rounding.
                //  - Equal times mean the car reaches the fleet exactly at the target, which the
                //    problem counts as one fleet, so NOT pushing (the else branch) is right.
                //  - With >=, target = 10, position = [0, 5], speed = [2, 1] would push both
                //    times and return 2 (wrong: the answer is 1).
                // Python: if not stack or time_to_target > stack[-1]:
                // Java note: stack.peek() returns a boxed Double. > unboxes it to double, so it
                // compares values. The isEmpty() check runs first, so peek() never returns null here.
                if (stack.isEmpty() || timeToTarget > stack.peek()) {
                    // Print-only: show each part of the condition with its values
                    System.out.println("stack.isEmpty() || timeToTarget > stack.peek()");
                    if (stack.isEmpty()) {
                        System.out.println("  stack.isEmpty() is true (no fleet ahead of this car)");
                        System.out.println("  timeToTarget > stack.peek() is not checked: || stops at the first true part");
                        System.out.println("  -> this car leads a new fleet");
                    } else {
                        System.out.println("  stack.isEmpty() is false (stack.size() = " + stack.size()
                                + ", there is a fleet ahead)");
                        System.out.println("  timeToTarget = " + fmt(timeToTarget) + " (this car's time) > stack.peek() = "
                                + fmt(stack.peek()) + " (time of the fleet directly ahead)");
                        System.out.println("  this car is slower to the target than the fleet ahead, so it never"
                                + " catches up -> new fleet");
                    }

                    stack.push(timeToTarget);
                    System.out.println("stack.push(timeToTarget)");
                    System.out.println("  pushed arrival time " + fmt(timeToTarget)
                            + " for the new fleet led by the car at position " + p
                            + " -> stack size: " + (stack.size() - 1) + " -> " + stack.size());
                    System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
                } else {
                    // Print-only: explain why this car is not pushed.
                    // Reached when NOT (stack.isEmpty() || timeToTarget > stack.peek())
                    //   -> !stack.isEmpty() && timeToTarget <= stack.peek()
                    //  - !stack.isEmpty(): there is a fleet ahead.
                    //  - timeToTarget <= stack.peek(): this car would reach the target no later
                    //    than that fleet.
                    //  Together: the car catches the fleet ahead and joins it. Two situations:
                    //  - timeToTarget < stack.peek(): it catches the fleet BEFORE the target, then
                    //    has to slow down to the fleet's speed. e.g. target 12: fleet at 5,
                    //    speed 1 -> 7.0; car at 3, speed 3 -> 3.0.
                    //  - timeToTarget == stack.peek(): it reaches the fleet exactly AT the target.
                    //    e.g. target 12: fleet at 10, speed 2 -> 1.0; car at 8, speed 4 -> 1.0.
                    //  In both, the fleet arrives at its own time stack.peek() (the car cannot
                    //  pass it), so leaving the stack as it is is right for both.
                    System.out.println("!stack.isEmpty() && timeToTarget <= stack.peek()");
                    System.out.println("  stack.isEmpty() is false (stack.size() = " + stack.size()
                            + ", there is a fleet ahead)");
                    System.out.println("  timeToTarget = " + fmt(timeToTarget) + " (this car's time) <= stack.peek() = "
                            + fmt(stack.peek()) + " (time of the fleet directly ahead)");
                    // Print-only: name which of the two situations this is
                    // Java note: timeToTarget is a double, so == unboxes the Double and compares values.
                    if (timeToTarget == stack.peek()) {
                        System.out.println("  equal times -> this car reaches the fleet ahead exactly at the target"
                                + " -> still one fleet");
                    } else {
                        System.out.println("  this car's time is smaller -> it catches the fleet ahead before the"
                                + " target and then has to slow down to the fleet's speed");
                    }
                    System.out.println("  -> joins that fleet (arrives at " + fmt(stack.peek()) + "), nothing pushed");
                }

                System.out.println("End of i = " + i + ":");
                System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
            }

            // Print-only: explain why the for loop ended
            System.out.println("\ni >= pair.length");
            System.out.println("  every car checked, from the closest to the target (i = 0) back to the"
                    + " furthest (i = " + (pair.length - 1) + ")");
            System.out.println("  stack (fleet arrival times, top first): " + fmtList(stack));
            // Each time on the stack is one fleet that reaches the target.
            System.out.println("  each time on the stack is one fleet -> " + stack.size() + " fleet(s)");
            System.out.println("\nFinal result: " + stack.size());
            return stack.size();
        }
    }

    /*
    // Java Solution
    class Solution {
        public int carFleet(int target, int[] position, int[] speed) {
            int[][] pair = new int[position.length][2];
            for (int i = 0; i < position.length; i++) {
                pair[i] = new int[]{position[i], speed[i]};
            }

            Deque<Double> stack = new ArrayDeque<>();
            Arrays.sort(pair, (a, b) -> Integer.compare(b[0], a[0]));

            for (int i = 0; i < pair.length; i++) {
                int p = pair[i][0];
                int s = pair[i][1];
                double timeToTarget = (double) (target - p) / s;
                if (stack.isEmpty() || timeToTarget > stack.peek()) {
                    stack.push(timeToTarget);
                }
            }
            return stack.size();
        }
    }
    */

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
        // >>> SUGGESTED ORDER: 8, 6 (best test: the rare tie at the target + a chain join), 5 (the rare tie, 2 cars), 1, 2, 3, 7, 4 <<<

        // Test 1 hits every branch (LeetCode Example 1): stack.isEmpty() (i = 0, position 10),
        // joins with an equal time (i = 1, position 8: 1.000 <= 1.000, the tie at the target),
        // timeToTarget > stack.peek() (i = 2, position 5: 7.000 > 1.000), joins with a smaller
        // time (i = 3, position 3: 3.000 <= 7.000), new fleet again (i = 4, position 0:
        // 12.000 > 7.000). The loop can only end one way (i >= pair.length). The input is
        // unsorted, so the sort step also matters.
        int target1 = 12;
        int[] position1 = {10, 8, 0, 5, 3};
        int[] speed1 = {2, 4, 1, 1, 3};
        System.out.println("Test 1: " + solution.carFleet(target1, position1, speed1));    // 3
        System.out.println("-----------------");

        // // LeetCode Example 2. Single car: one fleet, the main loop runs once
        // int target2 = 10;
        // int[] position2 = {3};
        // int[] speed2 = {3};
        // System.out.println("Test 2: " + solution.carFleet(target2, position2, speed2));    // 1
        // System.out.println("-----------------");

        // // LeetCode Example 3. Every car catches the slow car in front: all join one fleet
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

        // Rare branch (ordinary inputs rarely reach it):
        //  - Join with an EQUAL time (timeToTarget == stack.peek()): this car must reach the target
        //    at exactly the same moment as the fleet ahead, so (target - p) / s must give the same
        //    value for both cars. With random positions and speeds the two fractions almost never
        //    match, so a join usually happens with a strictly smaller time. This tie is what
        //    decides > vs >=.

        // // At i = 1, the car at 0 needs 10 / 2 = 5.000 and the fleet at 5 needs 5 / 1 = 5.000
        // // -> timeToTarget = 5.000 <= stack.peek() = 5.000: they meet exactly at the target.
        // // With >= instead of >, this would return 2.
        // int target5 = 10;
        // int[] position5 = {0, 5};
        // int[] speed5 = {2, 1};
        // System.out.println("Test 5: " + solution.carFleet(target5, position5, speed5));    // 1
        // System.out.println("-----------------");

        // // Best test to start with: 3 cars show a join with a smaller time, then the rare tie,
        // // compared with the lead fleet's time and not with the joined car's time.
        // // At i = 1, the car at 4 needs 2.000 <= 4.000 -> joins, 2.000 is never pushed.
        // // At i = 2, the car at 2 needs 8 / 2 = 4.000 -> timeToTarget = 4.000 <= stack.peek() = 4.000.
        // // If it were compared with the joined car's 2.000, 4.000 > 2.000 would wrongly start a
        // // new fleet: the car at 4 is stuck behind the car at 6 and only arrives at 4.000.
        // int target6 = 10;
        // int[] position6 = {2, 4, 6};
        // int[] speed6 = {2, 3, 1};
        // System.out.println("Test 6: " + solution.carFleet(target6, position6, speed6));    // 1
        // System.out.println("-----------------");

        // // Chain join: (5, 2) arrives at 2.500 <= 3.000 and joins, then (3, 3) arrives at
        // // 2.333 and is compared with the lead fleet's 3.000 (2.500 was never pushed), so it joins too
        // int target7 = 10;
        // int[] position7 = {3, 5, 7};
        // int[] speed7 = {3, 2, 1};
        // System.out.println("Test 7: " + solution.carFleet(target7, position7, speed7));    // 1
        // System.out.println("-----------------");

        // // Smallest run through the common branches: stack.isEmpty() (position 8), join with a
        // // smaller time (position 6: 1.000 <= 2.000), new fleet because slower (position 0: 10.000 > 2.000)
        // int target8 = 10;
        // int[] position8 = {0, 6, 8};
        // int[] speed8 = {1, 4, 1};
        // System.out.println("Test 8: " + solution.carFleet(target8, position8, speed8));    // 2
        // System.out.println("-----------------");
    }
}
