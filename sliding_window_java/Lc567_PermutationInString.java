// Run: java Lc567_PermutationInString.java

import java.util.*;

public class Lc567_PermutationInString {

    // Print-only helper: shows each character with its index, e.g. [0]=e  [1]=i  [2]=d,
    // so the start and end of the window can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but for a String.)
    private static String indexedView(String s) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < s.length(); k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + s.charAt(k));
        }
        return view.toString();
    }

    // Print-only helper: shows only the letters whose count is not 0, e.g. {a: 1, b: 1},
    // because printing all 26 slots of a count array would be hard to read.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nonzeroCounts(int[] count) {
        List<String> parts = new ArrayList<>();
        for (int j = 0; j < 26; j++) {
            if (count[j] != 0) {
                parts.add((char) ('a' + j) + ": " + count[j]);
            }
        }
        return "{" + String.join(", ", parts) + "}";
    }

    // Print-only helper: lists the letters whose counts differ, e.g. 'a' (1 vs 0),
    // to explain why Arrays.equals(count1, count2) is false.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String countDiff(int[] count1, int[] count2) {
        List<String> parts = new ArrayList<>();
        for (int j = 0; j < 26; j++) {
            if (count1[j] != count2[j]) {
                parts.add("'" + (char) ('a' + j) + "' (" + count1[j] + " vs " + count2[j] + ")");
            }
        }
        return String.join(", ", parts);
    }

    // LeetCode 567. Permutation in String
    // Return true if some permutation (rearrangement) of s1 appears as a substring of s2.
    static class Solution {

        // Classic pattern: Sliding Window (fixed size) + frequency counting.
        // Main idea: a substring of s2 is a permutation of s1 exactly when it has the same
        // length as s1 and the same count of every letter. So we look at every window of s2
        // with length n1 and compare its letter counts with the letter counts of s1.
        // Why a sliding window: moving the window one step right adds one letter on the
        // right and removes one letter on the left, so the counts are updated in O(1)
        // instead of being recounted from scratch for every window.
        // Time: O(26 * n2) = O(n2): each step updates two counts and compares two arrays of 26.
        // Space: O(26) = O(1): two count arrays of fixed size 26.
        public boolean checkInclusion(String s1, String s2) {
            int n1 = s1.length();
            int n2 = s2.length();
            System.out.println("Input: s1 = \"" + s1 + "\", s2 = \"" + s2 + "\"");
            System.out.println("int n1 = s1.length() = " + n1 + ", int n2 = s2.length() = " + n2);

            // A window of s2 must have the same length as s1.
            // If s1 is longer than s2, no window fits, so the answer is false.
            // Python: if n1 > n2: return False
            if (n1 > n2) {
                System.out.println("n1 > n2");
                System.out.println("  " + n1 + " > " + n2 + " -> s1 is longer than s2 -> no window of s2 can fit s1");
                System.out.println("return false");
                return false;
            } else {
                // Print-only: explain why we do not return early
                System.out.println("n1 <= n2");
                System.out.println("  " + n1 + " <= " + n2 + " -> windows of length " + n1 + " fit inside s2");
            }

            // Print-only: index-labelled view so the window's start and end can be read off
            String s2WithIndex = indexedView(s2);
            System.out.println("s2 with index: " + s2WithIndex);

            // count1[j] = how many times letter j appears in s1.
            // count2[j] = how many times letter j appears in the current window of s2.
            // Index j = letter - 'a' maps 'a' -> 0, 'b' -> 1, ..., 'z' -> 25.
            // Python: count1 = [0] * 26
            // Java note: a new int array starts with every slot set to 0, like [0] * 26.
            int[] count1 = new int[26];
            int[] count2 = new int[26];
            System.out.println("int[] count1 = new int[26], int[] count2 = new int[26]");
            System.out.println("  26 slots, one per lowercase letter, all 0");

            // Count the letters of s1, and of the first window s2[0..n1-1] at the same time.
            // Both loops run n1 times, so one loop fills both arrays.
            System.out.println("\n=== build counts for s1 and the first window s2[0.." + (n1 - 1) + "] = \""
                    + s2.substring(0, n1) + "\" ===");
            for (int i = 0; i < n1; i++) {
                System.out.println("--- i = " + i + " (s1[i] = '" + s1.charAt(i) + "', s2[i] = '"
                        + s2.charAt(i) + "') ---");

                // Python: count1[ord(s1[i]) - ord('a')] += 1
                // Java note: subtracting two chars gives an int, so s1.charAt(i) - 'a' is the
                // letter's index directly; Java needs no ord().
                count1[s1.charAt(i) - 'a'] += 1;
                System.out.println("count1[s1.charAt(i) - 'a'] += 1");
                System.out.println("  '" + s1.charAt(i) + "' -> index " + (s1.charAt(i) - 'a')
                        + " -> count1: " + nonzeroCounts(count1));

                // Python: count2[ord(s2[i]) - ord('a')] += 1
                count2[s2.charAt(i) - 'a'] += 1;
                System.out.println("count2[s2.charAt(i) - 'a'] += 1");
                System.out.println("  '" + s2.charAt(i) + "' -> index " + (s2.charAt(i) - 'a')
                        + " -> count2: " + nonzeroCounts(count2));
            }

            // Check the first window before sliding.
            System.out.println("\nArrays.equals(count1, count2) ?  (first window = \"" + s2.substring(0, n1) + "\")");
            System.out.println("  count1: " + nonzeroCounts(count1) + ", count2: " + nonzeroCounts(count2));
            // Python: if count1 == count2: return True
            // Java note: == on two arrays only checks whether they are the same object.
            // Arrays.equals compares the contents slot by slot, like Python's == on lists.
            if (Arrays.equals(count1, count2)) {
                System.out.println("Arrays.equals(count1, count2)");
                System.out.println("  same letter counts -> \"" + s2.substring(0, n1)
                        + "\" is a permutation of \"" + s1 + "\"");
                System.out.println("return true");
                return true;
            } else {
                // Print-only: explain why the first window is not a match
                System.out.println("!Arrays.equals(count1, count2)");
                System.out.println("  differ at " + countDiff(count1, count2) + " -> slide the window");
            }

            // Slide the window one step at a time.
            // i is the new right end, so the window becomes s2[i - n1 + 1 .. i]:
            // s2[i] enters on the right and s2[i - n1] leaves on the left.
            // Python: for i in range(n1, n2):
            for (int i = n1; i < n2; i++) {
                System.out.println("\n=== i = " + i + " (s2[i] = '" + s2.charAt(i) + "' enters, s2[i - n1] = '"
                        + s2.charAt(i - n1) + "' leaves) ===");
                System.out.println("s2 with index: " + s2WithIndex);
                // Python: s2[i - n1:i]
                System.out.println("  window before = \"" + s2.substring(i - n1, i) + "\" (indexes " + (i - n1)
                        + ".." + (i - 1) + "), count2: " + nonzeroCounts(count2));

                // Add the new letter on the right.
                // Python: count2[ord(s2[i]) - ord('a')] += 1
                count2[s2.charAt(i) - 'a'] += 1;
                System.out.println("count2[s2.charAt(i) - 'a'] += 1");
                System.out.println("  '" + s2.charAt(i) + "' (index " + i + ") enters -> count2: "
                        + nonzeroCounts(count2));

                // Remove the letter that just left on the left.
                // Python: count2[ord(s2[i - n1]) - ord('a')] -= 1
                count2[s2.charAt(i - n1) - 'a'] -= 1;
                System.out.println("count2[s2.charAt(i - n1) - 'a'] -= 1");
                System.out.println("  '" + s2.charAt(i - n1) + "' (index " + (i - n1) + ") leaves -> count2: "
                        + nonzeroCounts(count2));

                // Python: s2[i - n1 + 1:i + 1]
                System.out.println("Arrays.equals(count1, count2) ?  (window = \""
                        + s2.substring(i - n1 + 1, i + 1) + "\", indexes " + (i - n1 + 1) + ".." + i + ")");
                System.out.println("  count1: " + nonzeroCounts(count1) + ", count2: " + nonzeroCounts(count2));
                // Python: if count1 == count2: return True
                if (Arrays.equals(count1, count2)) {
                    System.out.println("Arrays.equals(count1, count2)");
                    System.out.println("  same letter counts -> \"" + s2.substring(i - n1 + 1, i + 1)
                            + "\" is a permutation of \"" + s1 + "\"");
                    System.out.println("return true");
                    return true;
                } else {
                    // Print-only: explain why this window is not a match
                    System.out.println("!Arrays.equals(count1, count2)");
                    System.out.println("  differ at " + countDiff(count1, count2) + " -> keep sliding");
                }
            }

            // Print-only: explain why the for loop ended
            System.out.println("\ni >= n2 (" + n2 + ")");
            System.out.println("  every window of length " + n1 + " was checked and none matched");
            System.out.println("return false");
            return false;
        }
    }

    /*
    # Python Solution
    class Solution:
        def checkInclusion(self, s1: str, s2: str) -> bool:
            n1 = len(s1)
            n2 = len(s2)

            if n1 > n2: return False

            count1 = [0] * 26
            count2 = [0] * 26
            for i in range(n1):
                count1[ord(s1[i]) - ord('a')] += 1
                count2[ord(s2[i]) - ord('a')] += 1
            if count1 == count2: return True

            for i in range(n1, n2):
                count2[ord(s2[i]) - ord('a')] += 1
                count2[ord(s2[i - n1]) - ord('a')] -=1
                if count1 == count2: return True
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits: n1 <= n2, the first window not matching, sliding windows not matching
        // (i = 2, 3), and a sliding window matching (i = 4) -> return true.
        // Not reached here: n1 > n2 (Test 4), the first window matching (Test 3),
        // and the for loop ending with no match (Test 2).
        String test1S1 = "ab";
        String test1S2 = "eidbaooo";
        System.out.println("Test 1: " + solution.checkInclusion(test1S1, test1S2));    // true
        System.out.println("-----------------");

        // // No window matches: the for loop ends and returns false.
        // String test2S1 = "ab";
        // String test2S2 = "eidboaoo";
        // System.out.println("Test 2: " + solution.checkInclusion(test2S1, test2S2));    // false
        // System.out.println("-----------------");

        // // The first window already matches: returns true before sliding.
        // String test3S1 = "ab";
        // String test3S2 = "ba";
        // System.out.println("Test 3: " + solution.checkInclusion(test3S1, test3S2));    // true
        // System.out.println("-----------------");

        // // s1 is longer than s2: returns false right away.
        // String test4S1 = "abc";
        // String test4S2 = "ab";
        // System.out.println("Test 4: " + solution.checkInclusion(test4S1, test4S2));    // false
        // System.out.println("-----------------");

        // String test5S1 = "adc";
        // String test5S2 = "dcda";
        // System.out.println("Test 5: " + solution.checkInclusion(test5S1, test5S2));    // true
        // System.out.println("-----------------");

        // // Same letters in every window, but the counts differ ('a' 1 vs 2).
        // String test6S1 = "aab";
        // String test6S2 = "abbab";
        // System.out.println("Test 6: " + solution.checkInclusion(test6S1, test6S2));    // false
        // System.out.println("-----------------");

        // // Equal lengths: only one window, and the sliding loop never runs.
        // String test7S1 = "a";
        // String test7S2 = "b";
        // System.out.println("Test 7: " + solution.checkInclusion(test7S1, test7S2));    // false
        // System.out.println("-----------------");

        // String test8S1 = "hello";
        // String test8S2 = "ooolleoooleh";
        // System.out.println("Test 8: " + solution.checkInclusion(test8S1, test8S2));    // false
        // System.out.println("-----------------");
    }
}
