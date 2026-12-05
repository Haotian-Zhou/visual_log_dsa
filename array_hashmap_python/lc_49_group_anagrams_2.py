from collections import defaultdict
from typing import List


# Print-only helper: shows only the letters whose count is not 0, e.g. {a: 1, e: 1, t: 1},
# because printing all 26 slots of a count list would be hard to read.
# It does NOT take part in the solution logic; it only builds text to print.
def nonzero_counts(count: List[int]) -> str:
    parts = []
    for j in range(26):
        if count[j] != 0:
            parts.append(f"{chr(ord('a') + j)}: {count[j]}")
    return "{" + ", ".join(parts) + "}"


class Solution:
    # LeetCode 49. Group Anagrams
    # Group the strings of strs so that words made of the same letters (anagrams) are together.
    #
    # Classic pattern: Hashing / Hash Map grouping with a letter-count key.
    # Main idea: two words are anagrams exactly when every letter appears the same number of
    # times in both. So count the 26 letters of each word, turn that count into a key, and put
    # the word into the group (list) stored under that key. Anagrams get the same key.
    # Why a count and not just the letters: "ab" and "aab" use the same letters, but
    # count['a'] is 1 vs 2, so their keys differ and they land in different groups.
    #
    # Cost, with n = number of words in strs and k = length of the longest word:
    # Time: O(n * (k + 26)), usually written O(n * k). For EACH of the n words we do:
    #   1. count its letters: one step per letter    -> up to k steps
    #   2. build the key tuple(count) from 26 counts -> 26 steps
    #   so about k + 26 steps per word, times n words. 26 never changes with the input,
    #   so it is often dropped: O(n * k).
    #   Example: 1,000 words of 10 letters -> about 1,000 * (10 + 26) = 36,000 steps.
    # Not in this file: another common solution uses each word's sorted letters as the key
    #   ("eat" -> "aet"). Sorting a word takes about k * log2(k) steps (O(k log k);
    #   log2(100) is about 7), so that solution is O(n * k log k), slower than counting.
    # Space: O(n * k): every word is stored once in a group, plus one 26-number key per group.
    def groupAnagrams(self, strs: List[str]) -> List[List[str]]:
        print(f"Input: strs = {strs}")

        # res maps a letter-count key to the list of words with that count.
        # defaultdict(list) creates an empty list the first time a new key is used,
        # so res[key].append(s) works even for a key that is not in res yet.
        res = defaultdict(list)
        print("res = defaultdict(list)")
        print("  no groups yet -> groups: []")

        # Process each word one by one.
        for s in strs:
            print(f"\n=== s = '{s}' ===")
            print(f"  groups so far: {list(res.values())}")

            # count[j] = how many times letter j ('a' + j) appears in s.
            # Index j = ord(letter) - ord('a') maps 'a' -> 0, 'b' -> 1, ..., 'z' -> 25.
            count = [0] * 26
            print("count = [0] * 26")
            print(f"  26 slots, one per lowercase letter, all 0 -> count: {nonzero_counts(count)}")

            # Count the letters of s.
            for c in s:
                print(f"--- c = '{c}' ---")
                count[ord(c) - ord('a')] += 1
                print("count[ord(c) - ord('a')] += 1")
                print(f"  count['{c}'] (in '{s}'): {count[ord(c) - ord('a')] - 1} -> "
                      f"{count[ord(c) - ord('a')]}, count: {nonzero_counts(count)}")

            # Print-only: explain why the inner for loop ended
            print(f"c reached the end of '{s}'")
            print(f"  every letter of '{s}' is counted -> count: {nonzero_counts(count)}")

            # Lists cannot be dictionary keys (they can change), so tuple(count) turns the
            # count into a tuple, which can be a key. Anagrams have equal tuples.
            # If the key is new, defaultdict first creates an empty list for it.
            res[tuple(count)].append(s)
            print("res[tuple(count)].append(s)")
            print(f"  key tuple(count) = {tuple(count)}")
            print(f"  (the letters {nonzero_counts(count)} of '{s}')")
            # Print-only: a group of size 1 means this key was just created by defaultdict
            if len(res[tuple(count)]) == 1:
                print(f"  new key -> defaultdict created an empty list, then '{s}' was appended "
                      f"-> group: {res[tuple(count)]}")
            else:
                print(f"  key seen before -> '{s}' joins the existing group -> group: {res[tuple(count)]}")

            print(f"End of this pass: groups: {list(res.values())}")

        # Print-only: explain why the outer for loop ended
        print("\ns reached the end of strs")
        print(f"  all {len(strs)} word(s) are grouped")

        # Return only the groups (the lists), not the count keys.
        # list(...) turns the dict's values view into a real list.
        # Groups come out in the order their keys were first added (dicts keep insertion order).
        print("return list(res.values())")
        print(f"  {len(res)} group(s): {list(res.values())}")
        return list(res.values())


"""
// Java Solution
class Solution {
    public List<List<String>> groupAnagrams(String[] strs) {
        Map<String, List<String>> res = new HashMap<>();
        for (String s : strs) {
            int[] count = new int[26];
            for (char c : s.toCharArray()) {
                count[c - 'a']++;
            }
            String key = Arrays.toString(count);
            if (!res.containsKey(key)) {
                res.put(key, new ArrayList<>());
            }
            res.get(key).add(s);
        }
        return new ArrayList<>(res.values());
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # >>> SUGGESTED ORDER: 1, 4 (same letters, different counts -> different groups), 2, 5, 3, 6 <<<

    # Test 1 hits: a new key (s = 'eat'), a key seen before (s = 'tea' joins 'eat'),
    # and a new key again (s = 'tan'), with the inner loop running over every letter.
    # Not reached here: a word with no letters, so the inner loop never runs (Test 3).
    strs1 = ["eat", "tea", "tan"]
    print(f"Test 1: {solution.groupAnagrams(strs1)}")    # [['eat', 'tea'], ['tan']]
    print("-----------------")

    # strs2 = ["eat", "tea", "tan", "ate", "nat", "bat"]
    # print(f"Test 2: {solution.groupAnagrams(strs2)}")    # [['eat', 'tea', 'ate'], ['tan', 'nat'], ['bat']]
    # print("-----------------")

    # # A word with no letters: the inner loop never runs, so the key is 26 zeros.
    # strs3 = [""]
    # print(f"Test 3: {solution.groupAnagrams(strs3)}")    # [['']]
    # print("-----------------")

    # # Best test to start with for the key idea: "ab" and "aab" use the same letters but
    # # count['a'] differs (1 vs 2), so they get different keys; "ba" joins "ab".
    # strs4 = ["ab", "aab", "ba"]
    # print(f"Test 4: {solution.groupAnagrams(strs4)}")    # [['ab', 'ba'], ['aab']]
    # print("-----------------")

    # # The same word twice: both copies go into the same group.
    # strs5 = ["a", "a"]
    # print(f"Test 5: {solution.groupAnagrams(strs5)}")    # [['a', 'a']]
    # print("-----------------")

    # strs6 = ["a"]
    # print(f"Test 6: {solution.groupAnagrams(strs6)}")    # [['a']]
    # print("-----------------")
