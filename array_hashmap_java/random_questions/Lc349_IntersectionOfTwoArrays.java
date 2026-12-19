// Run: java Lc349_IntersectionOfTwoArrays.java
import java.util.*;

public class Lc349_IntersectionOfTwoArrays {

    static class Solution {

        // LeetCode 349. Intersection of Two Arrays
        // Return every distinct value that appears in both nums1 and nums2 (each value once),
        // in any order.
        //
        // Classic pattern: Hashing / Hash Set lookup.
        // Main idea:
        //   Part 1. Put every value of nums1 into set1. A set keeps one copy of each value, so
        //           duplicates in nums1 disappear, and set1.contains(x) is O(1) on average.
        //   Part 2. Walk through nums2. Each num that set1 contains is in both arrays: add it
        //           to resSet. resSet is a set too, so a value found twice in nums2 is still
        //           kept only once ("each value once" in the answer).
        //   Part 3. Copy resSet into the int[] that LeetCode expects.
        // Time: O(n + m): one pass over nums1 (n values), one over nums2 (m values), and one
        // over resSet (at most n values); each add / contains is O(1) on average.
        // Space: O(n): set1 holds at most n distinct values (resSet and res are the output).
        //
        // This is LeetCode 350 (Intersection of Two Arrays II) without the counts: 350 keeps
        // each common value min(copies in nums1, copies in nums2) times, so it needs a count
        // map; here a value is kept once, so a set is enough.
        public int[] intersection(int[] nums1, int[] nums2) {
            System.out.println("nums1 = " + Arrays.toString(nums1));
            System.out.println("nums2 = " + Arrays.toString(nums2));

            // ===== Part 1: put every value of nums1 into set1 =====
            // Java note: collections hold objects, so each int is boxed into an Integer.
            Set<Integer> set1 = new HashSet<>();
            System.out.println("\n=== Part 1: put every value of nums1 into set1 ===");
            System.out.println("Set<Integer> set1 = new HashSet<>()");
            System.out.println("  set1 (distinct values of nums1): " + set1);
            System.out.println("for (int num : nums1) {");
            System.out.println("  each pass adds num to set1 (a value already there is ignored)");
            for (int num : nums1) {
                System.out.println("--- num = " + num + " ---");

                // Two situations, the same line of code handles both:
                //  - num is new to set1 (e.g. the first 9 of [4, 9, 9]): add puts it in.
                //  - num is already in set1 (the second 9): add changes nothing, because a set
                //    keeps one copy of each value. That is how duplicates of nums1 disappear.
                // Print-only: whether num is already in set1 before the add. The solution logic
                // never reads it.
                boolean alreadyInSet1 = set1.contains(num);
                set1.add(num);
                System.out.println("set1.add(num)");
                if (!alreadyInSet1) {
                    System.out.println("  " + num + " is new -> added to set1");
                } else {
                    System.out.println("  " + num + " is already in set1 (a duplicate in nums1)"
                            + " -> set1 is unchanged");
                }
                System.out.println("  set1 (distinct values of nums1): " + set1);
            }
            // Print-only: why the loop ended
            System.out.println("no num left in nums1");
            System.out.println("  all " + nums1.length + " value(s) of nums1 are in set1");
            System.out.println("  set1 (distinct values of nums1): " + set1);

            // ===== Part 2: keep each num of nums2 that set1 contains =====
            Set<Integer> resSet = new HashSet<>();
            System.out.println("\n=== Part 2: walk through nums2, keep each num that set1 contains ===");
            System.out.println("Set<Integer> resSet = new HashSet<>()");
            System.out.println("  resSet (values in both arrays): " + resSet);
            System.out.println("for (int num : nums2) {");
            System.out.println("  each pass adds num to resSet if nums1 has it too");
            for (int num : nums2) {
                System.out.println("--- num = " + num + " ---");
                System.out.println("  set1 (distinct values of nums1): " + set1
                        + ", resSet (values in both arrays): " + resSet);

                if (set1.contains(num)) {
                    System.out.println("set1.contains(num)");
                    System.out.println("  " + num + " is in set1 -> it appears in nums1 too");

                    // Two situations, the same line of code handles both:
                    //  - num is new to resSet (the first time nums2 shows this common value):
                    //    add puts it in.
                    //  - num is already in resSet (e.g. the second 9 of nums2 = [9, 4, 9, 8]):
                    //    add changes nothing, so each common value is kept once.
                    // Print-only: whether num is already in resSet before the add. The solution
                    // logic never reads it.
                    boolean alreadyInRes = resSet.contains(num);
                    resSet.add(num);
                    System.out.println("resSet.add(num)");
                    if (!alreadyInRes) {
                        System.out.println("  " + num + " is new to resSet -> added");
                    } else {
                        System.out.println("  " + num + " is already in resSet (found earlier in nums2)"
                                + " -> resSet is unchanged, so " + num + " stays in the answer once");
                    }
                    System.out.println("  resSet (values in both arrays): " + resSet);
                } else {
                    // Print-only: explain why num is skipped
                    System.out.println("!set1.contains(num)");
                    System.out.println("  " + num + " is not in set1: it never appears in nums1 -> skip it");
                }
            }
            // Print-only: why the loop ended
            System.out.println("no num left in nums2");
            System.out.println("  all " + nums2.length + " value(s) of nums2 are checked");
            System.out.println("  resSet (values in both arrays): " + resSet);

            // ===== Part 3: copy resSet into an int[] =====
            // Java note: LeetCode's Java signature returns int[]. A set has no index, so the
            // for-each loop walks resSet and a separate counter i picks the slot in res.
            // Same as resSet.stream().mapToInt(Integer::intValue).toArray().
            int[] res = new int[resSet.size()];
            int i = 0;
            System.out.println("\n=== Part 3: copy resSet into an int[] (slots not filled yet show 0) ===");
            System.out.println("int[] res = new int[resSet.size()]");
            System.out.println("  res: " + Arrays.toString(res));
            System.out.println("int i = 0");
            System.out.println("  i = next free slot in res = 0");
            // Java note: a HashSet has no order of its own. The for-each loop visits the values
            // in the set's internal bucket order, which is NOT the order they were added (and
            // for small non-negative Integers often looks sorted). So res may list the common
            // values in a different order than nums2 found them; LeetCode accepts any order.
            System.out.println("for (int num : resSet) {");
            System.out.println("  each pass copies one value of resSet into res[i] (HashSet order, not the order found)");
            for (int num : resSet) {
                System.out.println("--- num = " + num + ", i = " + i + " ---");

                res[i] = num;
                System.out.println("res[i] = num");
                System.out.println("  res[" + i + "] = " + num + " -> res: " + Arrays.toString(res));

                i++;
                System.out.println("i++");
                System.out.println("  i: " + (i - 1) + " -> " + i);
            }
            // Print-only: why the loop ended (it never runs when resSet is empty)
            System.out.println("no num left in resSet");
            if (resSet.isEmpty()) {
                System.out.println("  resSet is empty, so the loop never ran -> res is []");
            } else {
                System.out.println("  all " + resSet.size() + " common value(s) are copied, i = " + i
                        + " = res.length");
            }

            System.out.println("return res");
            if (res.length == 0) {
                System.out.println("  no value appears in both arrays -> " + Arrays.toString(res));
            } else {
                System.out.println("  each value in both arrays, once, in HashSet order -> "
                        + Arrays.toString(res));
            }
            return res;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int[] intersection(int[] nums1, int[] nums2) {
            Set<Integer> set1 = new HashSet<>();
            for (int num : nums1) {
                set1.add(num);
            }
            Set<Integer> resSet = new HashSet<>();
            for (int num : nums2) {
                if (set1.contains(num)) {
                    resSet.add(num);
                }
            }
            int[] res = new int[resSet.size()];
            int i = 0;
            for (int num : resSet) {
                res[i] = num;
                i++;
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def intersection(self, nums1: List[int], nums2: List[int]) -> List[int]:
            set1 = set()
            for num in nums1:
                set1.add(num)
            res_set = set()
            for num in nums2:
                if num in set1:
                    res_set.add(num)
            res = [0] * len(res_set)
            i = 0
            for num in res_set:
                res[i] = num
                i += 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 3, 4 (the rare "already in resSet" add), 1, 2, 5, 6, 7, 8 <<<

        // Test 1 hits every branch: 9 is new to set1, the second 9 is already in set1
        // (duplicate in nums1), set1.contains(num) with 9 and 4 new to resSet, the second 9 of
        // nums2 already in resSet, 8 not in set1 (skip), and a Part 3 loop with values to copy.
        // Not reached: the Part 3 loop that never runs (Test 7).
        // res is [4, 9] although nums2 found 9 first: Part 3 follows HashSet order.
        int[] nums1a = {4, 9, 9};
        int[] nums2a = {9, 4, 9, 8};
        System.out.println("Test 1: " + Arrays.toString(solution.intersection(nums1a, nums2a)));    // [4, 9]
        System.out.println("-----------------");

        // // Test 2. LeetCode Example 1. Duplicates on both sides: 2 is kept once
        // int[] nums1b = {1, 2, 2, 1};
        // int[] nums2b = {2, 2};
        // System.out.println("Test 2: " + Arrays.toString(solution.intersection(nums1b, nums2b)));    // [2]
        // System.out.println("-----------------");

        // // Test 3. Smallest test through the common branches: 2 is not in set1 (skip), 1 matches
        // int[] nums1c = {1};
        // int[] nums2c = {2, 1};
        // System.out.println("Test 3: " + Arrays.toString(solution.intersection(nums1c, nums2c)));    // [1]
        // System.out.println("-----------------");

        // Rare situation: set1.contains(num) is true, but num is ALREADY in resSet.
        // It happens only when nums2 holds a common value more than once: the later copies
        // reach resSet.add(num) again, and the set ignores them. Nothing in the code looks
        // different for this case, so it is easy to miss that this is what keeps each value
        // once (LeetCode 350 counts these copies instead).

        // // Test 4. Best test to start with: the smallest input where a common value reaches
        // // resSet.add twice. At the second 1 of nums2, set1 contains 1 and resSet already
        // // holds 1 -> resSet unchanged
        // int[] nums1d = {1};
        // int[] nums2d = {1, 1};
        // System.out.println("Test 4: " + Arrays.toString(solution.intersection(nums1d, nums2d)));    // [1]
        // System.out.println("-----------------");

        // // Test 5. LeetCode Example 2. LeetCode shows [9, 4]; this code returns HashSet order
        // int[] nums1e = {4, 9, 5};
        // int[] nums2e = {9, 4, 9, 8, 4};
        // System.out.println("Test 5: " + Arrays.toString(solution.intersection(nums1e, nums2e)));    // [4, 9]
        // System.out.println("-----------------");

        // // Test 6. Duplicate only in nums1: the second 2 leaves set1 unchanged
        // int[] nums1f = {2, 2};
        // int[] nums2f = {2};
        // System.out.println("Test 6: " + Arrays.toString(solution.intersection(nums1f, nums2f)));    // [2]
        // System.out.println("-----------------");

        // // Test 7. No common value: every num of nums2 is skipped, the Part 3 loop never runs
        // int[] nums1g = {1, 2, 3};
        // int[] nums2g = {4, 5};
        // System.out.println("Test 7: " + Arrays.toString(solution.intersection(nums1g, nums2g)));    // []
        // System.out.println("-----------------");

        // // Test 8. HashSet order is not sorted: 17 and 33 share a bucket with 1 (all are 1 more
        // // than a multiple of 16, the table size), so they come out in the order they were added
        // int[] nums1h = {1, 17, 33, 5};
        // int[] nums2h = {33, 17, 1, 6};
        // System.out.println("Test 8: " + Arrays.toString(solution.intersection(nums1h, nums2h)));    // [33, 17, 1]
        // System.out.println("-----------------");
    }
}
