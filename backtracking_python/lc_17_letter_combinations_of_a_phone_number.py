from typing import List


class Solution:
    def letterCombinations(self, digits: str) -> List[str]:
        # Classic algorithm: Backtracking (Depth-First Search).
        # Build each possible letter combination one character at a time.
        # When a combination has the same length as digits, save it.
        # Then return to the previous decision and try another letter.

        res = []  # Stores all valid letter combinations.

        # Maps each phone digit to its corresponding letters.
        digitToChar = {
            "2": "abc",
            "3": "def",
            "4": "ghi",
            "5": "jkl",
            "6": "mno",
            "7": "pqrs",
            "8": "tuv",
            "9": "wxyz"
        }

        # Backtracking function:
        # i is the current digit index.
        # curStr is the combination built so far.
        def backtrack(i, curStr):
            print(f"  Enter backtrack(i={i}, curStr='{curStr}')")

            # Base case: every digit has been processed.
            # The current combination is complete, so save it.
            if len(curStr) == len(digits):
                res.append(curStr)
                print(f"    Complete combination: '{curStr}'")
                print(f"    Results so far: {res}")
                return

            # Get all letters corresponding to the current digit.
            # Try each letter as the next character in the combination.
            for c in digitToChar[digits[i]]:
                print(
                    f"  for loop Digit '{digits[i]}' at index {i}: "
                    f"      try letter '{c}'"
                )

                # Move to the next digit and append the chosen letter.
                backtrack(i + 1, curStr + c)

                # When the recursive call returns, the previous choice
                # is effectively undone because strings are immutable.
                # We can now try the next letter.

            print(f"  Exit backtrack(i={i}, curStr='{curStr}')")

        # Only start backtracking if digits is not empty.
        # This also ensures an empty input returns [] rather than [""].
        if digits:
            print(f"Starting backtracking for digits='{digits}'")
            backtrack(0, "")
        else:
            print("Input digits are empty; no combinations to generate.")

        print(f"Final result: {res}")
        return res


"""
// Java Solution
class Solution {
    public List<String> letterCombinations(String digits) {
        List<String> res = new ArrayList<>();
        Map<String, String> digitToChar = new HashMap<>();
        digitToChar.put("2", "abc");
        digitToChar.put("3", "def");
        digitToChar.put("4", "ghi");
        digitToChar.put("5", "jkl");
        digitToChar.put("6", "mno");
        digitToChar.put("7", "pqrs");
        digitToChar.put("8", "tuv");
        digitToChar.put("9", "wxyz");

        class Backtracking {
            void backtrack(int i, String curStr) {
                if (curStr.length() == digits.length()) {
                    res.add(curStr);
                    return;
                }
                for (char c : digitToChar.get(digits.substring(i, i + 1)).toCharArray()) {
                    backtrack(i + 1, curStr + c);
                }
            }
        }

        if (!digits.isEmpty()) {
            new Backtracking().backtrack(0, "");
        }
        return res;
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    digits1 = "23"
    print("Test 1: digits =", digits1)
    print("Output:", solution.letterCombinations(digits1))
    # Expected: ["ad", "ae", "af", "bd", "be", "bf", "cd", "ce", "cf"]
    print("-----------------")

    # digits2 = ""
    # print("Test 2: digits =", repr(digits2))
    # print("Output:", solution.letterCombinations(digits2))
    # # Expected: []
    # print("-----------------")

    # digits3 = "2"
    # print("Test 3: digits =", digits3)
    # print("Output:", solution.letterCombinations(digits3))
    # # Expected: ["a", "b", "c"]
    # print("-----------------")

    # digits4 = "79"
    # print("Test 4: digits =", digits4)
    # print("Output:", solution.letterCombinations(digits4))
    # # Expected: 16 combinations, from "pw" through "sz"
    # print("-----------------")