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
        // back to the car furthest away. For each car, compute timeToTarget = (target - p) / s,
        // the time it would need to reach the target if the road were empty.
        // The stack holds one arrival time per fleet. This car's timeToTarget is pushed, then
        // compared with stack[-2], the arrival time of the fleet directly ahead:
        //  - timeToTarget <= stack[-2]: the car catches that fleet on the way or exactly at the
        //    target (it cannot pass), so it merges: its time is popped and the fleet keeps its
        //    own, larger arrival time.
        //  - timeToTarget > stack[-2]: the car arrives later and never catches it -> new fleet,
        //    its time stays on the stack.
        // Why a stack fits: the only fleet that can block the current car is the nearest one
        // ahead, which is always the most recently kept time (the top before this push).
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
            System.out.println("Arrays.sort(pair, (a, b) -> a[0] != b[0] ? Integer.compare(a[0], b[0])"
                    + " : Integer.compare(a[1], b[1]))");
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

                // Original-code quirk: every car is pushed first and popped again if it merges.
                // This is still correct: a merged car's time is removed right after it is added,
                // so the stack ends up the same as if it had never been pushed.
                // Usual interview form (check first, push only a new fleet, read only the top):
                //     if (stack.isEmpty() || timeToTarget > stack.peek()) {
                //         stack.push(timeToTarget);
                //     }
                // Python: stack.append(time_to_target)
                stack.add(timeToTarget);
                System.out.println("stack.add(timeToTarget)");
                System.out.println("  car at position " + p + " pushed with arrival time " + fmt(timeToTarget));
                System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));

                // stack[-1] is this car, stack[-2] is the fleet directly ahead of it.
                // If this car would arrive at or before that fleet, it catches up on the way
                // (or exactly at the target) and is stuck behind it -> same fleet.
                // One `if` (not a `while`) is enough: every time already on the stack belongs
                // to a fleet ahead, and stack[-2] is the nearest one; once this car is blocked
                // by it, the fleets further ahead no longer matter for it.
                //
                // <= (not <) matters when stack[-1] == stack[-2] (this car's time == the time
                // of the fleet ahead):
                //  - Equality happens when (target - p) / s is the same for both, e.g. target 10:
                //    the fleet at 5 with speed 1 needs 5 / 1 = 5.0, the car at 0 with speed 2
                //    needs 10 / 2 = 5.0. Equal fractions always give exactly the same double
                //    (division rounds the exact result to the nearest double), so a tie is never
                //    missed through rounding.
                //  - Equal times mean the car reaches the fleet exactly at the target, which the
                //    problem counts as one fleet, so the pop (merge) is right.
                //  - With <, target = 10, position = [0, 5], speed = [2, 1] would keep both
                //    times and return 2 (wrong: the answer is 1).
                //
                // The merge branch covers two situations:
                //  - stack[-1] < stack[-2]: the car catches the fleet BEFORE the target, then has
                //    to slow down to the fleet's speed. e.g. target 12: fleet at 5, speed 1 -> 7.0;
                //    car at 3, speed 3 -> 3.0.
                //  - stack[-1] == stack[-2]: the car reaches the fleet exactly AT the target.
                //    e.g. target 12: fleet at 10, speed 2 -> 1.0; car at 8, speed 4 -> 1.0.
                //  In both, the fleet arrives at its own time stack[-2] (the car cannot pass it),
                //  so popping the car's time and keeping stack[-2] is right for both.
                // Python: if len(stack) >= 2 and stack[-1] <= stack[-2]:
                // Java note: stack.get(...) returns a boxed Double. <= unboxes both sides to
                // double, so it compares values (only == on two boxed values compares references).
                if (stack.size() >= 2 && stack.get(stack.size() - 1) <= stack.get(stack.size() - 2)) {
                    System.out.println("stack.size() >= 2 && stack.get(stack.size() - 1) <= stack.get(stack.size() - 2)");
                    System.out.println("  stack.size() = " + stack.size() + " >= 2 (there is a fleet ahead of this car)");
                    System.out.println("  stack.get(stack.size() - 1) = " + fmt(stack.get(stack.size() - 1))
                            + " (this car's time) <= stack.get(stack.size() - 2) = "
                            + fmt(stack.get(stack.size() - 2)) + " (time of the fleet directly ahead)");
                    // Print-only: name which of the two merge situations this is
                    // Java note: timeToTarget is a double, so == unboxes the Double and compares values.
                    if (timeToTarget == stack.get(stack.size() - 2)) {
                        System.out.println("  equal times -> this car reaches the fleet ahead exactly at the target"
                                + " -> still one fleet");
                    } else {
                        System.out.println("  this car's time is smaller -> it catches the fleet ahead before the"
                                + " target and then has to slow down to the fleet's speed");
                    }

                    // The car joins the fleet ahead, which keeps its own (slower) arrival time.
                    // Python: stack.pop()
                    // Java note: remove(int) removes by index (here the last one) and returns the
                    // removed value; remove(Object) would instead remove a matching value.
                    stack.remove(stack.size() - 1);
                    System.out.println("stack.remove(stack.size() - 1)");
                    System.out.println("  removed this car's time " + fmt(timeToTarget)
                            + " -> merged into the fleet ahead (arrives at " + fmt(stack.get(stack.size() - 1))
                            + ") -> stack size: " + (stack.size() + 1) + " -> " + stack.size());
                    System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
                } else {
                    // Print-only: explain why this car stays as its own fleet.
                    // Reached when NOT (stack.size() >= 2 && stack[-1] <= stack[-2])
                    //   -> stack.size() < 2 || stack[-1] > stack[-2]
                    //  - stack.size() < 2: only this car's time is on the stack, no fleet ahead.
                    //  - stack[-1] > stack[-2]: this car needs longer than the fleet ahead, so it
                    //    never catches it.
                    //  Either way, nothing blocks this car: it leads a new fleet, and its time stays.
                    if (stack.size() < 2) {
                        System.out.println("stack.size() < 2");
                        System.out.println("  stack.size() = " + stack.size()
                                + " < 2 (only this car's time is on the stack) -> no fleet ahead"
                                + " -> it leads a new fleet");
                    } else {
                        System.out.println("stack.size() >= 2 && stack.get(stack.size() - 1) > stack.get(stack.size() - 2)");
                        System.out.println("  stack.size() = " + stack.size() + " >= 2 (there is a fleet ahead of this car)");
                        System.out.println("  stack.get(stack.size() - 1) = " + fmt(stack.get(stack.size() - 1))
                                + " (this car's time) > stack.get(stack.size() - 2) = "
                                + fmt(stack.get(stack.size() - 2)) + " (time of the fleet directly ahead)");
                        System.out.println("  this car is slower to the target than the fleet ahead, so it never"
                                + " catches up -> new fleet");
                    }
                }

                System.out.println("End of i = " + i + ":");
                System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
            }

            // Print-only: explain why the for loop ended
            System.out.println("\ni < 0");
            System.out.println("  every car checked, from the closest to the target (i = " + (pair.length - 1)
                    + ") back to the furthest (i = 0)");
            System.out.println("  stack (fleet arrival times, bottom -> top): " + fmtList(stack));
            // Each time left on the stack is one fleet that reaches the target.
            System.out.println("  each remaining time is one fleet -> " + stack.size() + " fleet(s)");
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

            List<Double> stack = new ArrayList<>();
            Arrays.sort(pair, (a, b) -> a[0] != b[0]
                    ? Integer.compare(a[0], b[0])
                    : Integer.compare(a[1], b[1]));

            for (int i = pair.length - 1; i >= 0; i--) {
                int p = pair[i][0];
                int s = pair[i][1];
                double timeToTarget = (double) (target - p) / s;
                stack.add(timeToTarget);
                if (stack.size() >= 2 && stack.get(stack.size() - 1) <= stack.get(stack.size() - 2)) {
                    stack.remove(stack.size() - 1);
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
        // >>> SUGGESTED ORDER: 8, 6 (best test: the rare tie at the target + a chain merge), 5 (the rare tie, 2 cars), 1, 2, 3, 7, 4 <<<

        // Test 1 hits every branch (LeetCode Example 1): stack.size() < 2 (i = 4, position 10),
        // merge with an equal time (i = 3, position 8: 1.000 <= 1.000, the tie at the target),
        // new fleet because slower (i = 2, position 5: 7.000 > 1.000), merge with a smaller
        // time (i = 1, position 3: 3.000 <= 7.000), new fleet again (i = 0, position 0:
        // 12.000 > 7.000). The loop can only end one way (i < 0). The input is unsorted,
        // so the sort step also matters.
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

        // // LeetCode Example 3. Every car catches the slow car in front: all merge into one fleet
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
        //  - Merge with an EQUAL time (stack[-1] == stack[-2]): this car must reach the target at
        //    exactly the same moment as the fleet ahead, so (target - p) / s must give the same
        //    value for both cars. With random positions and speeds the two fractions almost never
        //    match, so the merge usually happens with a strictly smaller time. This tie is what
        //    decides <= vs <.

        // // At i = 0, the car at 0 needs 10 / 2 = 5.000 and the fleet at 5 needs 5 / 1 = 5.000
        // // -> stack.get(1) = 5.000 <= stack.get(0) = 5.000: they meet exactly at the target.
        // // With < instead of <=, this would return 2.
        // int target5 = 10;
        // int[] position5 = {0, 5};
        // int[] speed5 = {2, 1};
        // System.out.println("Test 5: " + solution.carFleet(target5, position5, speed5));    // 1
        // System.out.println("-----------------");

        // // Best test to start with: 3 cars show a merge with a smaller time, then the rare
        // // tie, compared with the lead fleet's time and not with the merged car's time.
        // // At i = 1, the car at 4 needs 2.000 <= 4.000 -> merges and its 2.000 is popped.
        // // At i = 0, the car at 2 needs 8 / 2 = 4.000 -> stack.get(1) = 4.000 <= stack.get(0) = 4.000.
        // // If it were compared with the popped 2.000, 4.000 > 2.000 would wrongly start a new
        // // fleet: the car at 4 is stuck behind the car at 6 and only arrives at 4.000.
        // int target6 = 10;
        // int[] position6 = {2, 4, 6};
        // int[] speed6 = {2, 3, 1};
        // System.out.println("Test 6: " + solution.carFleet(target6, position6, speed6));    // 1
        // System.out.println("-----------------");

        // // Chain merge: (5, 2) arrives at 2.500 <= 3.000 and merges, then (3, 3) arrives at 2.333
        // // and is compared with the lead fleet's 3.000 (not 2.500, which was popped), so it merges too
        // int target7 = 10;
        // int[] position7 = {3, 5, 7};
        // int[] speed7 = {3, 2, 1};
        // System.out.println("Test 7: " + solution.carFleet(target7, position7, speed7));    // 1
        // System.out.println("-----------------");

        // // Smallest run through the common branches: stack.size() < 2 (position 8), merge with a
        // // smaller time (position 6: 1.000 <= 2.000), new fleet because slower (position 0: 10.000 > 2.000)
        // int target8 = 10;
        // int[] position8 = {0, 6, 8};
        // int[] speed8 = {1, 4, 1};
        // System.out.println("Test 8: " + solution.carFleet(target8, position8, speed8));    // 2
        // System.out.println("-----------------");
    }
}
