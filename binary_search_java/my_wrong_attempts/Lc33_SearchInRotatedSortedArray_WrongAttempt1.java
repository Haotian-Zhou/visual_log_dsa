// Run: java Lc33_SearchInRotatedSortedArray_WrongAttempt1.java

import java.util.*;

public class Lc33_SearchInRotatedSortedArray_WrongAttempt1 {

    // Print-only helper: shows each value with its index, e.g. [0]=3  [1]=1,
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

    // Print-only helper: where target really is in nums, e.g. 1 for [3, 1] and target 1, or -1 if
    // it is not there. It is only a check for the log, so a wrong -1 can be caught. The solution
    // never calls it.
    private static int indexOf(int[] nums, int target) {
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == target) {
                return i;
            }
        }
        return -1;
    }

    // Print-only helper: checks whether target can still be found, i.e. whether it is inside the
    // window nums[l..r], e.g. "OK: target = 1 is at nums[3], inside the window nums[3..4]".
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String windowCheck(int target, int targetIdx, int l, int r) {
        if (targetIdx == -1) {
            return "OK: target = " + target + " is not in nums -> nothing can be lost";
        }
        String window = "the window nums[" + l + ".." + r + "]";
        if (l > r) {
            window = "the window (empty: l = " + l + " > r = " + r + ")";
        }
        if (l <= targetIdx && targetIdx <= r) {
            return "OK: target = " + target + " is at nums[" + targetIdx + "], inside " + window;
        }
        return "WRONG: target = " + target + " is at nums[" + targetIdx + "], outside " + window
                + " -> it can never be found now";
    }

    // LeetCode 33. Search in Rotated Sorted Array
    // nums is a sorted array of unique values that was rotated (e.g. [0,1,2,4,5,6,7] -> [4,5,6,7,0,1,2]).
    // Return the index of target in nums, or -1 if it is not there, in O(log n) time.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Binary Search on a rotated sorted array (the same plan as
    // binary_search_java/Lc33_SearchInRotatedSortedArray.java).
    //  - target == nums[m]: found -> return m.
    //  - Find the sorted half: nums[l] < nums[m] means nums[l..m] has no drop, so it is sorted;
    //    otherwise nums[m..r] is taken as the sorted half.
    //  - On the sorted half, one range check tells whether target can be in it: if so, search
    //    that half; if not, search the other half.
    //  ("Drop": the one place where a value is followed by a SMALLER value, e.g. 7 -> 0 in
    //   [4, 5, 6, 7, 0, 1, 2]. The value right after the drop is the minimum. A window nums[l..r]
    //   either contains the drop or is plain sorted.)
    //
    // THE BUG: `<` instead of `<=` in `if(nums[l] < nums[m])`.
    //   When m == l, the check is nums[l] < nums[l], always false, so the code goes to the else,
    //   which treats nums[m..r] as the sorted half. m == l only happens in a window of one or two
    //   values. In a two-value window [x, y] with x > y, nums[m..r] = [x, y] is NOT sorted: it
    //   holds the drop x -> y. Its range check nums[m] < target <= nums[r] (x < target <= y) can
    //   never hold, so the code always does r = m - 1 and throws away nums[r] = y without checking it.
    //   Smallest failing input: nums = [3, 1], target = 1.
    //     l = 0, r = 1: m = 0, target = 1 != nums[0] = 3. nums[0] < nums[0] is 3 < 3 = false -> else.
    //     target <= nums[1] is 1 <= 1 = true, but target > nums[0] is 1 > 3 = false -> r = m - 1 = -1.
    //     l = 0 > r = -1, the loop ends -> the code returns -1, but the real answer is 1 (nums[1] = 1).
    //   In short: the y thrown away is always the value right after the drop, the array's minimum.
    //   So it fails exactly when target is the minimum and the search narrows down to the window
    //   [value before the drop, minimum]; it then returns -1. It never returns a wrong index (m is
    //   returned only when target == nums[m]), and it is never wrong when target is not in nums.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - target is not in nums: -1 is right whatever happens (LeetCode examples 2 and 3).
    //   - target is in nums but is not the minimum: the value thrown away is never target.
    //     [3, 1] with target 2 reaches the same window and throws 1 away, which does no harm.
    //   - target is the minimum, but the search finds it another way: LeetCode example 1,
    //     [4, 5, 6, 7, 0, 1, 2] with target 0: l = 4, then window [0, 1, 2] has m = 5 and the sorted
    //     left half [0, 1] holds target -> r = 4 -> m = 4 finds 0. The window [7, 0] never forms.
    //   - m == l in a window that IS sorted ([1, 3]) or has one value: the else branch's range
    //     check is right there ([1, 3] with target 3: l = 1, then found).
    //   In a sweep (every rotated array of length 1 to 9, every target equal to, between and
    //   around its values), 8 of 615 searches fail, all with target = the minimum.
    //
    // THE FIX: use <=:
    //     if(nums[l] <= nums[m]){
    // When m == l, the left half nums[l..m] is just nums[m]: one value, sorted by itself, and
    // already checked. Its range check nums[l] <= target < nums[m] cannot hold, so l = m + 1 moves
    // on to nums[r], the only value not checked yet. The else branch then runs only when
    // nums[l] > nums[m], where nums[m..r] really is sorted.
    // Time (fixed version): O(log n): each pass halves the window. Space: O(1): only l, r and m.
    // =================================================================================
    static class Solution {

        public int search(int[] nums, int target) {
            // Print-only: index-labelled view of nums, so l, r and m can be read off directly
            String numsWithIndex = indexedView(nums);
            // Print-only: where target really is (a check for the log only)
            int targetIdx = indexOf(nums, target);
            System.out.println("Input: nums = " + Arrays.toString(nums) + ", target = " + target);
            System.out.println("       " + numsWithIndex);
            if (targetIdx == -1) {
                System.out.println("  (check for the log) target = " + target + " is not in nums -> the right answer is -1");
            } else {
                System.out.println("  (check for the log) target = " + target + " is at nums[" + targetIdx
                        + "] -> the right answer is " + targetIdx);
            }

            int l = 0, r = nums.length - 1;
            System.out.println("int l = 0, r = nums.length - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole array");

            while(l <= r){
                System.out.println("\n=== l = " + l + ", r = " + r + " ===");
                System.out.println("  " + numsWithIndex);
                System.out.println("  window nums[l..r] = " + Arrays.toString(Arrays.copyOfRange(nums, l, r + 1))
                        + ", target = " + target);

                // l + (r - l) / 2 is the overflow-safe form of (l + r) / 2: it never adds two big numbers.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> " + numsAt(m, nums[m]));

                if(target == nums[m]){
                    System.out.println("target == nums[m]");
                    System.out.println("  target = " + target + " == " + numsAt(m, nums[m]) + " -> found");
                    System.out.println("return m");
                    System.out.println("\nFinal result: " + m + " (what this wrong attempt returns)");
                    return m;
                } else {
                    // Print-only: explain why the search goes on
                    System.out.println("target != nums[m]");
                    System.out.println("  target = " + target + " != " + numsAt(m, nums[m]) + " -> keep searching");
                }

                // Print-only: m == l is where the bug can fire. Name the situation before the check.
                if (m == l) {
                    if (l == r) {
                        System.out.println("  m == l: nums[l] < nums[m] is " + nums[l] + " < " + nums[m]
                                + " = false -> goes to the else. One-value window, and nums[m] was just checked"
                                + " -> either move empties the window: harmless");
                    } else if (nums[l] < nums[r]) {
                        System.out.println("  m == l: nums[l] < nums[m] is " + nums[l] + " < " + nums[m]
                                + " = false -> goes to the else, which treats nums[m..r] = ["
                                + nums[m] + ", " + nums[r] + "] as sorted. It really is sorted -> harmless");
                    } else {
                        System.out.println("  BUG AHEAD: m == l: nums[l] < nums[m] is " + nums[l] + " < " + nums[m]
                                + " = false -> goes to the else, which treats nums[m..r] = [" + nums[m] + ", "
                                + nums[r] + "] as sorted, but it holds the drop " + nums[m] + " -> " + nums[r]
                                + ". Its range check " + nums[m] + " < target <= " + nums[r]
                                + " can never hold -> r = m - 1 will throw away " + numsAt(r, nums[r])
                                + " without checking it");
                    }
                }

                // BUG: `<` is false when m == l (nums[l] < nums[l]), so a two-value window [x, y] with
                // x > y goes to the else and y is never checked. See THE FIX above: `<=`.
                // If nums[l] < nums[m], nums[l..m] has no drop: the left half is sorted.
                if(nums[l] < nums[m]){
                    System.out.println("nums[l] < nums[m]");
                    System.out.println("  " + numsAt(l, nums[l]) + " < " + numsAt(m, nums[m])
                            + " -> no drop between l and m -> left half nums[l..m] = "
                            + Arrays.toString(Arrays.copyOfRange(nums, l, m + 1)) + " is sorted");

                    // Is target inside the sorted left half, nums[l] <= target < nums[m]?
                    // < nums[m] (not <=): target == nums[m] already returned above.
                    // >= nums[l] (not >) matters: nums[l] is in the left half and not checked yet.
                    // With >, [4, 5, 6, 7, 0, 1, 2] with target 4 would go right and return -1.
                    if(target < nums[m] && target >= nums[l]){
                        System.out.println("target < nums[m] && target >= nums[l]");
                        System.out.println("  target = " + target + " < " + numsAt(m, nums[m]) + " (not past the left half's end)");
                        System.out.println("  target = " + target + " >= " + numsAt(l, nums[l]) + " (not before the left half's start)");
                        System.out.println("  -> target can only be in the left half -> search left of m");
                        // Print-only: r before the move, to show before -> after
                        int prevR = r;
                        r = m - 1;
                        System.out.println("r = m - 1");
                        System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                    } else{
                        System.out.println("!(target < nums[m] && target >= nums[l])");
                        if (target > nums[m]) {
                            System.out.println("  target = " + target + " > " + numsAt(m, nums[m])
                                    + " -> bigger than every value in the sorted left half -> search right of m");
                        } else {
                            System.out.println("  target = " + target + " < " + numsAt(l, nums[l])
                                    + " -> smaller than every value in the sorted left half"
                                    + " -> if it is in the window, it is after the drop -> search right of m");
                        }
                        // Print-only: l before the move, to show before -> after
                        int prevL = l;
                        l = m + 1;
                        System.out.println("l = m + 1");
                        System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                    }
                } else{
                    System.out.println("nums[l] >= nums[m]");
                    if (m == l) {
                        System.out.println("  m == l -> " + numsAt(l, nums[l]) + " == " + numsAt(m, nums[m])
                                + " (the same entry) -> right half nums[m..r] = "
                                + Arrays.toString(Arrays.copyOfRange(nums, m, r + 1)) + " is taken as sorted");
                    } else {
                        System.out.println("  " + numsAt(l, nums[l]) + " > " + numsAt(m, nums[m])
                                + " -> the drop is between l and m -> right half nums[m..r] = "
                                + Arrays.toString(Arrays.copyOfRange(nums, m, r + 1)) + " is sorted");
                    }

                    // Is target inside the "sorted" right half, nums[m] < target <= nums[r]?
                    // > nums[m] (not >=): target == nums[m] already returned above.
                    // <= nums[r] (not <) matters: nums[r] is in the right half and not checked yet.
                    // With <, [5, 1, 2, 3, 4] with target 4 would go left and return -1.
                    if(target <= nums[r] && target > nums[m]){
                        System.out.println("target <= nums[r] && target > nums[m]");
                        System.out.println("  target = " + target + " <= " + numsAt(r, nums[r]) + " (not past the right half's end)");
                        System.out.println("  target = " + target + " > " + numsAt(m, nums[m]) + " (not before the right half's start)");
                        System.out.println("  -> target can only be in the right half -> search right of m");
                        // Print-only: l before the move, to show before -> after
                        int prevL = l;
                        l = m + 1;
                        System.out.println("l = m + 1");
                        System.out.println("  l: " + prevL + " -> " + l + ", r = " + r);
                    } else{
                        System.out.println("!(target <= nums[r] && target > nums[m])");
                        // Print-only: each part with its values (in the bug's window both can look odd)
                        if (target <= nums[r]) {
                            System.out.println("  target <= nums[r]: " + target + " <= " + nums[r] + " = true");
                        } else {
                            System.out.println("  target <= nums[r]: " + target + " <= " + nums[r] + " = false");
                        }
                        if (target > nums[m]) {
                            System.out.println("  target > nums[m]: " + target + " > " + nums[m] + " = true");
                        } else {
                            System.out.println("  target > nums[m]: " + target + " > " + nums[m] + " = false");
                        }
                        System.out.println("  -> target is taken as not in the right half -> search left of m");
                        // Print-only: is the value at r about to be thrown away unchecked (the bug's window)?
                        boolean bugWindow = m == l && r == l + 1 && nums[l] > nums[r];
                        // Print-only: r before the move, to show before -> after
                        int prevR = r;
                        r = m - 1;
                        System.out.println("r = m - 1");
                        System.out.println("  r: " + prevR + " -> " + r + ", l = " + l);
                        if (bugWindow) {
                            if (nums[prevR] == target) {
                                System.out.println("  WRONG: " + numsAt(prevR, nums[prevR])
                                        + " was thrown away without being checked, and it IS target");
                            } else {
                                System.out.println("  " + numsAt(prevR, nums[prevR])
                                        + " was thrown away without being checked, but it is not target -> harmless here");
                            }
                        }
                    }
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r);
                System.out.println("  " + windowCheck(target, targetIdx, l, r));
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is empty -> target was not found");
            System.out.println("return -1");
            // Print-only: is -1 really right?
            if (targetIdx == -1) {
                System.out.println("  OK: target = " + target + " is not in nums");
            } else {
                System.out.println("  WRONG: target = " + target + " is at nums[" + targetIdx + "]");
            }
            System.out.println("\nFinal result: -1 (what this wrong attempt returns)");
            return -1;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int search(int[] nums, int target) {
            int l = 0, r = nums.length - 1;
            while(l <= r){
                int m = l + (r - l) / 2;
                if(target == nums[m]){
                    return m;
                }
                if(nums[l] < nums[m]){
                    if(target < nums[m] && target >= nums[l]){
                        r = m - 1;
                    } else{
                        l = m + 1;
                    }
                } else{
                    if(target <= nums[r] && target > nums[m]){
                        l = m + 1;
                    } else{
                        r = m - 1;
                    }
                }
            }
            return -1;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def search(self, nums: List[int], target: int) -> int:
            l, r = 0, len(nums) - 1
            while l <= r:
                m = l + (r - l) // 2
                if target == nums[m]:
                    return m
                if nums[l] < nums[m]:
                    if target < nums[m] and target >= nums[l]:
                        r = m - 1
                    else:
                        l = m + 1
                else:
                    if target <= nums[r] and target > nums[m]:
                        l = m + 1
                    else:
                        r = m - 1
            return -1
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (most branches), 3, 4, 5, 6, 7, 9 (harmless bug window), 10, 8, 11, 12, 13 <<<

        // Best test to start with: the smallest failing input. At m == l = 0, the window [3, 1] goes
        // to the else (BUG AHEAD), which takes [3, 1] as sorted; 1 > 3 is false -> r = m - 1 throws
        // nums[1] = 1 away unchecked (WRONG), and -1 is returned.
        // Test 1 hits: target != nums[m], BUG AHEAD, nums[l] >= nums[m] with m == l, the else's
        // r = m - 1 with its parts, the WRONG window check, the loop ending on l > r, return -1 with WRONG.
        // Not reached: nums[l] < nums[m] (Tests 2, 4), nums[l] > nums[m] (Tests 2, 3), the else's
        // l = m + 1 (Test 10), target == nums[m] (Tests 5, 8, 10-12), the harmless m == l windows
        // (Tests 6, 7, 9, 10). A search ends either with return m or with l > r, never both.
        int[] nums1 = {3, 1};
        System.out.println("Test 1: " + solution.search(nums1, 1));    // -1  (WRONG: correct is 1)
        System.out.println("-----------------");

        // // Most branches in one failing search: at m = 4, nums[0] = 7 > nums[4] = 2 (right half sorted),
        // // 1 < 2 -> r = 3; at m = 1, nums[0] = 7 < nums[1] = 8 (left half sorted), 1 < 7 -> l = 2;
        // // then the window [9, 1] (m == l = 2) throws away nums[3] = 1 -> -1
        // int[] nums2 = {7, 8, 9, 1, 2, 3, 4, 5, 6};
        // System.out.println("Test 2: " + solution.search(nums2, 1));    // -1  (WRONG: correct is 3)
        // System.out.println("-----------------");

        // // Right half sorted first (at m = 2, 1 < 2 -> r = 1), then the window [5, 1] throws 1 away
        // int[] nums3 = {5, 1, 2, 3, 4};
        // System.out.println("Test 3: " + solution.search(nums3, 1));    // -1  (WRONG: correct is 1)
        // System.out.println("-----------------");

        // // Left half sorted first (at m = 1, 1 < nums[0] = 2 -> l = 2), then the window [4, 1] throws 1 away
        // int[] nums4 = {2, 3, 4, 1};
        // System.out.println("Test 4: " + solution.search(nums4, 1));    // -1  (WRONG: correct is 3)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES although target is the minimum: l = 4 at m = 3; at m = 5 the
        // // sorted left half [0, 1] holds target -> r = 4; m = 4 finds 0. The window [7, 0] never forms.
        // int[] nums5 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 5: " + solution.search(nums5, 0));    // 4  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: target is not in nums, so -1 is right; it ends in the
        // // harmless one-value window [2] (m == l == r)
        // int[] nums6 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 6: " + solution.search(nums6, 3));    // -1  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: one value, target not in nums
        // int[] nums7 = {1};
        // System.out.println("Test 7: " + solution.search(nums7, 0));    // -1  (correct)
        // System.out.println("-----------------");

        // // PASSES: target is found at the first m, before the bug can matter
        // int[] nums8 = {3, 1};
        // System.out.println("Test 8: " + solution.search(nums8, 3));    // 0  (correct)
        // System.out.println("-----------------");

        // // PASSES even though the bug fires: the window [3, 1] throws away nums[1] = 1 unchecked,
        // // but target = 2 is not in nums, so -1 is right
        // int[] nums9 = {3, 1};
        // System.out.println("Test 9: " + solution.search(nums9, 2));    // -1  (correct)
        // System.out.println("-----------------");

        // // PASSES: m == l in the window [1, 3], which really is sorted -> the else's range check
        // // 1 < 3 <= 3 holds -> l = 1, then found
        // int[] nums10 = {1, 3};
        // System.out.println("Test 10: " + solution.search(nums10, 3));    // 1  (correct)
        // System.out.println("-----------------");

        // // PASSES: target in the sorted left half (r = m - 1 at m = 3), then target > nums[m]
        // // (l = m + 1 at m = 1), then found at m = 2
        // int[] nums11 = {4, 5, 6, 7, 0, 1, 2};
        // System.out.println("Test 11: " + solution.search(nums11, 6));    // 2  (correct)
        // System.out.println("-----------------");

        // // PASSES although target is the minimum: at m = 3, r = 2; at m = 1, l = 2; then the
        // // one-value window [1] finds it (m == l == r, no two-value window [7, 1])
        // int[] nums12 = {6, 7, 1, 2, 3, 4, 5};
        // System.out.println("Test 12: " + solution.search(nums12, 1));    // 2  (correct)
        // System.out.println("-----------------");

        // // Longer input that FAILS: l moves right twice, then the window [10, 1] throws 1 away
        // int[] nums13 = {2, 3, 4, 5, 6, 7, 8, 9, 10, 1};
        // System.out.println("Test 13: " + solution.search(nums13, 1));    // -1  (WRONG: correct is 9)
        // System.out.println("-----------------");
    }
}
