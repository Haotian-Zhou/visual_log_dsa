from typing import List


class Solution:
    def generateParenthesis(self, n: int) -> List[str]:
        # Classic algorithm: Backtracking.
        #
        # The idea is to build the parentheses string one character at a time.
        # At every step, we have two possible choices:
        # 1. Add "(" if we still have opening parentheses available.
        # 2. Add ")" if there are more "(" than ")" already used.
        #
        # This guarantees that we never create an invalid parentheses sequence.
        # When openN == closedN == n, we have used all parentheses and found
        # one complete valid answer.

        # stack stores the parentheses of the string we are currently building.
        stack = []

        # res stores all complete valid parentheses strings.
        res = []

        def backtrack(openN, closedN):
            # Visualization: show the current state every time we enter
            # a backtracking call.
            print(
                f"backtrack(openN={openN}, closedN={closedN}) "
                f"stack={''.join(stack) if stack else '∅'}"
            )

            # If we have used n opening parentheses and n closing parentheses,
            # the current string is complete and valid.
            if openN == closedN == n:
                current = "".join(stack)
                res.append(current)
                print('   openN == closedN == n')
                print(f"  ✓ Valid complete result: {current}")
                print(f"  results = {res}")
                return

            # We can only add an opening parenthesis if we have not used
            # all n opening parentheses yet.
            if openN < n:
                print(f"  → Add '(' because openN ({openN}) < n ({n})")

                stack.append("(")
                print(f"    stack after append: {''.join(stack)}")

                # Recursively continue building the string.
                backtrack(openN + 1, closedN)

                # BACKTRACK:
                # Remove the "(" that we just added so that we can try
                # another possibility from the previous state.
                stack.pop()
                print(
                    f"    ← Backtrack: remove '(' -> "
                    f"{''.join(stack) if stack else '∅'} - openN={openN}, closedN={closedN}"
                )
            else:
                print(f"  → Cannot add '(' because openN ({openN}) >= n ({n})")

            # We can only add a closing parenthesis if there are currently
            # more opening parentheses than closing parentheses.
            #
            # Why?
            # If closedN == openN, adding ")" would make the string invalid.
            if closedN < openN:
                print(
                    f"  → Add ')' because closedN ({closedN}) < "
                    f"openN ({openN})"
                )

                stack.append(")")
                print(f"    stack after append: {''.join(stack)}")

                # Recursively continue building the string.
                backtrack(openN, closedN + 1)

                # BACKTRACK:
                # Remove the ")" so we can return to the previous state
                # and continue exploring other possibilities.
                stack.pop()
                print(
                    f"    ← Backtrack: remove ')' -> "
                    f"{''.join(stack) if stack else '∅'} - openN={openN}, closedN={closedN}"
                )
            else:
                print(f"  → Cannot add ')' because closedN ({closedN}) >= openN ({openN})")
            print(f"            exit backtrack(openN={openN}, closedN={closedN}) - stack={''.join(stack) if stack else '∅'}")

        # Start with zero opening and zero closing parentheses.
        backtrack(0, 0)

        return res


"""
// Java Solution
class Solution {
    private List<String> res = new ArrayList<>();
    private List<Character> stack = new ArrayList<>();
    private int n;

    public List<String> generateParenthesis(int n) {
        this.n = n;
        backtrack(0, 0);
        return res;
    }

    private void backtrack(int openN, int closedN) {
        if (openN == closedN && closedN == n) {
            StringBuilder current = new StringBuilder();

            for (char c : stack) {
                current.append(c);
            }

            res.add(current.toString());
            return;
        }

        if (openN < n) {
            stack.add('(');
            backtrack(openN + 1, closedN);
            stack.remove(stack.size() - 1);
        }

        if (closedN < openN) {
            stack.add(')');
            backtrack(openN, closedN + 1);
            stack.remove(stack.size() - 1);
        }
    }
}
"""


if __name__ == "__main__":
    solution = Solution()

    # print("Test 1: n = 1")
    # result1 = solution.generateParenthesis(1)
    # print(f"Final result: {result1}")    # ["()"]
    # print("-----------------")

    # print("Test 2: n = 2")
    # result2 = solution.generateParenthesis(2)
    # print(f"Final result: {result2}")    # ["(())", "()()"]
    # print("-----------------")

    print("Test 3: n = 3")
    result3 = solution.generateParenthesis(3)
    print(f"Final result: {result3}")    # ["((()))", "(()())", "(())()", "()(())", "()()()"]
    print("-----------------")

    # print("Test 4: n = 4")
    # result4 = solution.generateParenthesis(4)
    # print(f"Final result: {result4}")
    # # [
    # #     "(((())))",
    # #     "((()()))",
    # #     "((())())",
    # #     "((()))()",
    # #     "(()(()))",
    # #     "(()()())",
    # #     "(()())()",
    # #     "(())(())",
    # #     "(())()()",
    # #     "()((()))",
    # #     "()(()())",
    # #     "()(())()",
    # #     "()()(())",
    # #     "()()()()"
    # # ]