// Run: java Lc49_GroupAnagrams_2.java

import java.util.*;

public class Lc49_GroupAnagrams_2 {

    // Print-only helper: shows only the letters whose count is not 0, e.g. {a: 1, e: 1, t: 1},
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

    // Print-only helper: shows the whole map, one "key -> group" line per entry, e.g.
    //   "[1, 0, 0, 0, 1, ...]" -> [eat, tea]   (letters {a: 1, e: 1, t: 1})
    // The letters are rebuilt from the key text only to make the 26-number key readable.
    // It does NOT take part in the solution logic; it only reads the map and prints it.
    private static void printMap(Map<String, List<String>> res) {
        System.out.println("  res (key -> group), " + res.size() + " key(s):");
        for (Map.Entry<String, List<String>> entry : res.entrySet()) {
            String key = entry.getKey();
            // Turn "[1, 0, 0, ...]" back into 26 numbers: drop the brackets, split on ", "
            String[] parts = key.substring(1, key.length() - 1).split(", ");
            int[] count = new int[26];
            for (int j = 0; j < 26; j++) {
                count[j] = Integer.parseInt(parts[j]);
            }
            System.out.println("    \"" + key + "\" -> " + entry.getValue()
                    + "   (letters " + nonzeroCounts(count) + ")");
        }
    }

    // LeetCode 49. Group Anagrams
    // Group the strings of strs so that words made of the same letters (anagrams) are together.
    static class Solution {

        // Classic pattern: Hashing / Hash Map grouping with a letter-count key.
        // Main idea: two words are anagrams exactly when every letter appears the same number of
        // times in both. So count the 26 letters of each word, turn that count into a key, and put
        // the word into the group (list) stored under that key. Anagrams get the same key.
        // Why a count and not just the letters: "ab" and "aab" use the same letters, but
        // count['a'] is 1 vs 2, so their keys differ and they land in different groups.
        //
        // Cost, with n = number of words in strs and k = length of the longest word:
        // Time: O(n * (k + 26)), usually written O(n * k). For EACH of the n words we do:
        //   1. count its letters: one step per letter    -> up to k steps
        //   2. build the key from the 26 counts          -> 26 steps
        //   so about k + 26 steps per word, times n words. 26 never changes with the input,
        //   so it is often dropped: O(n * k).
        //   Example: 1,000 words of 10 letters -> about 1,000 * (10 + 26) = 36,000 steps.
        // Not in this file: another common solution uses each word's sorted letters as the key
        //   ("eat" -> "aet"). Sorting a word takes about k * log2(k) steps (O(k log k);
        //   log2(100) is about 7), so that solution is O(n * k log k), slower than counting.
        // Space: O(n * k): every word is stored once in a group, plus one key per group.
        public List<List<String>> groupAnagrams(String[] strs) {
            System.out.println("Input: strs = " + Arrays.toString(strs));

            // res maps a letter-count key to the list of words with that count.
            // Python: res = defaultdict(list)
            // Java note: Java has no defaultdict, so a new key's empty list is created by hand
            // below (if (!res.containsKey(key)) ...).
            Map<String, List<String>> res = new HashMap<>();
            System.out.println("Map<String, List<String>> res = new HashMap<>()");
            System.out.println("  no groups yet -> groups: " + res.values());

            // Process each word one by one.
            for (String s : strs) {
                System.out.println("\n=== s = \"" + s + "\" ===");
                System.out.println("  groups so far: " + res.values());

                // count[j] = how many times letter j ('a' + j) appears in s.
                // Java note: a new int array starts with every slot set to 0, like [0] * 26.
                int[] count = new int[26];
                System.out.println("int[] count = new int[26]");
                System.out.println("  26 slots, one per lowercase letter, all 0 -> count: " + nonzeroCounts(count));

                // Count the letters of s.
                // Java note: toCharArray() copies the String into a char[] so for-each can loop
                // over it; c - 'a' is the letter's index ('a' -> 0, ..., 'z' -> 25).
                for (char c : s.toCharArray()) {
                    System.out.println("--- c = '" + c + "' ---");
                    count[c - 'a']++;
                    System.out.println("count[c - 'a']++");
                    System.out.println("  count['" + c + "'] (in \"" + s + "\"): " + (count[c - 'a'] - 1) + " -> "
                            + count[c - 'a'] + ", count: " + nonzeroCounts(count));
                }

                // Print-only: explain why the inner for loop ended
                System.out.println("c reached the end of \"" + s + "\"");
                System.out.println("  every letter of \"" + s + "\" is counted -> count: " + nonzeroCounts(count));

                // Turn the count into a key. Anagrams have equal counts, so they get equal keys.
                // Python: res[tuple(count)]  (the tuple is the key)
                // Java note: a String key like "[1, 0, 0, ...]" replaces Python's tuple; never use the
                // int[] itself as a key, because arrays compare by reference, not by content.
                String key = Arrays.toString(count);
                System.out.println("String key = Arrays.toString(count)");
                System.out.println("  key = \"" + key + "\"");
                System.out.println("  (the letters " + nonzeroCounts(count) + " of \"" + s + "\")");

                // A key seen for the first time needs an empty group before s can be added.
                // Python: res[tuple(count)].append(s)  (defaultdict creates the empty list itself)
                // Java note: same as res.putIfAbsent(key, new ArrayList<>()), or
                // res.computeIfAbsent(key, k -> new ArrayList<>()).add(s) in one line.
                if (!res.containsKey(key)) {
                    System.out.println("!res.containsKey(key)");
                    System.out.println("  no earlier word has the letters " + nonzeroCounts(count)
                            + " -> start a new empty group");
                    res.put(key, new ArrayList<>());
                    System.out.println("res.put(key, new ArrayList<>())");
                    System.out.println("  new group for this key: " + res.get(key));
                } else {
                    // Print-only: an earlier word already has this exact letter count
                    System.out.println("res.containsKey(key)");
                    System.out.println("  an earlier word has the same letters " + nonzeroCounts(count)
                            + " -> \"" + s + "\" will join the group " + res.get(key));
                }

                res.get(key).add(s);
                System.out.println("res.get(key).add(s)");
                System.out.println("  added \"" + s + "\" -> group: " + res.get(key));

                System.out.println("End of this pass:");
                printMap(res);
            }

            // Print-only: explain why the outer for loop ended
            System.out.println("\ns reached the end of strs");
            System.out.println("  all " + strs.length + " word(s) are grouped");

            // Return only the groups (the lists), not the count keys.
            // Python: return list(res.values())
            // Java note: values() is a view of the map, not a List, so it is copied into a new
            // ArrayList. A HashMap does not keep insertion order (a Python dict does), so the
            // groups may come out in a different order than in Python; LeetCode accepts any order.
            System.out.println("return new ArrayList<>(res.values())");
            System.out.println("  " + res.size() + " group(s): " + res.values());
            return new ArrayList<>(res.values());
        }
    }

    /*
    # Python Solution
    class Solution:
        def groupAnagrams(self, strs: List[str]) -> List[List[str]]:
            res = defaultdict(list)
            for s in strs:
                count = [0] * 26
                for c in s:
                    count[ord(c) - ord('a')] += 1
                res[tuple(count)].append(s)
            return list(res.values())
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // >>> SUGGESTED ORDER: 1, 4 (same letters, different counts -> different groups), 2, 5, 3, 6 <<<

        // Test 1 hits: a new key (s = "eat"), a key seen before (s = "tea" joins "eat"),
        // and a new key again (s = "tan"), with the inner loop running over every letter.
        // Not reached here: a word with no letters, so the inner loop never runs (Test 3).
        String[] strs1 = {"eat", "tea", "tan"};
        System.out.println("Test 1: " + solution.groupAnagrams(strs1));    // [[eat, tea], [tan]]
        System.out.println("-----------------");

        // // HashMap order: [bat] comes before [tan, nat] here, unlike the Python version.
        // String[] strs2 = {"eat", "tea", "tan", "ate", "nat", "bat"};
        // System.out.println("Test 2: " + solution.groupAnagrams(strs2));    // [[eat, tea, ate], [bat], [tan, nat]]
        // System.out.println("-----------------");

        // // A word with no letters: the inner loop never runs, so the key is 26 zeros.
        // String[] strs3 = {""};
        // System.out.println("Test 3: " + solution.groupAnagrams(strs3));    // [[]]  (one group holding the empty string "")
        // System.out.println("-----------------");

        // // Best test to start with for the key idea: "ab" and "aab" use the same letters but
        // // count['a'] differs (1 vs 2), so they get different keys; "ba" joins "ab".
        // String[] strs4 = {"ab", "aab", "ba"};
        // System.out.println("Test 4: " + solution.groupAnagrams(strs4));    // [[ab, ba], [aab]]
        // System.out.println("-----------------");

        // // The same word twice: both copies go into the same group.
        // String[] strs5 = {"a", "a"};
        // System.out.println("Test 5: " + solution.groupAnagrams(strs5));    // [[a, a]]
        // System.out.println("-----------------");

        // String[] strs6 = {"a"};
        // System.out.println("Test 6: " + solution.groupAnagrams(strs6));    // [[a]]
        // System.out.println("-----------------");
    }
}
