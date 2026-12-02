// Run: java Lc567_PermutationInString_2.java

import java.util.*;

public class Lc567_PermutationInString_2 {

    // Print-only helper: shows each character with its index, e.g. [0]=x  [1]=b  [2]=b,
    // so the start i and the end j of the window can be read off directly.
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

    // LeetCode 567. Permutation in String
    // Return true if some permutation (rearrangement) of s1 appears as a substring of s2.
    static class Solution {

        // Approach: Brute force over every start index + Hash Map counting, with an early break.
        // Main idea: count the letters of s1 in count1. Then try every start i in s2 and grow
        // a window s2[i..j] to the right, counting its letters in count2 (a fresh map per start).
        //  - If a letter now appears more often than in s1, no window starting at i can work
        //    (growing it further only adds letters), so break and try the next start.
        //  - cur counts how many distinct letters have reached exactly their count in s1.
        //    When cur == need (the number of distinct letters in s1), every letter matches,
        //    so s2[i..j] is a permutation of s1.
        // Why it works: no letter is ever over its s1 count, so when every letter has reached
        // its count, the window holds exactly the letters of s1, the same number of times each.
        // This is not a sliding window: each start i rebuilds count2 from scratch.
        // (sliding_window_java/Lc567_PermutationInString.java is the sliding-window version, which reuses the counts.)
        // Time: O(n2 * n1): for each of the n2 starts, the inner loop runs at most n1 + 1 steps,
        // because a window cannot hold more than n1 letters without one going over its count.
        // Space: O(k), where k is the number of distinct letters (at most 26 lowercase letters).
        public boolean checkInclusion(String s1, String s2) {
            // Print-only: index-labelled view so i and j can be read off directly
            String s2WithIndex = indexedView(s2);
            System.out.println("Input: s1 = \"" + s1 + "\", s2 = \"" + s2 + "\"");
            System.out.println("s2 with index: " + s2WithIndex);

            // Count how many times each letter appears in s1.
            // Java note: toCharArray() copies the String into a char[] so for-each can loop over it.
            Map<Character, Integer> count1 = new HashMap<>();
            for (char c : s1.toCharArray()) {
                count1.put(c, count1.getOrDefault(c, 0) + 1);
            }
            System.out.println("count1.put(c, count1.getOrDefault(c, 0) + 1)  (for each c in s1)");
            System.out.println("  count1 (letter counts of s1): " + count1);

            // need = how many distinct letters s1 has.
            // A window matches once every one of these letters has reached its count.
            int need = count1.size();
            System.out.println("int need = count1.size()");
            System.out.println("  " + need + " distinct letter(s) must reach their count");

            // Try every start index i in s2.
            for (int i = 0; i < s2.length(); i++) {
                System.out.println("\n=== i = " + i + " (window starts at s2[i] = '" + s2.charAt(i) + "') ===");
                System.out.println("s2 with index: " + s2WithIndex);

                // A fresh count for the window that starts at i.
                Map<Character, Integer> count2 = new HashMap<>();
                // cur = how many distinct letters of s1 have reached exactly their count so far.
                int cur = 0;
                System.out.println("Map<Character, Integer> count2 = new HashMap<>(), int cur = 0");
                System.out.println("  new empty window at i = " + i + ", no letters complete yet");

                // Print-only: remembers whether the inner loop stopped with break
                boolean stoppedEarly = false;

                // Grow the window s2[i..j] one letter at a time.
                for (int j = i; j < s2.length(); j++) {
                    char c = s2.charAt(j);
                    System.out.println("--- j = " + j + " (c = s2[j] = '" + c + "'), window = s2[i..j] = \""
                            + s2.substring(i, j + 1) + "\" ---");

                    count2.put(c, count2.getOrDefault(c, 0) + 1);
                    System.out.println("count2.put(c, count2.getOrDefault(c, 0) + 1)");
                    System.out.println("  '" + c + "' count in window: " + (count2.get(c) - 1) + " -> "
                            + count2.get(c) + ", count2: " + count2);

                    // Too many copies of c (or c is not in s1 at all, so its s1 count is 0):
                    // every longer window from this start also has too many, so stop.
                    // Java note: < unboxes both Integer values to int, so this compares numbers.
                    System.out.println("count1.getOrDefault(c, 0) < count2.get(c) ?");
                    System.out.println("  '" + c + "': s1 has " + count1.getOrDefault(c, 0)
                            + ", window has " + count2.get(c));
                    if (count1.getOrDefault(c, 0) < count2.get(c)) {
                        System.out.println("count1.getOrDefault(c, 0) < count2.get(c)");
                        if (count1.getOrDefault(c, 0) == 0) {
                            // Print-only: c never appears in s1
                            System.out.println("  '" + c + "' is not in s1 -> no window starting at i = "
                                    + i + " can match");
                        } else {
                            // Print-only: c appears in s1, but fewer times
                            System.out.println("  too many '" + c + "' (" + count2.get(c) + " > "
                                    + count1.getOrDefault(c, 0) + ") -> no window starting at i = " + i + " can match");
                        }
                        stoppedEarly = true;
                        System.out.println("break");
                        break;
                    } else {
                        // Print-only: explain why we keep going
                        System.out.println("count1.getOrDefault(c, 0) >= count2.get(c)");
                        System.out.println("  '" + c + "' is not over its count -> keep checking");
                    }

                    // c just reached exactly its count in s1: one more letter is complete.
                    // Bug fix (Java only): the original line was
                    //     if (count1.getOrDefault(c, 0) == count2.get(c)) {
                    // Both sides are Integer objects, so == checks whether they are the SAME
                    // object, not whether the numbers are equal. Java reuses Integer objects
                    // only for -128..127, so the original works for small counts but never
                    // matches a count of 128 or more (Test 7 returns false instead of true).
                    // .equals compares the numbers; the algorithm is unchanged.
                    if (count1.getOrDefault(c, 0).equals(count2.get(c))) {
                        cur++;
                        System.out.println("count1.getOrDefault(c, 0).equals(count2.get(c))");
                        System.out.println("  '" + c + "' reached its s1 count (" + count2.get(c) + ")");
                        System.out.println("cur++");
                        System.out.println("  cur: " + (cur - 1) + " -> " + cur + ", need = " + need);
                    } else {
                        // Print-only: c is still below its count in s1
                        System.out.println("!count1.getOrDefault(c, 0).equals(count2.get(c))");
                        System.out.println("  '" + c + "' has " + count2.get(c) + " of " + count1.getOrDefault(c, 0)
                                + " -> not complete yet, cur stays " + cur);
                    }

                    // Every distinct letter of s1 is complete: the window is a permutation of s1.
                    if (cur == need) {
                        System.out.println("cur == need");
                        System.out.println("  all " + need + " letter(s) match -> \"" + s2.substring(i, j + 1)
                                + "\" (indexes " + i + ".." + j + ") is a permutation of \"" + s1 + "\"");
                        System.out.println("return true");
                        return true;
                    } else {
                        // Print-only: some letters are still incomplete
                        System.out.println("cur != need");
                        System.out.println("  " + cur + " of " + need + " letter(s) complete -> grow the window");
                    }
                }

                // Print-only: explain why the inner loop ended when it did not break
                if (!stoppedEarly) {
                    System.out.println("j >= s2.length()");
                    System.out.println("  reached the end of s2 without a match -> try the next start");
                }
            }

            // Print-only: explain why the outer loop ended
            System.out.println("\ni >= s2.length()");
            System.out.println("  every start index was tried and none matched");
            System.out.println("return false");
            return false;
        }
    }

    /*
    # Python Solution
    class Solution:
        def checkInclusion(self, s1: str, s2: str) -> bool:
            count1 = {}
            for c in s1:
                count1[c] = count1.get(c, 0) + 1

            need = len(count1)
            for i in range(len(s2)):
                count2 = {}
                cur = 0
                for j in range(i, len(s2)):
                    c = s2[j]
                    count2[c] = count2.get(c, 0) + 1

                    if count1.get(c, 0) < count2[c]:
                        break

                    if count1.get(c, 0) == count2[c]:
                        cur += 1

                    if cur == need:
                        return True
            return False
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits: c not in s1 -> break (i = 0), too many of a letter in s1 -> break (i = 1),
        // a letter reaching its count (cur++), a letter still below its count, cur != need,
        // and cur == need -> return true (i = 2, window "baa").
        // Not reached here: the inner loop running off the end of s2 (Test 4) and the outer
        // loop ending with no match (Test 3).
        String test1S1 = "aab";
        String test1S2 = "xbbaab";
        System.out.println("Test 1: " + solution.checkInclusion(test1S1, test1S2));    // true
        System.out.println("-----------------");

        // String test2S1 = "ab";
        // String test2S2 = "eidbaooo";
        // System.out.println("Test 2: " + solution.checkInclusion(test2S1, test2S2));    // true
        // System.out.println("-----------------");

        // // No window matches: the outer loop ends and returns false.
        // String test3S1 = "ab";
        // String test3S2 = "eidboaoo";
        // System.out.println("Test 3: " + solution.checkInclusion(test3S1, test3S2));    // false
        // System.out.println("-----------------");

        // // s1 is longer than s2: the inner loop runs off the end of s2 without a match.
        // String test4S1 = "abc";
        // String test4S2 = "ab";
        // System.out.println("Test 4: " + solution.checkInclusion(test4S1, test4S2));    // false
        // System.out.println("-----------------");

        // String test5S1 = "adc";
        // String test5S2 = "dcda";
        // System.out.println("Test 5: " + solution.checkInclusion(test5S1, test5S2));    // true
        // System.out.println("-----------------");

        // String test6S1 = "hello";
        // String test6S2 = "ooolleoooleh";
        // System.out.println("Test 6: " + solution.checkInclusion(test6S1, test6S2));    // false
        // System.out.println("-----------------");

        // // A count of 128: the original == on two Integer objects would return false here.
        // String test7S1 = "a".repeat(128);
        // String test7S2 = "a".repeat(128);
        // System.out.println("Test 7: " + solution.checkInclusion(test7S1, test7S2));    // true
        // System.out.println("-----------------");
    }
}
