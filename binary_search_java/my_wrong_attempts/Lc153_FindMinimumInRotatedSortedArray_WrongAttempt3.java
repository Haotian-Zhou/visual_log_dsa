// Run: java Lc153_FindMinimumInRotatedSortedArray_WrongAttempt3.java

import java.util.*;

public class Lc153_FindMinimumInRotatedSortedArray_WrongAttempt3 {

    // Print-only helper: shows each value with its index, e.g. [0]=3  [1]=1  [2]=2,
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

    // Print-only helper: names one entry of nums with its value, e.g. nums[1] = 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String numsAt(int index, int value) {
        return "nums[" + index + "] = " + value;
    }

    // Print-only helper: the index of the smallest value in nums, e.g. 1 for [3, 1, 2].
    // It is only a check for the log, so the trace can say whether the minimum is still inside
    // the window or in res. The solution never calls it.
    private static int minIndex(int[] nums) {
        int k = 0;
        for (int i = 1; i < nums.length; i++) {
            if (nums[i] < nums[k]) {
                k = i;
            }
        }
        return k;
    }

    // Print-only helper: checks whether the minimum nums[minIdx] can still be returned: inside the
    // window nums[l..r], or saved in res, e.g.
    // "OK for now: the minimum nums[1] = 1 is outside the window nums[0..0], but res = 1 still holds it".
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String windowCheck(int[] nums, int l, int r, int res, int minIdx) {
        String min = "the minimum " + numsAt(minIdx, nums[minIdx]);
        if (l <= minIdx && minIdx <= r) {
            return "OK: " + min + " is inside the window nums[" + l + ".." + r + "]";
        }
        String window = "the window nums[" + l + ".." + r + "]";
        if (l > r) {
            window = "the window (empty: l = " + l + " > r = " + r + ")";
        }
        if (res == nums[minIdx]) {
            return "OK for now: " + min + " is outside " + window + ", but res = " + res + " still holds it";
        }
        return "WRONG: " + min + " is outside " + window + ", and res = " + res
                + " does not hold it -> it can never be returned now";
    }

    // LeetCode 153. Find Minimum in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [1,2,3,4,5] -> [3,4,5,1,2]).
    // Return its smallest value in O(log n) time.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Binary Search on a rotated sorted array, plus res (the same plan
    // as binary_search_java/Lc153_FindMinimumInRotatedSortedArray.java).
    //  - If the window nums[l..r] has no drop (nums[l] < nums[r]), it is sorted -> return nums[l].
    //  - Otherwise look at nums[m] and save it in res, because r = m - 1 may throw m away.
    //    nums[l] <= nums[m] means m is before the drop -> search right of m (l = m + 1); else m
    //    is after the drop -> search left of m (r = m - 1).
    //  - If the loop ends without a return, return res.
    //  ("Drop": the one place where a value is followed by a SMALLER value, e.g. 3 -> 1 in
    //   [3, 1, 2]. The value right after the drop is the minimum.)
    // Compared with WrongAttempt1, this keeps `<` in the first check and adds res.
    //
    // THE BUG: res keeps only the LAST nums[m], not the smallest, and the early return ignores res.
    //   The idea is right: r = m - 1 can throw away the minimum (when m lands on it), so res must
    //   keep it. But res fails to keep it in two ways:
    //
    //   1. `res = nums[m]` overwrites res every pass. After r = m - 1 drops the minimum, a later
    //      pass checks a bigger nums[m], and res forgets the minimum.
    //      Smallest failing input: nums = [3, 1, 2].
    //        l = 0, r = 2: nums[0] = 3 < nums[2] = 2 is false. m = 1: res = nums[1] = 1 (the
    //        minimum). nums[0] = 3 > nums[1] = 1 -> r = m - 1 = 0 drops it, but res still holds it.
    //        l = 0, r = 0: 3 < 3 is false. m = 0: res = nums[0] = 3 overwrites the minimum.
    //        nums[0] <= nums[0] -> l = 1. l = 1 > r = 0, the loop ends -> the code returns res = 3,
    //        but the real answer is 1.
    //
    //   2. `return nums[l]` ignores res. When r = m - 1 drops the minimum and a sorted window of
    //      2+ values follows, the minimum is only in res, but the code returns that window's nums[l].
    //        nums = [4, 5, 1, 2, 3]: m = 2: res = 1; r = 1 drops the minimum. Window [4, 5] is
    //        sorted -> the code returns 4, while res = 1.
    //
    //   In short: it fails exactly when some pass picks m = the index of the minimum, and then it
    //   always returns a too-big value.
    //   It returns exactly what WrongAttempt2 returns, on every input (checked on every rotated
    //   array up to length 12). The loop can only end with l = m + 1 in a one-value window
    //   (l == r == m), so the last res = nums[m] is always that one value, which is exactly the
    //   value WrongAttempt2's `<=` returns for that window. So res ends up only fixing the
    //   one-value window (part 1 of WrongAttempt1's bug), like `<=` did.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - m never lands on the minimum, so the search reaches a sorted window that starts with it:
    //     [3, 4, 5, 1, 2]: m = 2, nums[0] = 3 <= nums[2] = 5 -> l = 3; window [1, 2] returns 1
    //     (LeetCode example 1; example 2 works the same way; example 3 is sorted from the start).
    //   - r = m - 1 is safe when nums[m] is not the minimum (the minimum is then left of m):
    //     [5, 1, 2, 3, 4]: m = 2, nums[2] = 2 -> r = 1, and the minimum nums[1] = 1 stays.
    //   - When the search narrows down to the minimum alone, res saves it: [2, 1]: window [1]:
    //     res = nums[1] = 1, l = m + 1 empties the window, the loop ends -> returns res = 1.
    //   The answer goes wrong only when some m lands on the minimum. In a sweep of every rotated
    //   array of length 1 to 9, 14 of 45 fail.
    //
    // Note (not a problem): the starting value res = nums[l] is never returned. The first pass
    // either returns nums[l] or sets res = nums[m] before the loop can end.
    //
    // THE FIX: keep the SMALLEST value seen in res, and use res in the early return too:
    //     res = Math.min(res, nums[m]);
    //     ...
    //         return Math.min(res, nums[l]);
    // Both are needed: with only the first, 5 of the 45 arrays still fail (e.g. [4, 5, 1, 2, 3]);
    // with only the second, 9 still fail (e.g. [3, 1, 2]). Then every value r = m - 1 drops was
    // already counted in res, and the early return compares the sorted window's smallest value
    // with it. (This is the solution in binary_search_java/Lc153_FindMinimumInRotatedSortedArray.java,
    // which writes res = Math.min(res, nums[l]); break; instead of the return.)
    // One-line alternative: r = m; (as in WrongAttempt2's fix). Then the minimum never leaves the
    // window, and res is not needed.
    // Time (fixed version): O(log n): each pass halves the window. Space: O(1): only l, r, m and res.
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

            // This starting value is never returned: the first pass either returns nums[l] or sets
            // res = nums[m] before the loop can end.
            int res = nums[l];
            System.out.println("int res = nums[l]");
            System.out.println("  res = " + res);

            while(l <= r){
                System.out.println("\n=== l = " + l + ", r = " + r + ", res = " + res + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1)));

                // If the window has no drop, it is sorted, so nums[l] is its smallest value.
                // < (not <=) means a one-value window is not returned here: it goes on to m, where
                // res = nums[m] saves its value before l = m + 1 empties the window.
                if(nums[l] < nums[r]){
                    System.out.println("nums[l] < nums[r]");
                    System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(r, nums[r]) + " -> window nums["
                            + l + ".." + r + "] is sorted -> nums[l] = " + nums[l] + " is its smallest value");
                    System.out.println("return nums[l]");
                    // Print-only: is nums[l] really the minimum?
                    if (l == minIdx) {
                        System.out.println("  OK: nums[l] = " + nums[l] + " is the minimum");
                    } else if (res == nums[minIdx]) {
                        System.out.println("  WRONG: returns nums[l] = " + nums[l] + " and ignores res = " + res
                                + ", which holds the minimum " + numsAt(minIdx, nums[minIdx]));
                    } else {
                        System.out.println("  WRONG: returns " + nums[l] + ", but the minimum is "
                                + numsAt(minIdx, nums[minIdx]));
                    }
                    System.out.println("\nFinal result: " + nums[l] + " (what this wrong attempt returns)");
                    // BUG (part 2): ignores res, which may hold a smaller value that r = m - 1 dropped.
                    // See THE FIX above: return Math.min(res, nums[l]);
                    return nums[l];
                } else {
                    // Print-only: explain why the window is not returned
                    System.out.println("nums[l] >= nums[r]");
                    if (l == r) {
                        System.out.println("  l == r -> one-value window: " + numsAt(l, nums[l])
                                + " is not < itself -> go on to m");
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

                // Print-only: res before the update, to show before -> after
                int prevRes = res;
                // BUG (part 1): overwrites res, so it keeps only the LAST nums[m], not the smallest.
                // See THE FIX above: res = Math.min(res, nums[m]);
                res = nums[m];
                System.out.println("res = nums[m]");
                System.out.println("  res: " + prevRes + " -> " + res);
                // Print-only: did this overwrite the minimum?
                if (prevRes == nums[minIdx] && res != prevRes) {
                    System.out.println("  WRONG: res held the minimum " + prevRes
                            + ", and res = nums[m] overwrote it with " + res + " -> the minimum is lost");
                } else {
                    System.out.println("  (res keeps only the LAST nums[m] checked, not the smallest)");
                }

                // <= (not <) matters when m == l: nums[m] == nums[l] always means m == l (all values are
                // unique). In a two-value window [2, 1] (m == l), l = m + 1 keeps nums[r] = 1, the smaller
                // one. This operator is not the bug.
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
                    // Print-only: in a one-value window, l = m + 1 empties the window; only res keeps the value
                    if (prevL == r) {
                        System.out.println("  the window is now empty -> res = nums[m] = " + res
                                + " keeps the value just thrown away");
                    }
                } else {
                    System.out.println("nums[l] > nums[m]");
                    System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(m, nums[m])
                            + " -> m is after the drop -> the minimum is nums[m] or left of m");
                    // Print-only: is nums[m] the minimum that r = m - 1 is about to throw away?
                    if (m == minIdx) {
                        System.out.println("  nums[m] = " + nums[m] + " IS the minimum, and r = m - 1 throws m away"
                                + " -> from now on only res = " + res + " holds it");
                    } else {
                        System.out.println("  nums[m] = " + nums[m] + " is not the minimum (the minimum "
                                + numsAt(minIdx, nums[minIdx]) + " is left of m) -> dropping m is safe here");
                    }
                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    // r = m - 1 drops m, which can be the minimum; res is meant to keep it (see part 1).
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", res = " + res);
                System.out.println("  " + windowCheck(nums, l, r, res, minIdx));
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is empty -> return what res holds");
            System.out.println("return res");
            // Print-only: is res really the minimum?
            if (res == nums[minIdx]) {
                System.out.println("  OK: res = " + res + " is the minimum");
            } else {
                System.out.println("  WRONG: res = " + res + " is only the last nums[m] checked; the minimum "
                        + numsAt(minIdx, nums[minIdx]) + " was overwritten");
            }
            System.out.println("\nFinal result: " + res + " (what this wrong attempt returns)");
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int findMin(int[] nums) {
            int l = 0, r = nums.length - 1;
            int res = nums[l];
            while(l <= r){
                if(nums[l] < nums[r]){
                    return nums[l];
                }
                int m = l + (r - l) / 2;
                res = nums[m];
                if(nums[l] <= nums[m]){
                    l = m + 1;
                } else {
                    r = m - 1;
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def findMin(self, nums: List[int]) -> int:
            l, r = 0, len(nums) - 1
            res = nums[l]
            while l <= r:
                if nums[l] < nums[r]:
                    return nums[l]
                m = l + (r - l) // 2
                res = nums[m]
                if nums[l] <= nums[m]:
                    l = m + 1
                else:
                    r = m - 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (part 1), 3 (part 2), 2 (most branches), 4, 5, 6, 7, 8, 10, 9, 11, 12 <<<

        // Best test to start with: the smallest failing input, part 1 of the bug. At m = 1,
        // res = 1 (the minimum) and r = m - 1 drops it, but res holds it ("OK for now"). In the
        // one-value window [3], res = nums[0] = 3 overwrites it (WRONG), the loop ends, and res = 3
        // is returned.
        // Test 1 hits: nums[l] >= nums[r] with l < r and with l == r, nums[l] > nums[m] with m on the
        // minimum, nums[l] <= nums[m] with m == l, res overwriting the minimum, the window becoming
        // empty, the loop ending on l > r, and return res with WRONG.
        // Not reached: a safe r = m - 1 (Test 2), l = m + 1 with m > l (Tests 4, 5, 10), and the
        // early return nums[l] (Test 3 wrong, Tests 4-6 right). A run ends either with that return
        // or with l > r, never both.
        int[] nums1 = {3, 1, 2};
        System.out.println("Test 1: " + solution.findMin(nums1));    // 3  (WRONG: correct is 1)
        System.out.println("-----------------");

        // // Most branches in one trace: at m = 3, a safe r = m - 1; at m = 1, res = 1 and r = m - 1
        // // drops the minimum; in the one-value window [7], res = 7 overwrites it -> returns 7
        // int[] nums2 = {7, 1, 2, 3, 4, 5, 6};
        // System.out.println("Test 2: " + solution.findMin(nums2));    // 7  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Part 2: at m = 2, res = 1 and r = m - 1 drops the minimum; window [4, 5] is sorted ->
        // // returns nums[l] = 4 and ignores res = 1
        // int[] nums3 = {4, 5, 1, 2, 3};
        // System.out.println("Test 3: " + solution.findMin(nums3));    // 4  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: at m = 2, l = 3; window [1, 2] is sorted. m never lands on 1.
        // int[] nums4 = {3, 4, 5, 1, 2};
        // System.out.println("Test 4: " + solution.findMin(nums4));    // 1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: at m = 3, l = 4; window [0, 1, 2] is sorted
        // int[] nums5 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 5: " + solution.findMin(nums5));    // 0  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: not rotated -> sorted at the first check
        // int[] nums6 = {11, 13, 15, 17};
        // System.out.println("Test 6: " + solution.findMin(nums6));    // 11  (correct)
        // System.out.println("-----------------");

        // // PASSES thanks to res: at m == l = 0, l = 1; in the one-value window [1], res = 1, then
        // // l = m + 1 empties the window and res = 1 is returned (WrongAttempt1 returns -1 here)
        // int[] nums7 = {2, 1};
        // System.out.println("Test 7: " + solution.findMin(nums7));    // 1  (correct)
        // System.out.println("-----------------");

        // // PASSES even though r = m - 1 runs: at m = 2, nums[2] = 2 is not the minimum, so the
        // // minimum nums[1] = 1 stays; the search narrows down to [1] and res = 1 is returned
        // int[] nums8 = {5, 1, 2, 3, 4};
        // System.out.println("Test 8: " + solution.findMin(nums8));    // 1  (correct)
        // System.out.println("-----------------");

        // // One value: the starting res = 1 is overwritten by res = nums[0] = 1, then returned
        // int[] nums9 = {1};
        // System.out.println("Test 9: " + solution.findMin(nums9));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input that PASSES: a safe r = m - 1 (m = 3), l = m + 1 with m > l (m = 1), then
        // // the one-value window [1] is saved in res
        // int[] nums10 = {6, 7, 1, 2, 3, 4, 5};
        // System.out.println("Test 10: " + solution.findMin(nums10));    // 1  (correct)
        // System.out.println("-----------------");

        // // Longer input that FAILS by part 2: l = 5 at m = 4, then res = 1 and r = m - 1 drops the
        // // minimum at m = 7; window [9, 10] is sorted -> returns 9 and ignores res = 1
        // int[] nums11 = {4, 5, 6, 7, 8, 9, 10, 1, 2, 3};
        // System.out.println("Test 11: " + solution.findMin(nums11));    // 9  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Longer input that FAILS by part 1: the search narrows down to [10] after r = m - 1 drops
        // // the minimum, and res = 10 overwrites it
        // int[] nums12 = {10, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        // System.out.println("Test 12: " + solution.findMin(nums12));    // 10  (WRONG: correct is 1)
        // System.out.println("-----------------");
    }
}
