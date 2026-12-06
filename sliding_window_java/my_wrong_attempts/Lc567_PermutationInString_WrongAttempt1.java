// Run: java Lc567_PermutationInString_WrongAttempt1.java

import java.util.*;

public class Lc567_PermutationInString_WrongAttempt1 {

    // Print-only helper: shows each character with its index, e.g. [0]=e  [1]=i  [2]=d,
    // so l and r can be read off directly.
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

    // Print-only helper: lists the letters with countS1[j] != countS2[j], e.g. 'a' (s1: 1, window: 0),
    // so you can see which letters are keeping match below 26.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String countDiff(int[] countS1, int[] countS2) {
        List<String> parts = new ArrayList<>();
        for (int j = 0; j < 26; j++) {
            if (countS1[j] != countS2[j]) {
                parts.add("'" + (char) ('a' + j) + "' (s1: " + countS1[j] + ", window: " + countS2[j] + ")");
            }
        }
        if (parts.isEmpty()) {
            return "none";
        }
        return String.join(", ", parts);
    }

    // Print-only helper: names one entry of a count array with its value and what it counts,
    // e.g. countS1['c'] = 0 (in s1).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String entry(String name, char letter, int value, String where) {
        return name + "['" + letter + "'] = " + value + " (in " + where + ")";
    }

    // Print-only helper: names one entry of a count array and shows its change,
    // e.g. countS2['x'] (in window): 0 -> 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String change(String name, char letter, int before, int after, String where) {
        return name + "['" + letter + "'] (in " + where + "): " + before + " -> " + after;
    }

    // Print-only helper: compares one letter's countS2 and countS1 values (in the same order as
    // the code's conditions) and writes == or != to match them,
    // e.g. countS2['c'] = 0 (in window) == countS1['c'] = 0 (in s1).
    // The values are passed in (not read from the arrays), so it can also show a value from
    // before a change, e.g. pair(c, countS2[index] - 1, countS1[index]).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pair(char letter, int s2Value, int s1Value) {
        String op;
        if (s2Value == s1Value) {
            op = " == ";
        } else {
            op = " != ";
        }
        return entry("countS2", letter, s2Value, "window") + op + entry("countS1", letter, s1Value, "s1");
    }

    // LeetCode 567. Permutation in String
    // Return true if some permutation (rearrangement) of s1 appears as a substring of s2.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Sliding Window (fixed size) + frequency counting with a match counter.
    // Plan: a window of s2 is a permutation of s1 exactly when every letter appears as many
    // times in the window as in s1. Keep
    //     match = how many of the 26 letters have countS2[letter] == countS1[letter].
    // The window is a permutation of s1 exactly when match == 26. Sliding the window one step
    // changes only two letters (one enters on the right, one leaves on the left), so match is
    // updated in O(1) per step.
    //
    // THE BUG: match == 26 is read only once, after the loop (`return match == 26`),
    //   so only the LAST window is ever checked.
    //   - Middle windows: while sliding, match can reach 26 (the window IS a permutation), but
    //     nothing inside the loop looks at it. The next slide changes match again, and that
    //     window is lost.
    //   - First window: it was meant to be checked by `countS1.equals(countS2)`, but on arrays
    //     .equals compares references (are these the SAME array object?), not contents.
    //     countS1 and countS2 are two different arrays, so it is always false.
    //
    //     s1 = "a", s2 = "ab". The first window "a" matches: match = 26.
    //     countS1.equals(countS2) is false (two different arrays), so no return true.
    //     r = 1: 'b' enters -> match 26 -> 25, 'a' leaves -> match 25 -> 24.
    //     The loop ends and `return match == 26` gives 24 == 26 -> false.
    //     The real answer is true: "a" (s2[0..0]) is a permutation of "a".
    //
    //   In short: every window except the last is never checked. So this attempt can only
    //   say false wrongly, never true: when it returns true, the last window really is a
    //   permutation of s1. It is wrong exactly when a permutation exists, s1 is shorter than s2,
    //   and the last window is not a permutation.
    //
    // Why many tests still pass (but LeetCode example 1, s1 = "ab", s2 = "eidbaooo", FAILS):
    //   - When the answer is false (LeetCode example 2), returning false is always right.
    //   - When the permutation is the last window ("cab", "dcda"), the final return finds it.
    //   - When s1 and s2 have the same length ("ab" / "ba"), the loop never runs and the only
    //     window is also the last one.
    //   - When a permutation shows up again at the end ("abab"), the earlier ones are missed
    //     but the last one saves the answer.
    //
    // THE FIX: check match at the START of each pass, before sliding:
    //     for (int r = s1.length(); r < s2.length(); r++) {
    //         if (match == 26) {
    //             return true;
    //         }
    //         ...
    //     }
    // At r = s1.length() this checks the first window, then every middle window; the final
    // `return match == 26` checks the last one. With that line the `.equals` check is not
    // needed at all.
    // Fixing only the `.equals` line (to Arrays.equals(countS1, countS2)) is NOT enough: it
    // checks the first window, but middle windows are still missed (Test 2, "eidbaooo").
    // Time (fixed version): O(26 + n2) = O(n2): 26 steps to set up match, then O(1) per window.
    // Space: O(26) = O(1): two count arrays of fixed size 26.
    // =================================================================================
    static class Solution {

        public boolean checkInclusion(String s1, String s2) {
            System.out.println("Input: s1 = \"" + s1 + "\", s2 = \"" + s2 + "\"");

            // A window of s2 must have the same length as s1.
            // If s1 is longer than s2, no window fits, so the answer is false.
            if (s1.length() > s2.length()) {
                System.out.println("s1.length() > s2.length()");
                System.out.println("  " + s1.length() + " > " + s2.length()
                        + " -> s1 is longer than s2 -> no window of s2 can fit s1");
                System.out.println("return false");
                return false;
            } else {
                // Print-only: explain why we do not return early
                System.out.println("s1.length() <= s2.length()");
                System.out.println("  " + s1.length() + " <= " + s2.length() + " -> windows of length "
                        + s1.length() + " fit inside s2");
            }

            // Print-only: index-labelled view so l and r can be read off directly
            String s2WithIndex = indexedView(s2);
            System.out.println("s2 with index: " + s2WithIndex);

            // countS1[j] = how many times letter j ('a' + j) appears in s1.
            // countS2[j] = how many times letter j appears in the current window of s2.
            // Java note: a new int array starts with every slot set to 0.
            int[] countS1 = new int[26];
            int[] countS2 = new int[26];

            // Count the letters of s1, and of the first window s2[0..n1-1] at the same time.
            // Java note: subtracting two chars gives an int, so s1.charAt(i) - 'a' is the
            // letter's index ('a' -> 0, 'b' -> 1, ..., 'z' -> 25).
            System.out.println("\n=== count s1 = \"" + s1 + "\" and the first window s2[0.." + (s1.length() - 1)
                    + "] = \"" + s2.substring(0, s1.length()) + "\" ===");
            for (int i = 0; i < s1.length(); i++) {
                System.out.println("--- i = " + i + " (s1[i] = '" + s1.charAt(i) + "', s2[i] = '"
                        + s2.charAt(i) + "') ---");

                countS1[s1.charAt(i) - 'a']++;
                System.out.println("countS1[s1.charAt(i) - 'a']++");
                System.out.println("  " + change("countS1", s1.charAt(i), countS1[s1.charAt(i) - 'a'] - 1,
                        countS1[s1.charAt(i) - 'a'], "s1") + ", countS1: " + nonzeroCounts(countS1));

                countS2[s2.charAt(i) - 'a']++;
                System.out.println("countS2[s2.charAt(i) - 'a']++");
                System.out.println("  " + change("countS2", s2.charAt(i), countS2[s2.charAt(i) - 'a'] - 1,
                        countS2[s2.charAt(i) - 'a'], "window") + ", countS2: " + nonzeroCounts(countS2));
            }

            // Print-only: explain why the for loop ended
            System.out.println("i >= s1.length()");
            System.out.println("  all " + s1.length() + " letters of s1 and of the first window \""
                    + s2.substring(0, s1.length()) + "\" are counted");
            System.out.println("  countS1 (in s1): " + nonzeroCounts(countS1) + ", countS2 (in window): "
                    + nonzeroCounts(countS2));

            // Check the first window before sliding.
            // BUG: on arrays, .equals is Object.equals: it checks whether countS1 and countS2 are the
            // SAME array object, not whether they hold the same numbers. They are two different
            // arrays, so this is always false and the first window is never checked here.
            // Usual form for comparing contents: if (Arrays.equals(countS1, countS2)) { ... }
            // (THE FIX above makes this check unnecessary: the loop checks the first window.)
            // Java note: arrays do not override equals, so a.equals(b) behaves like a == b.
            // Arrays.equals(a, b) compares them slot by slot, like Python's == on lists.
            if (countS1.equals(countS2)) {
                // Never runs: countS1 and countS2 are never the same array object.
                System.out.println("countS1.equals(countS2)");
                System.out.println("return true");
                return true;
            } else {
                // Print-only: why .equals is false, and whether the contents are actually equal
                System.out.println("!countS1.equals(countS2)");
                System.out.println("  countS1 and countS2 are two different arrays -> .equals (reference check) is always false");
                if (Arrays.equals(countS1, countS2)) {
                    System.out.println("  BUG: the contents ARE equal -> the first window \"" + s2.substring(0, s1.length())
                            + "\" is a permutation of \"" + s1 + "\", but this check cannot see it");
                } else {
                    System.out.println("  the contents differ too (" + countDiff(countS1, countS2)
                            + ") -> nothing missed here");
                }
            }

            // Count how many of the 26 letters already have countS1[i] == countS2[i]
            // (as many in the first window as in s1).
            // Letters that appear in neither s1 nor the window (both counts 0) count as matches too.
            int match = 0;
            System.out.println("\n=== int match = 0, then check all 26 letters ===");
            for (int i = 0; i < countS1.length; i++) {
                // Print-only: one compact line per letter, since this loop always runs 26 times
                if (countS1[i] == countS2[i]) {
                    match++;
                    System.out.println("--- i = " + i + " --- countS1[i] == countS2[i]: "
                            + pair((char) ('a' + i), countS2[i], countS1[i])
                            + " -> match++ -> match: " + (match - 1) + " -> " + match);
                } else {
                    // Print-only: this letter does not match yet
                    System.out.println("--- i = " + i + " --- countS1[i] != countS2[i]: "
                            + pair((char) ('a' + i), countS2[i], countS1[i]) + " -> match stays " + match);
                }
            }

            // Print-only: explain why the for loop ended
            System.out.println("i >= countS1.length");
            System.out.println("  all 26 letters checked -> match = " + match + " of 26, unequal letters: "
                    + countDiff(countS1, countS2));

            // l is the left end of the window, r is the letter about to enter on the right.
            // Before each pass, the window is s2[l..r-1].
            int l = 0;
            System.out.println("int l = 0");
            System.out.println("  window starts at index 0");

            // Print-only: the first permutation window this attempt slides past without checking
            String missedWindow = "";

            for (int r = s1.length(); r < s2.length(); r++) {
                System.out.println("\n=== r = " + r + " (s2[r] = '" + s2.charAt(r) + "' enters), l = " + l
                        + " (s2[l] = '" + s2.charAt(l) + "' leaves) ===");
                System.out.println("s2 with index: " + s2WithIndex);
                System.out.println("  window = s2[l..r-1] = \"" + s2.substring(l, r) + "\", match = " + match
                        + ", unequal letters: " + countDiff(countS1, countS2));

                // BUG: nothing checks match == 26 here, so the current window s2[l..r-1] is never
                // tested before it slides away. THE FIX puts `if (match == 26) { return true; }` here.
                // Print-only: show what the missing check would have seen
                if (match == 26) {
                    System.out.println("  MISSED: match == 26 -> window \"" + s2.substring(l, r) + "\" (s2[" + l + ".."
                            + (r - 1) + "]) IS a permutation of \"" + s1 + "\", but nothing checks it before sliding");
                    if (missedWindow.isEmpty()) {
                        missedWindow = "\"" + s2.substring(l, r) + "\" (s2[" + l + ".." + (r - 1) + "])";
                    }
                } else {
                    System.out.println("  match = " + match + " != 26 -> this window is not a permutation, nothing missed");
                }

                // Add the letter on the right: the window now has one more s2[r].
                // Print-only: the letters that enter on the right and leave on the left
                char entering = s2.charAt(r);
                char leaving = s2.charAt(l);

                int index = s2.charAt(r) - 'a';
                countS2[index]++;
                System.out.println("countS2[index]++  (index = s2.charAt(r) - 'a' = " + index + ")");
                System.out.println("  '" + entering + "' enters -> "
                        + change("countS2", entering, countS2[index] - 1, countS2[index], "window")
                        + ", " + entry("countS1", entering, countS1[index], "s1"));
                if (countS2[index] == countS1[index]) {
                    // countS2[index] (in the window) was one lower than countS1[index] (in s1) before
                    // this add, and now they are equal: this letter now matches.
                    match++;
                    System.out.println("countS2[index] == countS1[index]");
                    System.out.println("  " + pair(entering, countS2[index], countS1[index])
                            + " -> '" + entering + "' now matches");
                    System.out.println("match++");
                    System.out.println("  match: " + (match - 1) + " -> " + match);
                } else if (countS2[index] == countS1[index] + 1) {
                    // countS2[index] and countS1[index] were equal before this add, and now
                    // countS2[index] is one higher: the window has one too many of this letter.
                    match--;
                    System.out.println("countS2[index] == countS1[index] + 1");
                    System.out.println("  before the add: " + pair(entering, countS2[index] - 1, countS1[index])
                            + " -> '" + entering + "' was matching");
                    System.out.println("  now: " + pair(entering, countS2[index], countS1[index])
                            + " -> the window has one '" + entering + "' too many -> '" + entering
                            + "' no longer matches");
                    System.out.println("match--");
                    System.out.println("  match: " + (match + 1) + " -> " + match);
                } else {
                    // Print-only: countS2[index] != countS1[index] before the add and still after it
                    System.out.println("countS2[index] != countS1[index] && countS2[index] != countS1[index] + 1");
                    System.out.println("  before the add: " + pair(entering, countS2[index] - 1, countS1[index]));
                    System.out.println("  now: " + pair(entering, countS2[index], countS1[index])
                            + " -> unequal both times -> match stays " + match);
                }

                // Remove the letter on the left: the window now has one fewer s2[l].
                index = s2.charAt(l) - 'a';
                countS2[index]--;
                System.out.println("countS2[index]--  (index = s2.charAt(l) - 'a' = " + index + ")");
                System.out.println("  '" + leaving + "' leaves -> "
                        + change("countS2", leaving, countS2[index] + 1, countS2[index], "window")
                        + ", " + entry("countS1", leaving, countS1[index], "s1"));
                if (countS2[index] == countS1[index]) {
                    // countS2[index] (in the window) was one higher than countS1[index] (in s1) before
                    // this remove, and now they are equal: this letter now matches.
                    match++;
                    System.out.println("countS2[index] == countS1[index]");
                    System.out.println("  " + pair(leaving, countS2[index], countS1[index])
                            + " -> '" + leaving + "' now matches");
                    System.out.println("match++");
                    System.out.println("  match: " + (match - 1) + " -> " + match);
                } else if (countS2[index] == countS1[index] - 1) {
                    // countS2[index] and countS1[index] were equal before this remove, and now
                    // countS2[index] is one lower: the window has one too few of this letter.
                    match--;
                    System.out.println("countS2[index] == countS1[index] - 1");
                    System.out.println("  before the remove: " + pair(leaving, countS2[index] + 1, countS1[index])
                            + " -> '" + leaving + "' was matching");
                    System.out.println("  now: " + pair(leaving, countS2[index], countS1[index])
                            + " -> the window has one '" + leaving + "' too few -> '" + leaving
                            + "' no longer matches");
                    System.out.println("match--");
                    System.out.println("  match: " + (match + 1) + " -> " + match);
                } else {
                    // Print-only: countS2[index] != countS1[index] before the remove and still after it
                    System.out.println("countS2[index] != countS1[index] && countS2[index] != countS1[index] - 1");
                    System.out.println("  before the remove: " + pair(leaving, countS2[index] + 1, countS1[index]));
                    System.out.println("  now: " + pair(leaving, countS2[index], countS1[index])
                            + " -> unequal both times -> match stays " + match);
                }
                l++;
                System.out.println("l++");
                System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);

                System.out.println("End of this pass: window = s2[l..r] = \"" + s2.substring(l, r + 1)
                        + "\", match = " + match);
            }

            // Print-only: explain why the for loop ended
            System.out.println("\nr >= s2.length()");
            System.out.println("  no letters left to slide in");

            // Only the last window s2[l..n2-1] is checked here.
            System.out.println("return match == 26");
            System.out.println("  last window \"" + s2.substring(l) + "\": match = " + match + " -> " + (match == 26));
            // Print-only: say whether a permutation window was slid past without being checked
            if (match != 26 && !missedWindow.isEmpty()) {
                System.out.println("  WRONG: returns false, but the window " + missedWindow
                        + " was a permutation of \"" + s1 + "\" and was never checked");
            } else if (match == 26 && !missedWindow.isEmpty()) {
                System.out.println("  OK by luck: the last window is a permutation, so true is right, even though the window "
                        + missedWindow + " was missed earlier");
            } else {
                System.out.println("  OK: no permutation window was missed");
            }
            return match == 26;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean checkInclusion(String s1, String s2) {
            if (s1.length() > s2.length()) {
                return false;
            }
            int[] countS1 = new int[26];
            int[] countS2 = new int[26];
            for (int i = 0; i < s1.length(); i++) {
                countS1[s1.charAt(i) - 'a']++;
                countS2[s2.charAt(i) - 'a']++;
            }
            if (countS1.equals(countS2)) {
                return true;
            }
            int match = 0;
            for (int i = 0; i < countS1.length; i++) {
                if (countS1[i] == countS2[i]) {
                    match++;
                }
            }
            int l = 0;
            for (int r = s1.length(); r < s2.length(); r++) {
                int index = s2.charAt(r) - 'a';
                countS2[index]++;
                if (countS2[index] == countS1[index]) {
                    match++;
                } else if (countS2[index] == countS1[index] + 1) {
                    match--;
                }

                index = s2.charAt(l) - 'a';
                countS2[index]--;
                if (countS2[index] == countS1[index]) {
                    match++;
                } else if (countS2[index] == countS1[index] - 1) {
                    match--;
                }
                l++;
            }
            return match == 26;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def checkInclusion(self, s1: str, s2: str) -> bool:
            if len(s1) > len(s2):
                return False
            count_s1 = [0] * 26
            count_s2 = [0] * 26
            for i in range(len(s1)):
                count_s1[ord(s1[i]) - ord('a')] += 1
                count_s2[ord(s2[i]) - ord('a')] += 1
            if count_s1 is count_s2:
                return True
            match = 0
            for i in range(len(count_s1)):
                if count_s1[i] == count_s2[i]:
                    match += 1
            l = 0
            for r in range(len(s1), len(s2)):
                index = ord(s2[r]) - ord('a')
                count_s2[index] += 1
                if count_s2[index] == count_s1[index]:
                    match += 1
                elif count_s2[index] == count_s1[index] + 1:
                    match -= 1
                index = ord(s2[l]) - ord('a')
                count_s2[index] -= 1
                if count_s2[index] == count_s1[index]:
                    match += 1
                elif count_s2[index] == count_s1[index] - 1:
                    match -= 1
                l += 1
            return match == 26
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (every branch, LeetCode example 1), 3, 4, 5, 6, 7, 8, 9, 10, 11 <<<

        // Best test to start with: the smallest input that fails (3 characters in total).
        // The first window "a" matches (match = 26), but countS1.equals(countS2) is false; at r = 1
        // the MISSED line fires, then 'b' enters (match-- via countS2 == countS1 + 1) and 'a'
        // leaves (match-- via countS2 == countS1 - 1), so the final check sees match = 24.
        // Test 1 hits: s1.length() <= s2.length(), .equals false with equal contents (BUG),
        // MISSED, the entering + 1 branch, the leaving - 1 branch, the loop ending, and WRONG.
        // Not reached here: the == branches, the "unequal both times" branches and "nothing
        // missed" (see Test 2), and the early return (Test 7).
        String test1S1 = "a";
        String test1S2 = "ab";
        System.out.println("Test 1: " + solution.checkInclusion(test1S1, test1S2));    // false  (WRONG: correct is true, "a" at s2[0..0])
        System.out.println("-----------------");

        // // LeetCode example 1 FAILS, and reaches every branch in the loop: "ba" (s2[3..4]) is
        // // found with match == 26 at r = 5 (MISSED), then slides away
        // String test2S1 = "ab";
        // String test2S2 = "eidbaooo";
        // System.out.println("Test 2: " + solution.checkInclusion(test2S1, test2S2));    // false  (WRONG: correct is true, "ba" at s2[3..4])
        // System.out.println("-----------------");

        // // The permutation is the FIRST window: only the .equals check could find it, and it
        // // cannot. Arrays.equals would fix this test, but not Test 2.
        // String test3S1 = "ab";
        // String test3S2 = "abc";
        // System.out.println("Test 3: " + solution.checkInclusion(test3S1, test3S2));    // false  (WRONG: correct is true, "ab" at s2[0..1])
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: no permutation exists, and returning false is always right then
        // String test4S1 = "ab";
        // String test4S2 = "eidboaoo";
        // System.out.println("Test 4: " + solution.checkInclusion(test4S1, test4S2));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: the permutation "ab" is the LAST window, which the final return checks
        // String test5S1 = "ab";
        // String test5S2 = "cab";
        // System.out.println("Test 5: " + solution.checkInclusion(test5S1, test5S2));    // true  (correct)
        // System.out.println("-----------------");

        // // PASSES: equal lengths, so the loop never runs and the only window is the last one
        // String test6S1 = "ab";
        // String test6S2 = "ba";
        // System.out.println("Test 6: " + solution.checkInclusion(test6S1, test6S2));    // true  (correct)
        // System.out.println("-----------------");

        // // s1 is longer than s2: the early return
        // String test7S1 = "abc";
        // String test7S2 = "ab";
        // System.out.println("Test 7: " + solution.checkInclusion(test7S1, test7S2));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES by luck: "ab" (s2[0..1]) and "ba" (s2[1..2]) are missed, but "ab" shows up
        // // again as the last window
        // String test8S1 = "ab";
        // String test8S2 = "abab";
        // System.out.println("Test 8: " + solution.checkInclusion(test8S1, test8S2));    // true  (correct)
        // System.out.println("-----------------");

        // // PASSES: the permutation "cda" is the last window
        // String test9S1 = "adc";
        // String test9S2 = "dcda";
        // System.out.println("Test 9: " + solution.checkInclusion(test9S1, test9S2));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input, no permutation: PASSES
        // String test10S1 = "hello";
        // String test10S2 = "ooolleoooleh";
        // System.out.println("Test 10: " + solution.checkInclusion(test10S1, test10S2));    // false  (correct)
        // System.out.println("-----------------");

        // // Longer input that FAILS: "bca" (s2[2..4]) is missed in the middle
        // String test11S1 = "abc";
        // String test11S2 = "zzbcazz";
        // System.out.println("Test 11: " + solution.checkInclusion(test11S1, test11S2));    // false  (WRONG: correct is true, "bca" at s2[2..4])
        // System.out.println("-----------------");
    }
}
