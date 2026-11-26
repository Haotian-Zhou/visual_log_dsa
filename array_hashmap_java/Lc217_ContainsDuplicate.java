// Run: java Lc217_ContainsDuplicate.java
import java.util.*;

public class Lc217_ContainsDuplicate {

    static class Solution {

        // Classic pattern: Hashing / Hash Set lookup.
        // Main idea: remember every number we have already seen in a HashSet.
        // A HashSet answers "have I seen this before?" in O(1) average time,
        // so a single pass through the array is enough to spot a repeat.
        // Time: O(n), Space: O(n).
        public boolean containsDuplicate(int[] nums) {
            // Stores every number we have visited so far
            // Java note: collections can only hold objects, so each int is
            // automatically boxed into an Integer when added to the set.
            Set<Integer> seen = new HashSet<>();

            // Java note: printing an int[] directly shows something like [I@1b6d3586,
            // so Arrays.toString is used to show the actual values.
            System.out.println("nums = " + Arrays.toString(nums));

            // Look at each number one at a time
            for (int num : nums) {
                System.out.println("current num = " + num + ", seen = " + seen);

                // If this number is already in the set, we have seen it before,
                // which means the array contains a duplicate
                if (seen.contains(num)) {
                    System.out.println("  " + num + " is already in seen -> duplicate found, return true");
                    return true;
                }

                // First time seeing this number: remember it for later checks
                seen.add(num);
                System.out.println("  " + num + " is new -> add it, seen = " + seen);
            }

            // We checked every number and never found a repeat,
            // so all values are distinct
            System.out.println("Reached the end with no repeats -> return false");
            return false;
        }
    }

    /*
    # Python Solution
    class Solution:
        def containsDuplicate(self, nums: List[int]) -> bool:
            seen = set()
            for num in nums:
                if num in seen:
                    return True
                seen.add(num)
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        int[] nums1 = {1, 2, 3, 1};
        System.out.println("Test 1: " + solution.containsDuplicate(nums1));    // true
        System.out.println("-----------------");

        // int[] nums2 = {1, 2, 3, 4};
        // System.out.println("Test 2: " + solution.containsDuplicate(nums2));    // false
        // System.out.println("-----------------");

        // int[] nums3 = {1, 1, 1, 3, 3, 4, 3, 2, 4, 2};
        // System.out.println("Test 3: " + solution.containsDuplicate(nums3));    // true
        // System.out.println("-----------------");

        // int[] nums4 = {-5, 0, 7, -5};
        // System.out.println("Test 4: " + solution.containsDuplicate(nums4));    // true
        // System.out.println("-----------------");

        // int[] nums5 = {42};
        // System.out.println("Test 5: " + solution.containsDuplicate(nums5));    // false
        // System.out.println("-----------------");
    }
}