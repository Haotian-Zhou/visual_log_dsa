// Run: java Lc567_PermutationInString_3.java

import java.util.*;

public class Lc567_PermutationInString_3 {

    // Print-only helper: shows each character with its index, e.g. [0]=a  [1]=y  [2]=x,
    // so the pointers l and r can be read off directly.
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

    // Print-only helper: lists the letters with s1Count[j] != s2Count[j], e.g. 'a' (s1: 1, window: 0),
    // so you can see which letters are keeping matches below 26.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String countDiff(int[] s1Count, int[] s2Count) {
        List<String> parts = new ArrayList<>();
        for (int j = 0; j < 26; j++) {
            if (s1Count[j] != s2Count[j]) {
                parts.add("'" + (char) ('a' + j) + "' (s1: " + s1Count[j] + ", window: " + s2Count[j] + ")");
            }
        }
        if (parts.isEmpty()) {
            return "none";
        }
        return String.join(", ", parts);
    }

    // Print-only helper: names one entry of a count array with its value and what it counts,
    // e.g. s1Count['c'] = 0 (in s1).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String entry(String name, char letter, int value, String where) {
        return name + "['" + letter + "'] = " + value + " (in " + where + ")";
    }

    // Print-only helper: names one entry of a count array and shows its change,
    // e.g. s2Count['x'] (in window): 0 -> 1.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String change(String name, char letter, int before, int after, String where) {
        return name + "['" + letter + "'] (in " + where + "): " + before + " -> " + after;
    }

    // Print-only helper: compares one letter's s1Count and s2Count values and writes == or !=
    // to match them, e.g. s1Count['c'] = 0 (in s1) == s2Count['c'] = 0 (in window).
    // The values are passed in (not read from the arrays), so it can also show a value from
    // before a change, e.g. pair(c, s1Count[index], s2Count[index] - 1).
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pair(char letter, int s1Value, int s2Value) {
        String op;
        if (s1Value == s2Value) {
            op = " == ";
        } else {
            op = " != ";
        }
        return entry("s1Count", letter, s1Value, "s1") + op + entry("s2Count", letter, s2Value, "window");
    }

    // LeetCode 567. Permutation in String
    // Return true if some permutation (rearrangement) of s1 appears as a substring of s2.
    static class Solution {

        // Classic pattern: Sliding Window (fixed size) + frequency counting with a match counter.
        // Main idea: a window of s2 is a permutation of s1 exactly when every letter appears as
        // many times in the window as in s1, i.e. s1Count[letter] == s2Count[letter] for all 26
        // letters. Instead of comparing all 26 pairs for every window, keep
        //     matches = how many of the 26 letters currently have s1Count[letter] == s2Count[letter].
        // The window is a permutation of s1 exactly when matches == 26.
        // Why it works: sliding the window one step changes only two entries of s2Count
        // (s2Count[entering letter]++ on the right and s2Count[leaving letter]-- on the left);
        // s1Count never changes. So only those two letters can change matches. For each one:
        //  - s1Count[letter] == s2Count[letter] just became true            -> matches++
        //  - s1Count[letter] == s2Count[letter] was true and just became false -> matches--
        //  - s1Count[letter] != s2Count[letter] before and after            -> matches stays the same
        // Time: O(26 + n2) = O(n2): 26 steps to set up matches, then O(1) work per window.
        // (The first version, Lc567_PermutationInString.java, compares all 26 pairs
        // s1Count[j] vs s2Count[j] for every window: O(26 * n2).)
        // Space: O(26) = O(1): two count arrays of fixed size 26.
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

            // s1Count[j] = how many times letter j ('a' + j) appears in s1.
            // s2Count[j] = how many times letter j appears in the current window of s2.
            // Java note: a new int array starts with every slot set to 0.
            int[] s1Count = new int[26];
            int[] s2Count = new int[26];

            // Count the letters of s1, and of the first window s2[0..n1-1] at the same time.
            // Java note: subtracting two chars gives an int, so s1.charAt(i) - 'a' is the
            // letter's index ('a' -> 0, 'b' -> 1, ..., 'z' -> 25).
            System.out.println("\n=== count s1 = \"" + s1 + "\" and the first window s2[0.." + (s1.length() - 1)
                    + "] = \"" + s2.substring(0, s1.length()) + "\" ===");
            for (int i = 0; i < s1.length(); i++) {
                System.out.println("--- i = " + i + " (s1[i] = '" + s1.charAt(i) + "', s2[i] = '"
                        + s2.charAt(i) + "') ---");

                s1Count[s1.charAt(i) - 'a']++;
                System.out.println("s1Count[s1.charAt(i) - 'a']++");
                System.out.println("  " + change("s1Count", s1.charAt(i), s1Count[s1.charAt(i) - 'a'] - 1,
                        s1Count[s1.charAt(i) - 'a'], "s1") + ", s1Count: " + nonzeroCounts(s1Count));

                s2Count[s2.charAt(i) - 'a']++;
                System.out.println("s2Count[s2.charAt(i) - 'a']++");
                System.out.println("  " + change("s2Count", s2.charAt(i), s2Count[s2.charAt(i) - 'a'] - 1,
                        s2Count[s2.charAt(i) - 'a'], "window") + ", s2Count: " + nonzeroCounts(s2Count));
            }

            // Print-only: explain why the for loop ended
            System.out.println("i >= s1.length()");
            System.out.println("  all " + s1.length() + " letters of s1 and of the first window \""
                    + s2.substring(0, s1.length()) + "\" are counted");
            System.out.println("  s1Count (in s1): " + nonzeroCounts(s1Count) + ", s2Count (in window): "
                    + nonzeroCounts(s2Count));

            // Count how many of the 26 letters already have s1Count[i] == s2Count[i]
            // (as many in the first window as in s1).
            // Letters that appear in neither s1 nor the window (s1Count[i] == s2Count[i] == 0)
            // count as matches too.
            int matches = 0;
            System.out.println("\n=== int matches = 0, then check all 26 letters ===");
            for (int i = 0; i < 26; i++) {
                // Print-only: one compact line per letter, since this loop always runs 26 times
                if (s1Count[i] == s2Count[i]) {
                    matches++;
                    System.out.println("--- i = " + i + " --- s1Count[i] == s2Count[i]: "
                            + pair((char) ('a' + i), s1Count[i], s2Count[i])
                            + " -> matches++ -> matches: " + (matches - 1) + " -> " + matches);
                } else {
                    // Print-only: this letter does not match yet
                    System.out.println("--- i = " + i + " --- s1Count[i] != s2Count[i]: "
                            + pair((char) ('a' + i), s1Count[i], s2Count[i]) + " -> matches stays " + matches);
                }
            }

            // Print-only: explain why the for loop ended
            System.out.println("i >= 26");
            System.out.println("  all 26 letters checked -> matches = " + matches + " of 26, unequal letters: "
                    + countDiff(s1Count, s2Count));

            // l is the left end of the window, r is the letter about to enter on the right.
            // Before each step, the window is s2[l..r-1].
            int l = 0;
            System.out.println("int l = 0");
            System.out.println("  window starts at index 0");

            for (int r = s1.length(); r < s2.length(); r++) {
                System.out.println("\n=== r = " + r + " (s2[r] = '" + s2.charAt(r) + "' enters), l = " + l
                        + " (s2[l] = '" + s2.charAt(l) + "' leaves) ===");
                System.out.println("s2 with index: " + s2WithIndex);
                System.out.println("  window = s2[l..r-1] = \"" + s2.substring(l, r) + "\", matches = " + matches
                        + ", unequal letters: " + countDiff(s1Count, s2Count));

                // Original-code quirk: the current window s2[l..r-1] is checked at the START of
                // the pass, before sliding. So the first window is checked here when r = n1, and
                // the last window (after the final slide) is checked by the return after the loop.
                if (matches == 26) {
                    System.out.println("matches == 26");
                    System.out.println("  all 26 letters match -> \"" + s2.substring(l, r)
                            + "\" is a permutation of \"" + s1 + "\"");
                    System.out.println("return true");
                    return true;
                } else {
                    // Print-only: explain why this window is not a match
                    System.out.println("matches != 26");
                    System.out.println("  " + (26 - matches) + " letter(s) still have s1Count != s2Count -> slide the window");
                }

                // Add the letter on the right: the window now has one more s2[r].
                // Print-only: the letters that enter on the right and leave on the left
                char entering = s2.charAt(r);
                char leaving = s2.charAt(l);

                int index = s2.charAt(r) - 'a';
                s2Count[index]++;
                System.out.println("s2Count[index]++  (index = s2.charAt(r) - 'a' = " + index + ")");
                System.out.println("  '" + entering + "' enters -> "
                        + change("s2Count", entering, s2Count[index] - 1, s2Count[index], "window")
                        + ", " + entry("s1Count", entering, s1Count[index], "s1"));
                if (s1Count[index] == s2Count[index]) {
                    // s1Count[index] (in s1) and s2Count[index] (in the window) were one apart before
                    // this add (s2Count[index] was one lower), and are now equal: this letter now matches.
                    matches++;
                    System.out.println("s1Count[index] == s2Count[index]");
                    System.out.println("  " + pair(entering, s1Count[index], s2Count[index])
                            + " -> '" + entering + "' now matches");
                    System.out.println("matches++");
                    System.out.println("  matches: " + (matches - 1) + " -> " + matches);
                } else if (s1Count[index] + 1 == s2Count[index]) {
                    // s1Count[index] and s2Count[index] were equal before this add, and now
                    // s2Count[index] is one higher: the window has one too many of this letter.
                    matches--;
                    System.out.println("s1Count[index] + 1 == s2Count[index]");
                    System.out.println("  before the add: " + pair(entering, s1Count[index], s2Count[index] - 1)
                            + " -> '" + entering + "' was matching");
                    System.out.println("  now: " + pair(entering, s1Count[index], s2Count[index])
                            + " -> s2Count is s1Count + 1 -> the window has one '" + entering
                            + "' too many -> '" + entering + "' no longer matches");
                    System.out.println("matches--");
                    System.out.println("  matches: " + (matches + 1) + " -> " + matches);
                } else {
                    // Print-only: s1Count[index] != s2Count[index] before the add and still after it
                    System.out.println("s1Count[index] != s2Count[index] && s1Count[index] + 1 != s2Count[index]");
                    System.out.println("  before the add: " + pair(entering, s1Count[index], s2Count[index] - 1));
                    System.out.println("  now: " + pair(entering, s1Count[index], s2Count[index])
                            + " -> unequal both times -> matches stays " + matches);
                }

                // Remove the letter on the left: the window now has one fewer s2[l].
                index = s2.charAt(l) - 'a';
                s2Count[index]--;
                System.out.println("s2Count[index]--  (index = s2.charAt(l) - 'a' = " + index + ")");
                System.out.println("  '" + leaving + "' leaves -> "
                        + change("s2Count", leaving, s2Count[index] + 1, s2Count[index], "window")
                        + ", " + entry("s1Count", leaving, s1Count[index], "s1"));
                if (s1Count[index] == s2Count[index]) {
                    // s1Count[index] (in s1) and s2Count[index] (in the window) were one apart before
                    // this remove (s2Count[index] was one higher), and are now equal: this letter now matches.
                    matches++;
                    System.out.println("s1Count[index] == s2Count[index]");
                    System.out.println("  " + pair(leaving, s1Count[index], s2Count[index])
                            + " -> '" + leaving + "' now matches");
                    System.out.println("matches++");
                    System.out.println("  matches: " + (matches - 1) + " -> " + matches);
                } else if (s1Count[index] - 1 == s2Count[index]) {
                    // s1Count[index] and s2Count[index] were equal before this remove, and now
                    // s2Count[index] is one lower: the window has one too few of this letter.
                    matches--;
                    System.out.println("s1Count[index] - 1 == s2Count[index]");
                    System.out.println("  before the remove: " + pair(leaving, s1Count[index], s2Count[index] + 1)
                            + " -> '" + leaving + "' was matching");
                    System.out.println("  now: " + pair(leaving, s1Count[index], s2Count[index])
                            + " -> s2Count is s1Count - 1 -> the window has one '" + leaving
                            + "' too few -> '" + leaving + "' no longer matches");
                    System.out.println("matches--");
                    System.out.println("  matches: " + (matches + 1) + " -> " + matches);
                } else {
                    // Print-only: s1Count[index] != s2Count[index] before the remove and still after it
                    System.out.println("s1Count[index] != s2Count[index] && s1Count[index] - 1 != s2Count[index]");
                    System.out.println("  before the remove: " + pair(leaving, s1Count[index], s2Count[index] + 1));
                    System.out.println("  now: " + pair(leaving, s1Count[index], s2Count[index])
                            + " -> unequal both times -> matches stays " + matches);
                }
                l++;
                System.out.println("l++");
                System.out.println("  l: " + (l - 1) + " -> " + l + ", r = " + r);

                System.out.println("End of this pass: window = s2[l..r] = \"" + s2.substring(l, r + 1)
                        + "\", matches = " + matches);
            }

            // Print-only: explain why the for loop ended
            System.out.println("\nr >= s2.length()");
            System.out.println("  no letters left to slide in");

            // The last window s2[l..n2-1] has not been checked yet (the loop checks at the start
            // of each pass), so check it here.
            System.out.println("return matches == 26");
            System.out.println("  last window \"" + s2.substring(l) + "\": matches = " + matches + " -> "
                    + (matches == 26));
            return matches == 26;
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean checkInclusion(String s1, String s2) {
            if (s1.length() > s2.length()) {
                return false;
            }

            int[] s1Count = new int[26];
            int[] s2Count = new int[26];
            for (int i = 0; i < s1.length(); i++) {
                s1Count[s1.charAt(i) - 'a']++;
                s2Count[s2.charAt(i) - 'a']++;
            }

            int matches = 0;
            for (int i = 0; i < 26; i++) {
                if (s1Count[i] == s2Count[i]) {
                    matches++;
                }
            }

            int l = 0;
            for (int r = s1.length(); r < s2.length(); r++) {
                if (matches == 26) {
                    return true;
                }

                int index = s2.charAt(r) - 'a';
                s2Count[index]++;
                if (s1Count[index] == s2Count[index]) {
                    matches++;
                } else if (s1Count[index] + 1 == s2Count[index]) {
                    matches--;
                }

                index = s2.charAt(l) - 'a';
                s2Count[index]--;
                if (s1Count[index] == s2Count[index]) {
                    matches++;
                } else if (s1Count[index] - 1 == s2Count[index]) {
                    matches--;
                }
                l++;
            }
            return matches == 26;
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def checkInclusion(self, s1: str, s2: str) -> bool:
            if len(s1) > len(s2):
                return False

            s1Count = [0] * 26
            s2Count = [0] * 26
            for i in range(len(s1)):
                s1Count[ord(s1[i]) - ord('a')] += 1
                s2Count[ord(s2[i]) - ord('a')] += 1

            matches = 0
            for i in range(26):
                if s1Count[i] == s2Count[i]:
                    matches += 1

            l = 0
            for r in range(len(s1), len(s2)):
                if matches == 26:
                    return True

                index = ord(s2[r]) - ord('a')
                s2Count[index] += 1
                if s1Count[index] == s2Count[index]:
                    matches += 1
                elif s1Count[index] + 1 == s2Count[index]:
                    matches -= 1

                index = ord(s2[l]) - ord('a')
                s2Count[index] -= 1
                if s1Count[index] == s2Count[index]:
                    matches += 1
                elif s1Count[index] - 1 == s2Count[index]:
                    matches -= 1
                l += 1
            return matches == 26
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // >>> SUGGESTED ORDER: 4, 9 (the rare + 1 / - 1 branches), 1, 2, 3, 10, 11, 12, 6, 5, 7, 8 <<<

        // // Test 1 hits: matches != 26, and for both the entering and the leaving letter all three
        // // cases (s1Count[letter] == s2Count[letter] becomes true, stops being true, or is false
        // // before and after),
        // // then matches == 26 at the start of a pass -> return true (r = 6, window "ab").
        // // Not reached here: s1 longer than s2 (Test 5) and the final return after the loop
        // // (Tests 3, 4, 6 and 7).
        // String test1S1 = "ab";
        // String test1S2 = "ayxxabz";
        // System.out.println("Test 1: " + solution.checkInclusion(test1S1, test1S2));    // true
        // System.out.println("-----------------");

        // String test2S1 = "ab";
        // String test2S2 = "eidbaooo";
        // System.out.println("Test 2: " + solution.checkInclusion(test2S1, test2S2));    // true
        // System.out.println("-----------------");

        // // No window matches: the final return gives false.
        // String test3S1 = "ab";
        // String test3S2 = "eidboaoo";
        // System.out.println("Test 3: " + solution.checkInclusion(test3S1, test3S2));    // false
        // System.out.println("-----------------");

        // // The match is the last window: the loop never checks it, the final return does.
        // String test4S1 = "ab";
        // String test4S2 = "xab";
        // System.out.println("Test 4: " + solution.checkInclusion(test4S1, test4S2));    // true
        // System.out.println("-----------------");

        // // s1 is longer than s2: returns false right away.
        // String test5S1 = "abc";
        // String test5S2 = "ab";
        // System.out.println("Test 5: " + solution.checkInclusion(test5S1, test5S2));    // false
        // System.out.println("-----------------");

        // // Equal lengths: the loop never runs, the final return checks the only window.
        // String test6S1 = "ab";
        // String test6S2 = "ba";
        // System.out.println("Test 6: " + solution.checkInclusion(test6S1, test6S2));    // true
        // System.out.println("-----------------");

        // String test7S1 = "adc";
        // String test7S2 = "dcda";
        // System.out.println("Test 7: " + solution.checkInclusion(test7S1, test7S2));    // true
        // System.out.println("-----------------");

        // String test8S1 = "hello";
        // String test8S2 = "ooolleoooleh";
        // System.out.println("Test 8: " + solution.checkInclusion(test8S1, test8S2));    // false
        // System.out.println("-----------------");

        // // Tests 9-12 focus on the two branches that make matches go DOWN. Each one fires only
        // // when a letter was matching (s1Count[letter] == s2Count[letter]) right before the change:
        // //   s1Count[index] + 1 == s2Count[index]: a letter enters while the window already has
        // //       exactly as many as s1 -> now one too many. Most often a letter NOT in s1
        // //       (s1Count = 0) entering a window that has none of it yet.
        // //   s1Count[index] - 1 == s2Count[index]: a letter of s1 leaves while the window has
        // //       exactly as many as s1 -> now one too few.
        // // In longer inputs these are rare, because most slides move letters that already do not
        // // match (e.g. a third 'o' entering), which takes the else branch instead.
        // // Start with Test 9: it shows both branches in a single step.

        // // Best test to start with: the shortest input that hits BOTH branches, in one step.
        // // Both branches in one step (r = 2): 'c' (not in s1) enters a window with no 'c'
        // // -> s1Count['c'] + 1 == s2Count['c'] (0 + 1 == 1); 'a' leaves while the window has
        // // exactly one 'a', like s1 -> s1Count['a'] - 1 == s2Count['a'] (1 - 1 == 0).
        String test9S1 = "ab";
        String test9S2 = "axc";
        System.out.println("Test 9: " + solution.checkInclusion(test9S1, test9S2));    // false
        System.out.println("-----------------");

        // // + 1 branch with a letter that IS in s1 (r = 2): the window "xa" already has one 'a'
        // // like s1, then a second 'a' enters -> s1Count['a'] + 1 == s2Count['a'] (1 + 1 == 2).
        // String test10S1 = "ab";
        // String test10S2 = "xaa";
        // System.out.println("Test 10: " + solution.checkInclusion(test10S1, test10S2));    // false
        // System.out.println("-----------------");

        // // + 1 branch does not mean failure (r = 2): a second 'a' enters "ac" (1 + 1 == 2), then
        // // the window keeps sliding and "ab" matches at the end.
        // String test11S1 = "ab";
        // String test11S2 = "acab";
        // System.out.println("Test 11: " + solution.checkInclusion(test11S1, test11S2));    // true
        // System.out.println("-----------------");

        // // - 1 branch does not mean failure (r = 2): 'a' leaves "ac" while the window has exactly
        // // one 'a' (1 - 1 == 0), then the window keeps sliding and "ba" matches at the end.
        // String test12S1 = "ab";
        // String test12S2 = "acba";
        // System.out.println("Test 12: " + solution.checkInclusion(test12S1, test12S2));    // true
        // System.out.println("-----------------");
    }
}
