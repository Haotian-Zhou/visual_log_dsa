from typing import List


class Solution:
    def partition(self, s: str) -> List[List[str]]:
        # Classic pattern: Backtracking + DFS (Depth-First Search).
        #
        # The idea is to build one possible partition from left to right.
        # At position i, we try every substring s[i:j+1].
        # If that substring is a palindrome, we temporarily add it to `part`
        # and recursively continue from j + 1.
        #
        # When we reach the end of the string, `part` contains one complete
        # valid palindrome partition, so we add a copy of it to `res`.
        #
        # Backtracking means:
        #   1. Choose a palindrome substring.
        #   2. Explore everything after that choice.
        #   3. Remove the choice with pop() so we can try another choice.

        res = []   # Stores all valid palindrome partitions.
        part = []  # Stores the current partition being built.

        print(f"s = {s}")

        def dfs(i):
            # `i` represents the starting index of the next substring
            # that we need to choose.
            print(f"\nDFS(i={i})  current partition = {part}")

            # Base case:
            # If i has reached the end of the string, we have successfully
            # partitioned the entire string.
            if i >= len(s):
                print(f"  Reached end -> save partition: {part}")
                res.append(part.copy())
                return

            # Try every possible ending index j starting from i.
            #
            # For example, if i = 1:
            #   j = 1 -> s[1:2]
            #   j = 2 -> s[1:3]
            #   j = 3 -> s[1:4]
            #   ...
            for j in range(i, len(s)):
                candidate = s[i:j + 1]

                print(
                    f"  Try i={i} j={j} s[{i}:{j + 1}] = '{candidate}' "
                    f"with current part = {part}"
                )

                # We can only use this substring if it is a palindrome.
                if self.isPali(s, i, j):
                    print(f"    '{candidate}' is a palindrome -> choose it")

                    # CHOOSE:
                    # Add this palindrome to the current partition.
                    part.append(candidate)
                    print(f"    After append: part = {part}")

                    # EXPLORE:
                    # Continue building the partition starting immediately
                    # after the substring we just selected.
                    dfs(j + 1)

                    # UN-CHOOSE / BACKTRACK:
                    # Remove the substring we just selected so that the
                    # current DFS level can try the next possible substring.
                    removed = part.pop()
                    print(
                        f"    Backtrack i = {i} ; j = {j}: remove '{removed}' "
                        f"-> with current part = {part}"
                    )
                else:
                    print(
                        f"    '{candidate}' is NOT a palindrome -> skip"
                    )

        # Start DFS from index 0, the beginning of the string.
        dfs(0)

        return res

    def isPali(self, s, l, r):
        # Two pointers check whether s[l:r+1] is a palindrome.
        # This helper is unchanged from the original solution.
        while l < r:
            if s[l] != s[r]:
                return False
            l, r = l + 1, r - 1
        return True


"""
// Java Solution
class Solution {
    public List<List<String>> partition(String s) {
        List<List<String>> res = new ArrayList<>();
        List<String> part = new ArrayList<>();

        dfs(0, s, res, part);

        return res;
    }

    private void dfs(int i, String s, List<List<String>> res, List<String> part) {
        if (i >= s.length()) {
            res.add(new ArrayList<>(part));
            return;
        }

        for (int j = i; j < s.length(); j++) {
            if (isPali(s, i, j)) {
                part.add(s.substring(i, j + 1));
                dfs(j + 1, s, res, part);
                part.remove(part.size() - 1);
            }
        }
    }

    private boolean isPali(String s, int l, int r) {
        while (l < r) {
            if (s.charAt(l) != s.charAt(r)) {
                return false;
            }
            l = l + 1;
            r = r - 1;
        }
        return true;
    }
}
"""

if __name__ == "__main__":
    solution = Solution()

    s1 = "aab"
    print("Test 1:", solution.partition(s1))
    # Expected: [['a', 'a', 'b'], ['aa', 'b']]
    print("-----------------")

    # s2 = "a"
    # print("Test 2:", solution.partition(s2))
    # # Expected: [['a']]
    # print("-----------------")

    # s3 = "aba"
    # print("Test 3:", solution.partition(s3))
    # # Expected: [['a', 'b', 'a'], ['aba']]
    # print("-----------------")

    # s4 = "aabb"
    # print("Test 4:", solution.partition(s4))
    # # Expected: [['a', 'a', 'b', 'b'], ['a', 'a', 'bb'], ['aa', 'b', 'b'], ['aa', 'bb']]
    # print("-----------------")