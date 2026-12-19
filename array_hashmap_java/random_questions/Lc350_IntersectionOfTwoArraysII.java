// Run: java Lc350_IntersectionOfTwoArraysII.java

import java.util.*;

public class Lc350_IntersectionOfTwoArraysII {

    static class Solution {

        // LeetCode 350. Intersection of Two Arrays II
        // Return every value that appears in both nums1 and nums2, each one as many times as
        // it appears in BOTH arrays (the smaller of its two counts), in any order.
        //
        // Classic pattern: Hashing / Hash Map counting (a frequency map).
        // Main idea:
        //   Part 1. Count how many copies of each value nums1 has: count[value] = copies.
        //   Part 2. Walk through nums2. Each num that still has an unused copy in nums1
        //           (count[num] > 0) is part of the answer: add it to res and use up one
        //           copy (count[num]--), so the same copy of nums1 is never matched twice.
        //   Part 3. (Java only) copy the List res into the int[] that LeetCode expects.
        // Why it works: a value v ends up in res exactly min(copies in nums1, copies in nums2)
        // times. Each copy of v in nums2 is added while count[v] is still above 0, and count[v]
        // starts at the number of copies in nums1, so the matches stop when either side runs out.
        // Time: O(n + m): one pass over nums1 (n values) and one over nums2 (m values), each
        // map lookup / update is O(1) on average.
        // Space: O(n): the map holds at most one entry per distinct value of nums1 (res is the
        // output and is not counted).
        //
        // LeetCode follow-ups:
        //  - Both arrays already sorted: two pointers, no map, O(1) extra space.
        //  - nums1 much smaller than nums2: count the smaller array, so the map stays small.
        //  - nums2 on disk, too big for memory: this code already reads nums2 one value at a
        //    time, so it can stream nums2 in chunks while the map of nums1 stays in memory.
        public int[] intersect(int[] nums1, int[] nums2) {
            System.out.println("nums1 = " + Arrays.toString(nums1));
            System.out.println("nums2 = " + Arrays.toString(nums2));

            // count[value] = how many copies of value from nums1 are still unused
            // Python: count = {}
            // Java note: a dict maps to HashMap. Collections hold objects, so the int keys and
            // counts are boxed into Integer automatically.
            Map<Integer, Integer> count = new HashMap<>();
            System.out.println("Map<Integer, Integer> count = new HashMap<>()");
            System.out.println("  count (value -> unused copies in nums1): " + count);

            // ===== Part 1: count every value of nums1 =====
            System.out.println("\n=== Part 1: count every value of nums1 ===");
            System.out.println("for (int num : nums1) {");
            System.out.println("  each pass adds one copy of num to count[num]");
            for (int num : nums1) {
                System.out.println("--- num = " + num + " ---");

                // Python: count[num] = count.get(num, 0) + 1
                // Java note: getOrDefault(num, 0) is Python's count.get(num, 0): it gives 0 when
                // num is not a key yet. Same as count.merge(num, 1, Integer::sum).
                count.put(num, count.getOrDefault(num, 0) + 1);
                System.out.println("count.put(num, count.getOrDefault(num, 0) + 1)");
                if (count.get(num) == 1) {
                    // Print-only: the first copy of num creates the key
                    System.out.println("  first copy of " + num + " in nums1 -> count[" + num
                            + "]: (no key) -> 1");
                } else {
                    // Print-only: another copy of num raises the count
                    System.out.println("  another copy of " + num + " in nums1 -> count[" + num
                            + "]: " + (count.get(num) - 1) + " -> " + count.get(num));
                }
                System.out.println("  count (value -> unused copies in nums1): " + count);
            }
            // Print-only: why the loop ended
            System.out.println("no num left in nums1");
            System.out.println("  all " + nums1.length + " value(s) of nums1 are counted");
            System.out.println("  count (value -> unused copies in nums1): " + count);

            // ===== Part 2: walk through nums2 and match each num against count =====
            // Python: res = []
            // Java note: collections hold Integer, not int, so res is a List<Integer>.
            List<Integer> res = new ArrayList<>();
            System.out.println("\n=== Part 2: walk through nums2, keep each num that has an unused copy in nums1 ===");
            System.out.println("List<Integer> res = new ArrayList<>()");
            System.out.println("  res (matched values): " + res);
            System.out.println("for (int num : nums2) {");
            System.out.println("  each pass keeps num if nums1 still has an unused copy of it");
            for (int num : nums2) {
                System.out.println("--- num = " + num + " ---");
                System.out.println("  count (value -> unused copies in nums1): " + count
                        + ", res (matched values): " + res);

                // > 0 (not >= 0) matters when count.getOrDefault(num, 0) == 0, which happens in two
                // situations: num never appeared in nums1 (no key, getOrDefault gives 0), or every
                // copy of num in nums1 is already used (count[num] went down to 0).
                //  - In both, nums1 has no copy left to pair with this num, so skipping it is right.
                //  - The value never goes below 0: it is only lowered right after this check passed.
                //  - With >=, nums1 = [1], nums2 = [2] would add 2 to res and return [2] (wrong: []).
                if (count.getOrDefault(num, 0) > 0) {
                    System.out.println("count.getOrDefault(num, 0) > 0");
                    System.out.println("  count[" + num + "] = " + count.get(num)
                            + " > 0 -> nums1 still has an unused copy of " + num);

                    // Python: res.append(num)
                    res.add(num);
                    System.out.println("res.add(num)");
                    System.out.println("  " + num + " is in both arrays -> add it to res");
                    System.out.println("  res (matched values): " + res);

                    // Python: count[num] -= 1
                    // Java note: count.get(num) is safe here: the check above passed, so num is a
                    // key. The Integer it returns is unboxed to int for the - 1.
                    count.put(num, count.get(num) - 1);
                    System.out.println("count.put(num, count.get(num) - 1)");
                    if (count.get(num) == 0) {
                        // Print-only: this match used the last copy
                        System.out.println("  that copy of " + num + " is used -> count[" + num
                                + "]: 1 -> 0 (every copy of " + num + " in nums1 is now used)");
                    } else {
                        // Print-only: copies are still left for later matches
                        System.out.println("  that copy of " + num + " is used -> count[" + num + "]: "
                                + (count.get(num) + 1) + " -> " + count.get(num) + " ("
                                + count.get(num) + " unused copy(ies) of " + num + " left in nums1)");
                    }
                    System.out.println("  count (value -> unused copies in nums1): " + count);
                } else {
                    // Print-only: explain why num is skipped (two different reasons)
                    System.out.println("count.getOrDefault(num, 0) <= 0");
                    if (!count.containsKey(num)) {
                        System.out.println("  " + num + " is not a key of count: it never appears in nums1"
                                + " -> getOrDefault gives 0 -> skip it");
                    } else {
                        System.out.println("  count[" + num + "] = 0: every copy of " + num
                                + " in nums1 is already matched -> skip this extra " + num);
                    }
                }
                System.out.println("  end of pass: res (matched values): " + res);
            }
            // Print-only: why the loop ended
            System.out.println("no num left in nums2");
            System.out.println("  all " + nums2.length + " value(s) of nums2 are checked");
            System.out.println("  res (matched values): " + res);

            // ===== Part 3: copy res into an int[] =====
            // Python: return res
            // Java note: LeetCode's Java signature returns int[], not a List. toArray cannot
            // do this conversion: it only gives Integer[], never int[], so a plain loop copies
            // each Integer into the int[] (unboxing it). Same as
            // res.stream().mapToInt(Integer::intValue).toArray().
            int[] result = new int[res.size()];
            System.out.println("\n=== Part 3: copy res into an int[] (slots not filled yet show 0) ===");
            System.out.println("int[] result = new int[res.size()]");
            System.out.println("  result: " + Arrays.toString(result));
            System.out.println("for (int i = 0; i < res.size(); i++) {");
            System.out.println("  each pass copies res.get(i) into result[i]");
            for (int i = 0; i < res.size(); i++) {
                result[i] = res.get(i);
                System.out.println("--- i = " + i + " --- result[i] = res.get(i) -> result[" + i + "] = "
                        + result[i] + " -> result: " + Arrays.toString(result));
            }
            // Print-only: why the loop ended (it never runs when res is empty)
            System.out.println("i >= res.size()");
            if (res.isEmpty()) {
                System.out.println("  res is empty, so the loop never ran -> result is []");
            } else {
                System.out.println("  all " + res.size() + " matched value(s) are copied");
            }

            System.out.println("return result");
            if (result.length == 0) {
                System.out.println("  no value appears in both arrays -> " + Arrays.toString(result));
            } else {
                System.out.println("  values in both arrays, each min(copies in nums1, copies in nums2)"
                        + " times, in nums2 order -> " + Arrays.toString(result));
            }
            return result;
        }
    }

    /*
    // Java Solution
    class Solution {
        public int[] intersect(int[] nums1, int[] nums2) {
            Map<Integer, Integer> count = new HashMap<>();
            for (int num : nums1) {
                count.put(num, count.getOrDefault(num, 0) + 1);
            }

            List<Integer> res = new ArrayList<>();
            for (int num : nums2) {
                if (count.getOrDefault(num, 0) > 0) {
                    res.add(num);
                    count.put(num, count.get(num) - 1);
                }
            }

            int[] result = new int[res.size()];
            for (int i = 0; i < res.size(); i++) {
                result[i] = res.get(i);
            }
            return result;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def intersect(self, nums1: List[int], nums2: List[int]) -> List[int]:
            count = {}
            for num in nums1:
                count[num] = count.get(num, 0) + 1

            res = []
            for num in nums2:
                if count.get(num, 0) > 0:
                    res.append(num)
                    count[num] -= 1
            return res
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 3, 4 (the rare "every copy already used" skip), 1, 2, 5, 6, 7, 8 <<<

        // Test 1 hits both reasons for a skip: count[9] = 0 at the second 9 of nums2 (every
        // copy already used) and 8 not in nums1. It also hits a first copy in Part 1, a match
        // that uses the last copy (9, then 4) and a Part 3 loop with values to copy.
        // Not reached (every copy in nums1a is unique): "another copy" in Part 1 and a match
        // that leaves copies (Tests 2, 7); the Part 3 loop that never runs (Tests 3, 6).
        // LeetCode Example 2
        int[] nums1a = {4, 9, 5};
        int[] nums2a = {9, 4, 9, 8, 4};
        System.out.println("Test 1: " + Arrays.toString(solution.intersect(nums1a, nums2a)));    // [9, 4]
        System.out.println("-----------------");

        // // Test 2. LeetCode Example 1. Both copies of 2 match; the 1s of nums1 are never used
        // int[] nums1b = {1, 2, 2, 1};
        // int[] nums2b = {2, 2};
        // System.out.println("Test 2: " + Arrays.toString(solution.intersect(nums1b, nums2b)));    // [2, 2]
        // System.out.println("-----------------");

        // // Test 3. Smallest test through the common branches: 2 is not in nums1 (skip), 1 matches
        // int[] nums1c = {1};
        // int[] nums2c = {2};
        // System.out.println("Test 3: " + Arrays.toString(solution.intersect(nums1c, nums2c)));    // []
        // System.out.println("-----------------");

        // Rare branch (Test 4): the else where num IS a key of count but count[num] == 0.
        // It fires only when nums2 has MORE copies of a value than nums1: the extra copies
        // find count[num] already lowered to 0. Ordinary inputs often reach the other
        // reason for skipping (num not in nums1 at all), so this one is easy to forget,
        // and it is the reason count[num]-- is needed at all.

        // // Test 4. Best test to start with: the smallest input where the "every copy already used"
        // // skip fires. At the second 1 of nums2, count[1] = 0 (1 is a key, but its only
        // // copy was matched by the first 1) -> skip
        // int[] nums1d = {1};
        // int[] nums2d = {1, 1};
        // System.out.println("Test 4: " + Arrays.toString(solution.intersect(nums1d, nums2d)));    // [1]
        // System.out.println("-----------------");

        // // Test 5. nums1 has more copies than nums2: only one 3 is used, count[3] ends at 2
        // int[] nums1e = {3, 3, 3};
        // int[] nums2e = {3};
        // System.out.println("Test 5: " + Arrays.toString(solution.intersect(nums1e, nums2e)));    // [3]
        // System.out.println("-----------------");

        // // Test 6. No common value: every num of nums2 is skipped, the Part 3 loop never runs
        // int[] nums1f = {1, 2, 3};
        // int[] nums2f = {4, 5};
        // System.out.println("Test 6: " + Arrays.toString(solution.intersect(nums1f, nums2f)));    // []
        // System.out.println("-----------------");

        // // Test 7. Result follows nums2 order: a match that leaves copies (count[2]: 2 -> 1), both
        // // reasons for a skip (third 2 finds count[2] = 0, 5 is not in nums1)
        // int[] nums1g = {1, 2, 3, 2};
        // int[] nums2g = {2, 1, 2, 2, 5};
        // System.out.println("Test 7: " + Arrays.toString(solution.intersect(nums1g, nums2g)));    // [2, 1, 2]
        // System.out.println("-----------------");

        // // Test 8. Longer input with negatives and zero
        // int[] nums1h = {0, -1, -1, 7, 0, 5, 5, 5};
        // int[] nums2h = {5, -1, 0, 5, 9, -1, -1, 0, 0};
        // System.out.println("Test 8: " + Arrays.toString(solution.intersect(nums1h, nums2h)));    // [5, -1, 0, 5, -1, 0]
        // System.out.println("-----------------");

        // // Test 9. the opposite of Test 4
        // int[] nums1i = {1, 1};
        // int[] nums2i = {1};
        // System.out.println("Test 9: " + Arrays.toString(solution.intersect(nums1i, nums2i)));    // [1]
        // System.out.println("-----------------");
    }
}
