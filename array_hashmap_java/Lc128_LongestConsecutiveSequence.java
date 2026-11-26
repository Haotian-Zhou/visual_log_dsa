// Run: java Lc128_LongestConsecutiveSequence.java

import java.util.*;

public class Lc128_LongestConsecutiveSequence {

    static class Solution {

        // Classic pattern: Hashing / Hash Set lookup ("sequence start" detection).
        // Main idea: put every number into a HashSet so "is x present?" is an O(1) check.
        // A number num is the START of a consecutive sequence only if num - 1 is NOT in the set.
        // From each start, count upward (num + 1, num + 2, ...) while the next number exists.
        // Why it fits this problem: the problem asks for O(n) time, and sorting would cost O(n log n).
        // Because we only count upward from starts, each number is visited by the inner
        // while loop at most once in total, so the whole algorithm runs in O(n) time.
        public int longestConsecutive(int[] nums) {
            System.out.println();
            System.out.println("========================================");
            System.out.println("Input nums: " + Arrays.toString(nums));

            // Step 1: convert the array into a set.
            // A set removes duplicates and lets us check whether a number exists
            // in O(1) average time.
            // Java note: Arrays.asList(nums) does NOT work for an int[] (it gives a List<int[]>),
            // so we add the numbers one by one. A shorter stream version is
            // Arrays.stream(nums).boxed().collect(Collectors.toSet()).
            Set<Integer> numSet = new HashSet<>();
            System.out.println("numSet (before filling): " + numSet);

            for (int num : nums) {
                // numSet.add(num);
                // Java note: add() returns true if the value was new, false if it was already there.
                boolean added = numSet.add(num);
                System.out.println("numSet.add(num)");
                if (added) {
                    System.out.println("  " + num + " is new -> added to the set");
                } else {
                    // Print-only: a set keeps one copy of each value
                    System.out.println("  " + num + " is already in the set -> duplicate ignored");
                }
                System.out.println("  numSet: " + numSet);
            }

            // Step 2: keep track of the longest consecutive sequence found so far.
            int longest = 0;
            System.out.println("int longest = 0");
            System.out.println("  no sequence checked yet -> longest = " + longest);

            // Step 3: check every unique number in the set.
            // Java note: iterating a HashSet<Integer> gives Integer objects;
            // writing "int num" unboxes each one automatically.
            // Like a Python set, a HashSet has no guaranteed order, which is fine here.
            for (int num : numSet) {
                System.out.println("\n=== num = " + num + " ===");
                System.out.println("  numSet: " + numSet + ", longest = " + longest);

                // Only start counting when num is the FIRST number of a sequence.
                // If num - 1 exists, num sits in the middle of a sequence that will be
                // counted from its real start, so counting from here would repeat work.
                // Java note: values are between -10^9 and 10^9, so num - 1 and
                // num + length always fit in an int (no overflow).
                if (!numSet.contains(num - 1)) {
                    System.out.println("!numSet.contains(num - 1)");
                    System.out.println("  " + (num - 1) + " is NOT in the set -> "
                            + num + " is the START of a sequence");

                    // The sequence starts with num itself, so its length is 1.
                    int length = 1;
                    System.out.println("int length = 1");
                    System.out.println("  sequence so far: " + num + " -> length = " + length);

                    // Keep checking for the next consecutive number.
                    // For example, if num = 3, check 4, then 5, then 6, etc.
                    while (numSet.contains(num + length)) {
                        System.out.println("numSet.contains(num + length)");
                        System.out.println("  " + (num + length) + " is in the set -> extend the sequence");

                        length += 1;
                        System.out.println("length += 1");
                        System.out.println("  length: " + (length - 1) + " -> " + length
                                + " (sequence " + num + " .. " + (num + length - 1) + ")");
                    }
                    // Print-only: explain why the while loop stopped
                    System.out.println("!numSet.contains(num + length)");
                    System.out.println("  " + (num + length) + " is NOT in the set -> sequence "
                            + num + " .. " + (num + length - 1) + " ends with length " + length);

                    // Update the best answer if this sequence is longer than the previous best.
                    // Print-only: show both values before longest changes
                    System.out.println("  compare: this length = " + length
                            + ", longest so far = " + longest);
                    longest = Math.max(length, longest);
                    System.out.println("longest = Math.max(length, longest)");
                    System.out.println("  kept the larger value -> longest = " + longest);
                } else {
                    // num - 1 exists, so num is not the start of its sequence: skip it.
                    System.out.println("numSet.contains(num - 1)");
                    System.out.println("  " + (num - 1) + " IS in the set -> " + num
                            + " is NOT the start -> skip (its sequence is counted from its start)");
                }

                System.out.println("  end of num = " + num + ": longest = " + longest);
            }

            // Return the length of the longest consecutive sequence.
            System.out.println("\nFinal answer: longest = " + longest
                    + " (length of the longest run of consecutive numbers)");
            System.out.println("========================================");

            return longest;
        }
    }

    /*
    # Python Solution
    class Solution:
        def longestConsecutive(self, nums: List[int]) -> int:
            numSet = set(nums)
            longest = 0

            for num in numSet:
                if (num - 1) not in numSet:
                    length = 1
                    while (num + length) in numSet:
                        length += 1
                    longest = max(length, longest)

            return longest
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1: Small input that hits every branch: a duplicate, a sequence start
        // that extends (1 -> 2 -> 3), non-start numbers that are skipped (2, 3),
        // and an isolated start (10) that does not beat the best.
        int[] nums1 = {3, 1, 2, 2, 10};
        System.out.println("Test 1: " + solution.longestConsecutive(nums1));    // 3
        System.out.println("-----------------");

        // // Test 2: Standard case with a consecutive sequence in the middle.
        // int[] nums2 = {100, 4, 200, 1, 3, 2};
        // System.out.println("Test 2: " + solution.longestConsecutive(nums2));    // 4
        // System.out.println("-----------------");

        // // Test 3: Multiple consecutive sequences; the longest has length 9.
        // int[] nums3 = {0, 3, 7, 2, 5, 8, 4, 6, 0, 1};
        // System.out.println("Test 3: " + solution.longestConsecutive(nums3));    // 9
        // System.out.println("-----------------");

        // // Test 4: No consecutive numbers, so the longest sequence has length 1.
        // int[] nums4 = {10, 20, 30, 40};
        // System.out.println("Test 4: " + solution.longestConsecutive(nums4));    // 1
        // System.out.println("-----------------");

        // // Test 5: Empty input.
        // int[] nums5 = {};
        // System.out.println("Test 5: " + solution.longestConsecutive(nums5));    // 0
        // System.out.println("-----------------");

        // // Test 6: A single number.
        // int[] nums6 = {5};
        // System.out.println("Test 6: " + solution.longestConsecutive(nums6));    // 1
        // System.out.println("-----------------");

        // // Test 7: Duplicate numbers should not affect the sequence length.
        // int[] nums7 = {1, 2, 2, 3, 3, 4, 4};
        // System.out.println("Test 7: " + solution.longestConsecutive(nums7));    // 4
        // System.out.println("-----------------");

        // // Test 8: Negative numbers forming a consecutive sequence.
        // int[] nums8 = {-3, -2, -1, 0, 1};
        // System.out.println("Test 8: " + solution.longestConsecutive(nums8));    // 5
        // System.out.println("-----------------");

        // // Test 9: Two separate runs (one negative, one positive) of equal length.
        // int[] nums9 = {-5, -4, -3, 10, 11, 12};
        // System.out.println("Test 9: " + solution.longestConsecutive(nums9));    // 3
        // System.out.println("-----------------");

        // // Test 10: The entire input forms one consecutive sequence.
        // int[] nums10 = {1, 2, 3, 4, 5, 6, 7};
        // System.out.println("Test 10: " + solution.longestConsecutive(nums10));    // 7
        // System.out.println("-----------------");

        // // Test 11: A long sequence mixed with unrelated numbers and duplicates.
        // int[] nums11 = {9, 1, 4, 7, 3, 2, 6, 8, 5, 5, 10, 50};
        // System.out.println("Test 11: " + solution.longestConsecutive(nums11));    // 10
        // System.out.println("-----------------");
    }
}