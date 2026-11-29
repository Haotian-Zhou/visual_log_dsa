// Run: java Lc15_3Sum.java

import java.util.*;

public class Lc15_3Sum {

    // Print-only helper: shows each value with its index, e.g. [0]=-2  [1]=-1  [2]=0,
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

    // LeetCode 15. 3Sum
    // Find all unique triplets [a, b, c] in nums where a + b + c == 0.
    static class Solution {

        // Classic pattern: Sorting + Two Pointers.
        // 1) Sort the array.
        // 2) Fix the first number of the triplet: a = nums[i].
        // 3) Search the part of the array after i for two numbers that add up to -a:
        //    - l starts just after i (the smallest value left),
        //    - r starts at the end (the largest value).
        //    - Sum too big   -> move r left  (use a smaller value).
        //    - Sum too small -> move l right (use a larger value).
        //    - Sum == 0      -> record the triplet and keep searching.
        // Why it works: in a sorted array, moving a pointer changes the sum in a
        // known direction, so the pair search for each a takes O(n) instead of O(n^2).
        // This turns 3Sum into "Two Sum II (sorted input)" repeated for every a.
        // Sorting also puts equal values next to each other, so duplicate triplets
        // can be skipped by comparing a value with its neighbour.
        // Time: O(n^2) -> O(n log n) for the sort + O(n) pointer scan for each of the n values of a.
        // Space: O(1) extra, not counting the sort and the output list.
        public List<List<Integer>> threeSum(int[] nums) {
            // Store all valid triplets here.
            // Java note: the inner lists hold Integer (not int), because Java
            // collections cannot store primitive values.
            List<List<Integer>> res = new ArrayList<>();

            System.out.println("Input nums: " + Arrays.toString(nums));
            System.out.println("res (triplets found): " + res);

            // Sorting lets us use the two-pointer technique.
            // It also puts duplicate values next to each other,
            // which makes it possible to skip duplicate triplets.
            // Java note: Arrays.sort(int[]) sorts in place like Python's nums.sort().
            // Java uses Dual-Pivot Quicksort here and Python uses Timsort; both are O(n log n).
            Arrays.sort(nums);
            System.out.println("Arrays.sort(nums)");
            System.out.println("  sorted so the pointers move in a known direction and equal values sit side by side");
            System.out.println("  nums: " + Arrays.toString(nums));

            // Print-only: show each value with its index, so l and r are easy to follow.
            // Built after sorting, because the order never changes after this point.
            String numsWithIndex = indexedView(nums);
            System.out.println("  nums by index: " + numsWithIndex);

            // Treat nums[i] as the first number of the triplet.
            // Python: for i, a in enumerate(nums)
            // Java note: Java has no enumerate(), so we loop over the index
            // and read the value with nums[i].
            for (int i = 0; i < nums.length; i++) {
                int a = nums[i];

                System.out.println("\n=== i = " + i + " ===");
                System.out.println("nums by index: " + numsWithIndex);
                System.out.println("a = nums[" + i + "] = " + a);
                System.out.println("res (triplets found): " + res);

                // If this value is the same as the previous value,
                // skip it so we do not produce the same triplet again.
                // (The same first number would find exactly the same pairs again.)
                if (i > 0 && a == nums[i - 1]) {
                    System.out.println("i > 0 && a == nums[i - 1]");
                    System.out.println("  a = " + a + " is the same as nums[" + (i - 1) + "] = " + nums[i - 1]
                            + " -> triplets starting with " + a + " were already found -> skip");
                    System.out.println("continue");
                    System.out.println("res (triplets found) after i = " + i + ": " + res);
                    continue;
                } else {
                    // Print-only: explain why this a is used as a new first number
                    if (i == 0) {
                        System.out.println("i == 0");
                        System.out.println("  first value -> nothing before it to compare with -> use a = "
                                + a + " as the first number");
                    } else {
                        System.out.println("a != nums[i - 1]");
                        System.out.println("  a = " + a + " differs from nums[" + (i - 1) + "] = " + nums[i - 1]
                                + " -> new first number -> search for pairs");
                    }
                }

                // l starts immediately after i.
                // r starts at the end of the array.
                // We move these two pointers toward each other.
                // Python: l, r = i + 1, len(nums) - 1
                // Java note: Java has no tuple assignment, so each pointer gets its own line.
                int l = i + 1;
                int r = nums.length - 1;
                System.out.println("int l = i + 1");
                System.out.println("int r = nums.length - 1");
                System.out.println("  l starts right after i (smallest value left), r starts at the end (largest value)");
                System.out.println("  l = " + l + ", r = " + r);

                while (l < r) {
                    // Calculate the sum of the three current values.
                    // Java note: values are between -10^5 and 10^5, so the sum fits in an int.
                    // Java note: a local variable may share its name with the method (threeSum);
                    // Java keeps variable names and method names apart.
                    int threeSum = a + nums[l] + nums[r];

                    System.out.println("--- l = " + l + " (nums[l] = " + nums[l] + "), r = " + r
                            + " (nums[r] = " + nums[r] + ") ---");
                    System.out.println("int threeSum = a + nums[l] + nums[r]");
                    System.out.println("  " + a + " + " + nums[l] + " + " + nums[r] + " = " + threeSum);

                    // Because the array is sorted, we know which pointer to move.
                    if (threeSum > 0) {
                        // The sum is too large -> move r left to use a smaller value.
                        System.out.println("threeSum > 0");
                        r--;
                        System.out.println("r--");
                        System.out.println("  sum " + threeSum + " is too big -> move r left to a smaller nums[r]");
                        System.out.println("  l = " + l + ", r: " + (r + 1) + " -> " + r);
                    } else if (threeSum < 0) {
                        // The sum is too small -> move l right to use a larger value.
                        System.out.println("threeSum < 0");
                        l++;
                        System.out.println("l++");
                        System.out.println("  sum " + threeSum + " is too small -> move l right to a larger nums[l]");
                        System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);
                    } else {
                        // The sum is exactly zero, so we found a valid triplet.
                        System.out.println("threeSum == 0");

                        // Java note: Arrays.asList makes a fixed-size list, which is fine because
                        // a triplet never changes. List.of(a, nums[l], nums[r]) also works (Java 9+).
                        // res.add(Arrays.asList(a, nums[l], nums[r]));
                        List<Integer> triplet = Arrays.asList(a, nums[l], nums[r]);
                        res.add(triplet);
                        System.out.println("res.add(Arrays.asList(a, nums[l], nums[r]))");
                        System.out.println("  sum is exactly 0 -> found triplet " + triplet);
                        System.out.println("  res (triplets found): " + res);

                        // Move l forward so we can search for another triplet.
                        l++;
                        System.out.println("l++");
                        System.out.println("  move l right to look for another pair with the same a");
                        System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);

                        // Skip duplicate values at the left pointer.
                        // This prevents adding the same triplet again.
                        // Only l needs skipping: for a fixed a, a new nums[l] means the matching
                        // nums[r] must also be new, so the triplet cannot repeat.
                        // Java note: the original checks nums[l] == nums[l - 1] before l < r.
                        // That is safe here because l never passes r, so nums[l] is always a valid index.
                        // The more common interview form puts the bounds check first:
                        // while (l < r && nums[l] == nums[l - 1])
                        while (nums[l] == nums[l - 1] && l < r) {
                            System.out.println("nums[l] == nums[l - 1] && l < r");
                            l++;
                            System.out.println("l++");
                            System.out.println("  nums[" + (l - 1) + "] = " + nums[l - 1]
                                    + " repeats the value just used -> skip it so the same triplet is not added again");
                            System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);
                        }

                        // Print-only: explain why the duplicate-skipping loop stopped
                        if (l >= r) {
                            System.out.println("l >= r");
                            System.out.println("  l reached r -> stop skipping duplicates");
                        } else {
                            System.out.println("nums[l] != nums[l - 1]");
                            System.out.println("  nums[" + l + "] = " + nums[l]
                                    + " is a new value -> continue the search from here");
                        }
                    }
                }

                // Print-only: the while (l < r) loop has ended
                System.out.println("l >= r");
                System.out.println("  pointers met or crossed (l = " + l + ", r = " + r
                        + ") -> no pairs left for a = " + a + " -> move to the next i");
                System.out.println("res (triplets found) after i = " + i + ": " + res);
            }

            System.out.println("\nFinal result: " + res);
            System.out.println("  every unique triplet that sums to 0, in the order they were found");
            return res;
        }
    }

    /*
    # Python Solution
    class Solution:
        def threeSum(self, nums: List[int]) -> List[List[int]]:
            res = []
            nums.sort()

            for i, a in enumerate(nums):
                if i > 0 and a == nums[i - 1]:
                    continue

                l, r = i + 1, len(nums) - 1
                while l < r:
                    threeSum = a + nums[l] + nums[r]
                    if threeSum > 0:
                        r -= 1
                    elif threeSum < 0:
                        l += 1
                    else:
                        res.append([a, nums[l], nums[r]])
                        l += 1
                        while nums[l] == nums[l - 1] and l < r:
                            l += 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: i == 0, a != nums[i - 1], duplicate a skipped,
        // threeSum > 0, threeSum < 0, threeSum == 0, the duplicate-skipping loop running,
        // and that loop stopping both because of a new value and because l reached r.
        int[] nums1 = {2, -1, 0, -2, 1, 0, -1};
        System.out.println("Test 1: " + solution.threeSum(nums1));    // [[-2, 0, 2], [-1, -1, 2], [-1, 0, 1]]
        System.out.println("-----------------");

        // int[] nums2 = {-1, 0, 1, 2, -1, -4};
        // System.out.println("Test 2: " + solution.threeSum(nums2));    // [[-1, -1, 2], [-1, 0, 1]]
        // System.out.println("-----------------");

        // int[] nums3 = {0, 1, 1};
        // System.out.println("Test 3: " + solution.threeSum(nums3));    // []
        // System.out.println("-----------------");

        // int[] nums4 = {0, 0, 0};
        // System.out.println("Test 4: " + solution.threeSum(nums4));    // [[0, 0, 0]]
        // System.out.println("-----------------");

        // int[] nums5 = {0, 0, 0, 0};
        // System.out.println("Test 5: " + solution.threeSum(nums5));    // [[0, 0, 0]]
        // System.out.println("-----------------");

        // int[] nums6 = {3, -2, 1, 0, -1, 2, -3};
        // System.out.println("Test 6: " + solution.threeSum(nums6));    // [[-3, 0, 3], [-3, 1, 2], [-2, -1, 3], [-2, 0, 2], [-1, 0, 1]]
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 3), but the code still returns []
        // int[] nums7 = {};
        // System.out.println("Test 7: " + solution.threeSum(nums7));    // []
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 3), but the code still returns []
        // int[] nums8 = {5};
        // System.out.println("Test 8: " + solution.threeSum(nums8));    // []
        // System.out.println("-----------------");

        // int[] nums9 = {-5, -4, -3, -2, -1};
        // System.out.println("Test 9: " + solution.threeSum(nums9));    // []
        // System.out.println("-----------------");

        // int[] nums10 = {-10, -5, 0, 5, 10};
        // System.out.println("Test 10: " + solution.threeSum(nums10));    // [[-10, 0, 10], [-5, 0, 5]]
        // System.out.println("-----------------");

        // // After finding [-1, 0, 1], l moves through duplicate 0s.
        // // The three 0s also sum to 0, so [0, 0, 0] is found too.
        // int[] nums11 = {-1, 0, 0, 0, 1};
        // System.out.println("Test 11: " + solution.threeSum(nums11));    // [[-1, 0, 1], [0, 0, 0]]
        // System.out.println("-----------------");

        // // Many duplicate 0s: after finding [0, 0, 0], l runs through more 0s until it reaches r.
        // int[] nums12 = {0, 0, 0, 0, 0, 0};
        // System.out.println("Test 12: " + solution.threeSum(nums12));    // [[0, 0, 0]]
        // System.out.println("-----------------");

        // // Several repeated values after a valid triplet.
        // // The four 0s also form [0, 0, 0].
        // int[] nums13 = {-2, 0, 0, 0, 0, 2, 2, 2};
        // System.out.println("Test 13: " + solution.threeSum(nums13));    // [[-2, 0, 2], [0, 0, 0]]
        // System.out.println("-----------------");
    }
}