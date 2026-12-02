# Print-only helper: shows each character with its index, e.g. [0]=x  [1]=b  [2]=b,
# so the start i and the end j of the window can be read off directly.
# It does NOT take part in the solution logic; it only builds text to print.
# (Same idea as the list indexed_view, but for a string.)
def indexed_view(s: str) -> str:
    parts = []
    for k, ch in enumerate(s):
        parts.append(f"[{k}]={ch}")
    return "  ".join(parts)


class Solution:
    # LeetCode 567. Permutation in String
    # Return True if some permutation (rearrangement) of s1 appears as a substring of s2.
    #
    # Approach: Brute force over every start index + Hash Map counting, with an early break.
    # Main idea: count the letters of s1 in count1. Then try every start i in s2 and grow
    # a window s2[i..j] to the right, counting its letters in count2 (a fresh dict per start).
    #  - If a letter now appears more often than in s1, no window starting at i can work
    #    (growing it further only adds letters), so break and try the next start.
    #  - cur counts how many distinct letters have reached exactly their count in s1.
    #    When cur == need (the number of distinct letters in s1), every letter matches,
    #    so s2[i..j] is a permutation of s1.
    # Why it works: no letter is ever over its s1 count, so when every letter has reached
    # its count, the window holds exactly the letters of s1, the same number of times each.
    # This is not a sliding window: each start i rebuilds count2 from scratch.
    # (sliding_window_python/lc_567_permutation_in_string.py is the sliding-window version, which reuses the counts.)
    # Time: O(n2 * n1): for each of the n2 starts, the inner loop runs at most n1 + 1 steps,
    # because a window cannot hold more than n1 letters without one going over its count.
    # Space: O(k), where k is the number of distinct letters (at most 26 lowercase letters).
    def checkInclusion(self, s1: str, s2: str) -> bool:
        # Print-only: index-labelled view so i and j can be read off directly
        s2_with_index = indexed_view(s2)
        print(f"Input: s1 = '{s1}', s2 = '{s2}'")
        print(f"s2 with index: {s2_with_index}")

        # Count how many times each letter appears in s1.
        count1 = {}
        for c in s1:
            count1[c] = count1.get(c, 0) + 1
        print("count1[c] = count1.get(c, 0) + 1  (for each c in s1)")
        print(f"  count1 (letter counts of s1): {count1}")

        # need = how many distinct letters s1 has.
        # A window matches once every one of these letters has reached its count.
        need = len(count1)
        print("need = len(count1)")
        print(f"  {need} distinct letter(s) must reach their count")

        # Try every start index i in s2.
        for i in range(len(s2)):
            print(f"\n=== i = {i} (window starts at s2[i] = '{s2[i]}') ===")
            print(f"s2 with index: {s2_with_index}")

            # A fresh count for the window that starts at i.
            count2 = {}
            # cur = how many distinct letters of s1 have reached exactly their count so far.
            cur = 0
            print("count2 = {}, cur = 0")
            print(f"  new empty window at i = {i}, no letters complete yet")

            # Print-only: remembers whether the inner loop stopped with break
            stopped_early = False

            # Grow the window s2[i..j] one letter at a time.
            for j in range(i, len(s2)):
                c = s2[j]
                print(f"--- j = {j} (c = s2[j] = '{c}'), window = s2[i:j + 1] = '{s2[i:j + 1]}' ---")

                count2[c] = count2.get(c, 0) + 1
                print("count2[c] = count2.get(c, 0) + 1")
                print(f"  '{c}' count in window: {count2[c] - 1} -> {count2[c]}, count2: {count2}")

                # Too many copies of c (or c is not in s1 at all, so its s1 count is 0):
                # every longer window from this start also has too many, so stop.
                print("count1.get(c, 0) < count2[c] ?")
                print(f"  '{c}': s1 has {count1.get(c, 0)}, window has {count2[c]}")
                if count1.get(c, 0) < count2[c]:
                    print("count1.get(c, 0) < count2[c]")
                    if count1.get(c, 0) == 0:
                        # Print-only: c never appears in s1
                        print(f"  '{c}' is not in s1 -> no window starting at i = {i} can match")
                    else:
                        # Print-only: c appears in s1, but fewer times
                        print(f"  too many '{c}' ({count2[c]} > {count1.get(c, 0)}) "
                              f"-> no window starting at i = {i} can match")
                    stopped_early = True
                    print("break")
                    break
                else:
                    # Print-only: explain why we keep going
                    print("count1.get(c, 0) >= count2[c]")
                    print(f"  '{c}' is not over its count -> keep checking")

                # c just reached exactly its count in s1: one more letter is complete.
                if count1.get(c, 0) == count2[c]:
                    cur += 1
                    print("count1.get(c, 0) == count2[c]")
                    print(f"  '{c}' reached its s1 count ({count2[c]})")
                    print("cur += 1")
                    print(f"  cur: {cur - 1} -> {cur}, need = {need}")
                else:
                    # Print-only: c is still below its count in s1
                    print("count1.get(c, 0) != count2[c]")
                    print(f"  '{c}' has {count2[c]} of {count1.get(c, 0)} -> not complete yet, cur stays {cur}")

                # Every distinct letter of s1 is complete: the window is a permutation of s1.
                if cur == need:
                    print("cur == need")
                    print(f"  all {need} letter(s) match -> '{s2[i:j + 1]}' (indexes {i}..{j}) "
                          f"is a permutation of '{s1}'")
                    print("return True")
                    return True
                else:
                    # Print-only: some letters are still incomplete
                    print("cur != need")
                    print(f"  {cur} of {need} letter(s) complete -> grow the window")

            # Print-only: explain why the inner loop ended when it did not break
            if not stopped_early:
                print("j reached the end of s2")
                print("  reached the end of s2 without a match -> try the next start")

        # Print-only: explain why the outer loop ended
        print("\ni reached the end of s2")
        print("  every start index was tried and none matched")
        print("return False")
        return False


"""
// Java Solution
public class Solution {
    public boolean checkInclusion(String s1, String s2) {
        Map<Character, Integer> count1 = new HashMap<>();
        for (char c : s1.toCharArray()) {
            count1.put(c, count1.getOrDefault(c, 0) + 1);
        }

        int need = count1.size();
        for (int i = 0; i < s2.length(); i++) {
            Map<Character, Integer> count2 = new HashMap<>();
            int cur = 0;
            for (int j = i; j < s2.length(); j++) {
                char c = s2.charAt(j);
                count2.put(c, count2.getOrDefault(c, 0) + 1);

                if (count1.getOrDefault(c, 0) < count2.get(c)) {
                    break;
                }

                if (count1.getOrDefault(c, 0).equals(count2.get(c))) {
                    cur++;
                }

                if (cur == need) {
                    return true;
                }
            }
        }
        return false;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    # Test 1 hits: c not in s1 -> break (i = 0), too many of a letter in s1 -> break (i = 1),
    # a letter reaching its count (cur += 1), a letter still below its count, cur != need,
    # and cur == need -> return True (i = 2, window "baa").
    # Not reached here: the inner loop running off the end of s2 (Test 4) and the outer
    # loop ending with no match (Test 3).
    s1_1 = "aab"
    s2_1 = "xbbaab"
    print(f"Test 1: {solution.checkInclusion(s1_1, s2_1)}")    # True
    print("-----------------")

    # s1_2 = "ab"
    # s2_2 = "eidbaooo"
    # print(f"Test 2: {solution.checkInclusion(s1_2, s2_2)}")    # True
    # print("-----------------")

    # # No window matches: the outer loop ends and returns False.
    # s1_3 = "ab"
    # s2_3 = "eidboaoo"
    # print(f"Test 3: {solution.checkInclusion(s1_3, s2_3)}")    # False
    # print("-----------------")

    # # s1 is longer than s2: the inner loop runs off the end of s2 without a match.
    # s1_4 = "abc"
    # s2_4 = "ab"
    # print(f"Test 4: {solution.checkInclusion(s1_4, s2_4)}")    # False
    # print("-----------------")

    # s1_5 = "adc"
    # s2_5 = "dcda"
    # print(f"Test 5: {solution.checkInclusion(s1_5, s2_5)}")    # True
    # print("-----------------")

    # s1_6 = "hello"
    # s2_6 = "ooolleoooleh"
    # print(f"Test 6: {solution.checkInclusion(s1_6, s2_6)}")    # False
    # print("-----------------")

    # # A count of 128 (the Java version needs .equals here, see the Java file).
    # s1_7 = "a" * 128
    # s2_7 = "a" * 128
    # print(f"Test 7: {solution.checkInclusion(s1_7, s2_7)}")    # True
    # print("-----------------")
