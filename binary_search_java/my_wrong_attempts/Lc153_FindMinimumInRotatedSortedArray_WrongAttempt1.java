// Run: java Lc153_FindMinimumInRotatedSortedArray_WrongAttempt1.java

import java.util.*;

public class Lc153_FindMinimumInRotatedSortedArray_WrongAttempt1 {

    // Print-only helper: shows each value with its index, e.g. [0]=4  [1]=5  [2]=1,
    // so pointers such as l, r and m can be read off directly.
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

    // Print-only helper: names one entry of nums with its value, e.g. nums[2] = 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String numsAt(int index, int value) {
        return "nums[" + index + "] = " + value;
    }

    // Print-only helper: the index of the smallest value in nums, e.g. 2 for [4, 5, 1, 2, 3].
    // It is only a check for the log, so the trace can say whether the minimum is still inside
    // the window. The solution never calls it.
    private static int minIndex(int[] nums) {
        int k = 0;
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] < nums[k]) {
                k = i;
            }
        }
        return k;
    }

    // Print-only helper: checks whether the minimum nums[minIdx] is still inside the window
    // nums[l..r], e.g. "OK: the minimum nums[2] = 1 is inside the window nums[0..4]".
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String windowCheck(int[] nums, int l, int r, int minIdx) {
        String min = "the minimum " + numsAt(minIdx, nums[minIdx]);
        if (l <= minIdx && minIdx <= r) {
            return "OK: " + min + " is inside the window nums[" + l + ".." + r + "]";
        }
        if (l > r) {
            return "WRONG: the window is empty (l = " + l + " > r = " + r + ") -> " + min
                    + " was never returned";
        }
        return "WRONG: " + min + " is outside the window nums[" + l + ".." + r
                + "] -> it can never be returned now";
    }

    // LeetCode 153. Find Minimum in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [1,2,3,4,5] -> [3,4,5,1,2]).
    // Return its smallest value in O(log n) time.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Binary Search on a rotated sorted array (the same plan as
    // binary_search_java/Lc153_FindMinimumInRotatedSortedArray.java, but without res).
    //  - If the window nums[l..r] has no drop (nums[l] < nums[r]), it is sorted -> return nums[l].
    //  - Otherwise look at nums[m]: nums[l] <= nums[m] means m is before the drop -> search
    //    right of m (l = m + 1); else m is after the drop -> search left of m (r = m - 1).
    //  ("Drop": the one place where a value is followed by a SMALLER value, e.g. 5 -> 1 in
    //   [4, 5, 1, 2, 3]. The value right after the drop is the minimum.)
    //
    // THE BUG has two parts, and each one alone makes it fail:
    //
    //  1. `<` in `if(nums[l] < nums[r])`: a one-value window (l == r) is never returned.
    //     With l == r the check is nums[l] < nums[l], which is always false. The code falls
    //     through: m = l, nums[l] <= nums[m] is true, l = m + 1 empties the window, the loop
    //     ends and -1 is returned. Every search that narrows down to one value ends like this.
    //     Smallest failing input: nums = [1].
    //       l = 0, r = 0: nums[0] < nums[0] is 1 < 1 = false. m = 0, nums[0] <= nums[0] -> l = 1.
    //       l = 1 > r = 0, so the loop ends -> the code returns -1, but the real answer is 1.
    //
    //  2. `r = m - 1` throws m away, but m can be the minimum itself. nums[l] > nums[m] means m
    //     is after the drop, so the minimum is nums[m] OR left of m. When nums[m] IS the minimum,
    //     the window nums[l..m-1] that is left holds only values before the drop, all bigger.
    //     nums = [4, 5, 1, 2, 3]: l = 0, r = 4, m = 2: nums[0] = 4 > nums[2] = 1 -> r = 1
    //     drops the minimum. Window [4, 5] is sorted -> the code returns 4, but the real answer is 1.
    //
    //   In short: it returns the right answer only when it stops at a sorted window of 2+ values
    //   that starts with the minimum. It returns -1 whenever the window narrows down to one value,
    //   and a too-big value when r = m - 1 drops the minimum and a sorted window of 2+ values follows.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - The search can stop at a sorted window of 2+ values before it ever narrows down to one
    //     value: [3, 4, 5, 1, 2]: m = 2, nums[0] = 3 <= nums[2] = 5 -> l = 3; window [1, 2] is
    //     sorted -> returns 1 (LeetCode example 1; example 2 works the same way).
    //   - A non-rotated array of 2+ values is sorted from the start: [11, 13, 15, 17] returns 11
    //     at the first check (LeetCode example 3).
    //   - In those runs m never lands on the minimum, so r = m - 1 never drops it.
    //   The answer goes wrong exactly when the window narrows down to one value or some m lands on
    //   the minimum. In a sweep of every rotated array of length 1 to 9, 28 of 45 fail.
    //
    // THE FIX: change both lines (with only one of the two it still fails: only `<=` is
    // WrongAttempt2, only `r = m` still fails 26 of the 45 arrays):
    //     if(nums[l] <= nums[r]){     // a one-value window is returned
    //     ...
    //         r = m;                  // keep m: it can be the minimum
    // With r = m the minimum never leaves the window. In that branch nums[l] > nums[m], so m != l,
    // so m > l and r = m still shrinks the window. A window of one value is returned by the `<=`
    // check, so the loop always ends with a return.
    // Time (fixed version): O(log n): each pass halves the window. Space: O(1): only l, r and m.
    // =================================================================================
    static class Solution {

        public int findMin(int[] nums) {
            // Print-only: index-labelled view of nums, so l, r and m can be read off directly
            String numsWithIndex = indexedView(nums);
            // Print-only: where the real minimum is (a check for the log only)
            int minIdx = minIndex(nums);
            System.out.println("Input: nums = " + Arrays.toString(nums));
            System.out.println("       " + numsWithIndex);
            System.out.println("  (check for the log) the real minimum is " + numsAt(minIdx, nums[minIdx]));

            int l = 0, r = nums.length - 1;
            System.out.println("int l = 0, r = nums.length - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole array");

            while(l <= r){
                System.out.println("\n=== l = " + l + ", r = " + r + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));

                // Print-only: a one-value window is where part 1 of the bug fires
                if (l == r) {
                    System.out.println("  BUG AHEAD: one-value window [" + nums[l] + "]: nums[l] < nums[r] is "
                            + nums[l] + " < " + nums[r] + " = false -> this window is never returned;"
                            + " it falls through to m, and l = m + 1 will empty it");
                }

                // BUG (part 1): `<` is false for a one-value window (nums[l] < nums[l]), so that
                // window is never returned. See THE FIX above: `<=`.
                // If the window has no drop, it is sorted, so nums[l] is its smallest value.
                if(nums[l] < nums[r]){
                    System.out.println("nums[l] < nums[r]");
                    System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(r, nums[r]) + " -> window nums["
                            + l + ".." + r + "] is sorted -> nums[l] = " + nums[l] + " is its smallest value");
                    System.out.println("return nums[l]");
                    // Print-only: is nums[l] really the minimum?
                    if (l == minIdx) {
                        System.out.println("  OK: nums[l] = " + nums[l] + " is the minimum");
                    } else {
                        System.out.println("  WRONG: returns " + nums[l] + ", but the minimum "
                                + numsAt(minIdx, nums[minIdx]) + " is outside this window"
                                + " (an earlier r = m - 1 dropped it)");
                    }
                    System.out.println("\nFinal result: " + nums[l] + " (what this wrong attempt returns)");
                    return nums[l];
                } else {
                    // Print-only: explain why the window is not returned
                    System.out.println("nums[l] >= nums[r]");
                    if (l == r) {
                        System.out.println("  l == r -> " + numsAt(l, nums[l]) + " is not < itself -> go on to m");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(r, nums[r])
                                + " -> the drop is inside this window -> check the middle");
                    }
                }

                // l + (r - l) / 2 is the overflow-safe form of (l + r) / 2: it never adds two big numbers.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> " + numsAt(m, nums[m]));

                // <= (not <) matters when m == l: nums[m] == nums[l] always means m == l (all values are
                // unique). In a two-value window [2, 1] (m == l), l = m + 1 keeps nums[r] = 1, the smaller
                // one; with < it would do r = m - 1 = -1 and lose it. This operator is not the bug.
                if(nums[l] <= nums[m]){
                    System.out.println("nums[l] <= nums[m]");
                    if (m == l) {
                        System.out.println("  m == l -> nums[m] == nums[l] (the same entry) -> search right of m");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(m, nums[m])
                                + " -> nums[l..m] has no drop -> the minimum is right of m");
                    }
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                    // Print-only: in a one-value window, l = m + 1 throws away the last value unreturned
                    if (prevL == r) {
                        if (m == minIdx) {
                            System.out.println("  WRONG: the window is now empty -> nums[m] = " + nums[m]
                                    + " was the minimum, and it was thrown away without being returned");
                        } else {
                            System.out.println("  the window is now empty -> nums[m] = " + nums[m]
                                    + " was thrown away without being returned");
                        }
                    }
                } else {
                    System.out.println("nums[l] > nums[m]");
                    System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(m, nums[m])
                            + " -> m is after the drop -> the minimum is nums[m] or left of m");
                    // Print-only: is nums[m] the minimum that r = m - 1 is about to throw away?
                    if (m == minIdx) {
                        System.out.println("  BUG AHEAD: nums[m] = " + nums[m]
                                + " IS the minimum, but r = m - 1 throws m away");
                    } else {
                        System.out.println("  nums[m] = " + nums[m] + " is not the minimum (the minimum "
                                + numsAt(minIdx, nums[minIdx]) + " is left of m) -> dropping m is safe here");
                    }
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    // BUG (part 2): drops m, which can be the minimum. See THE FIX above: r = m.
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r);
                System.out.println("  " + windowCheck(nums, l, r, minIdx));
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is empty -> nothing was returned in the loop");
            System.out.println("return -1");
            System.out.println("  WRONG: -1 is not even a value of nums; the minimum is " + numsAt(minIdx, nums[minIdx]));
            System.out.println("\nFinal result: -1 (what this wrong attempt returns)");
            return -1;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int findMin(int[] nums) {
            int l = 0, r = nums.length - 1;
            while(l <= r){
                if(nums[l] < nums[r]){
                    return nums[l];
                }
                int m = l + (r - l) / 2;
                if(nums[l] <= nums[m]){
                    l = m + 1;
                } else {
                    r = m - 1;
                }
            }
            return -1;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def findMin(self, nums: List[int]) -> int:
            l, r = 0, len(nums) - 1
            while l <= r:
                if nums[l] < nums[r]:
                    return nums[l]
                m = l + (r - l) // 2
                if nums[l] <= nums[m]:
                    l = m + 1
                else:
                    r = m - 1
            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (part 1), 4 (part 2), 3 (both parts), 2 (most branches), 5, 10, 6, 7, 8, 9, 11, 12 <<<

        // Best test to start with: the smallest failing input, part 1 of the bug alone.
        // The one-value window [1] is not returned (1 < 1 is false): m = 0, l = m + 1 empties the
        // window, the loop ends and -1 is returned.
        // Test 1 hits: BUG AHEAD (one-value window), nums[l] >= nums[r] with l == r,
        // nums[l] <= nums[m] with m == l, the WRONG empty window, the loop ending on l > r, return -1.
        // Not reached: nums[l] >= nums[r] with l < r, nums[l] <= nums[m] with m > l and a safe
        // r = m - 1 (Test 2), r = m - 1 dropping the minimum (Tests 3, 4), and the early return
        // (Test 4, and the passing Tests 6-9).
        int[] nums1 = {1};
        System.out.println("Test 1: " + solution.findMin(nums1));    // -1  (WRONG: correct is 1)
        System.out.println("-----------------");

        // // Most branches in one trace: at m = 3, nums[3] = 2 is not the minimum -> a safe r = m - 1;
        // // at m = 1, nums[0] = 6 < nums[1] = 7 -> l = 2; then the one-value window [1] is the minimum
        // // itself, and it is thrown away -> -1. Not reached: r = m - 1 dropping the minimum (Tests 3, 4)
        // // and the early return (Test 4). A run ends either with a return or with l > r, never both.
        // int[] nums2 = {6, 7, 1, 2, 3, 4, 5};
        // System.out.println("Test 2: " + solution.findMin(nums2));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Both parts in one trace: at m = 1, nums[1] = 1 is the minimum and r = m - 1 drops it
        // // (part 2); then the one-value window [3] is not returned either (part 1) -> -1
        // int[] nums3 = {3, 1, 2};
        // System.out.println("Test 3: " + solution.findMin(nums3));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Part 2 alone, with a wrong VALUE instead of -1: at m = 2, r = m - 1 drops the minimum 1;
        // // then window [4, 5] is sorted -> returns 4
        // int[] nums4 = {4, 5, 1, 2, 3};
        // System.out.println("Test 4: " + solution.findMin(nums4));    // 4  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Part 1 on a rotated array: at m == l = 0, l = m + 1 keeps the minimum; then the
        // // one-value window [1] IS the minimum, but it is not returned -> -1
        // int[] nums5 = {2, 1};
        // System.out.println("Test 5: " + solution.findMin(nums5));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: at m = 2, l = 3; window [1, 2] is sorted and starts with the
        // // minimum, so the search never narrows down to one value
        // int[] nums6 = {3, 4, 5, 1, 2};
        // System.out.println("Test 6: " + solution.findMin(nums6));    // 1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: at m = 3, l = 4; window [0, 1, 2] is sorted
        // int[] nums7 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 7: " + solution.findMin(nums7));    // 0  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: not rotated -> sorted at the first check
        // int[] nums8 = {11, 13, 15, 17};
        // System.out.println("Test 8: " + solution.findMin(nums8));    // 11  (correct)
        // System.out.println("-----------------");

        // // Smallest passing input: two sorted values -> returned at the first check
        // int[] nums9 = {1, 2};
        // System.out.println("Test 9: " + solution.findMin(nums9));    // 1  (correct)
        // System.out.println("-----------------");

        // // A safe r = m - 1 at m = 3, then r = m - 1 drops the minimum at m = 1, then the
        // // one-value window [7] is not returned -> -1
        // int[] nums10 = {7, 1, 2, 3, 4, 5, 6};
        // System.out.println("Test 10: " + solution.findMin(nums10));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Longer input (10 values): l = 5 at m = 4, then r = m - 1 drops the minimum at m = 7,
        // // then window [9, 10] is sorted -> returns 9
        // int[] nums11 = {4, 5, 6, 7, 8, 9, 10, 1, 2, 3};
        // System.out.println("Test 11: " + solution.findMin(nums11));    // 9  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Longer input, minimum at the last index: only l moves, down to the one-value window [1]
        // int[] nums12 = {2, 3, 4, 5, 6, 7, 8, 9, 10, 1};
        // System.out.println("Test 12: " + solution.findMin(nums12));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");
    }
}
