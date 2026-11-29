// Run: java Lc150_EvaluateReversePolishNotation.java

import java.util.*;

public class Lc150_EvaluateReversePolishNotation {

    // LeetCode 150. Evaluate Reverse Polish Notation
    // Evaluate an arithmetic expression written in Reverse Polish Notation
    // (operators come after their two operands, e.g. ["2", "1", "+"] means 2 + 1).
    static class Solution {

        // Classic pattern: Stack-based expression evaluation (Reverse Polish Notation).
        // 1) Number -> push it; it waits until an operator needs it.
        // 2) Operator -> it works on the two most recent numbers, which are the top two
        //    values of the stack. Pop them, apply the operator, push the result back.
        // 3) At the end, the single value left on the stack is the answer.
        // Why a stack fits: in RPN an operator always applies to the latest two results,
        // and a stack always gives back the most recently added items first.
        // Order matters for - and /: the first pop is the RIGHT operand (val1) and the
        // second pop is the LEFT operand (val2), so the code computes val2 - val1 and val2 / val1.
        // Time: O(n): each token is pushed at most once and popped at most once.
        // Space: O(n): in the worst case about half the tokens are numbers waiting on the stack.
        public int evalRPN(String[] tokens) {
            System.out.println("Input tokens: " + Arrays.toString(tokens));

            // Original quirk: this early return is not needed. With one token the loop below
            // pushes it and the final return pops it, giving the same answer. It is kept
            // because it is in the original code.
            // Python: if len(tokens) == 1: return int(tokens[0])
            // Java note: Integer.parseInt turns a String such as "-4" into the int -4,
            // like int("-4") in Python.
            if (tokens.length == 1) {
                System.out.println("tokens.length == 1");
                System.out.println("  only one token -> it is a number and it is the answer");
                System.out.println("return Integer.parseInt(tokens[0])");
                System.out.println("\nFinal result: " + Integer.parseInt(tokens[0]));
                return Integer.parseInt(tokens[0]);
            } else {
                // Print-only: explain why the early return is skipped
                System.out.println("tokens.length != 1");
                System.out.println("  " + tokens.length + " tokens -> evaluate them with the stack");
            }

            // Numbers that are waiting for an operator.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
            // is synchronized (slower) and extends Vector, so it is avoided.
            // Java note: collections hold Integer (the boxed type), not int.
            // Java note: the Python stack holds a mix of types: number tokens are pushed as
            // strings ("4") and results as numbers, and int(...) converts each value when it
            // is popped. A Java Deque holds one type, so number tokens are converted with
            // Integer.parseInt when they are pushed, and the pops need no conversion.
            // The values on the stack, and the order they are used in, are the same.
            Deque<Integer> stack = new ArrayDeque<>();
            int i = 0;
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            // A Python list prints the other way round (bottom first, top last).
            System.out.println("stack (top first): " + stack);
            System.out.println("i = " + i);

            // Look at each token from left to right.
            while (i < tokens.length) {
                System.out.println("\n=== i = " + i + " (tokens[i] = \"" + tokens[i] + "\") ===");
                System.out.println("stack (top first): " + stack);

                // A token that is not one of the four operators is a number.
                // Note that "-4" is a number: it is not equal to the one-character string "-".
                // Java note: Strings are compared with .equals(). == (and !=) would compare
                // object references, not the text. Python's != compares the text.
                if (!tokens[i].equals("+") && !tokens[i].equals("-")
                        && !tokens[i].equals("*") && !tokens[i].equals("/")) {
                    System.out.println("!tokens[i].equals(\"+\") && !tokens[i].equals(\"-\")"
                            + " && !tokens[i].equals(\"*\") && !tokens[i].equals(\"/\")");
                    // Python: stack.append(tokens[i])
                    stack.push(Integer.parseInt(tokens[i]));
                    System.out.println("stack.push(Integer.parseInt(tokens[i]))");
                    System.out.println("  \"" + tokens[i] + "\" is a number -> pushed " + stack.peek()
                            + " to wait for an operator");
                    System.out.println("  stack (top first): " + stack);
                } else if (tokens[i].equals("+")) {
                    System.out.println("tokens[i].equals(\"+\")");
                    // Python: val1 = int(stack.pop())
                    int val1 = stack.pop();
                    System.out.println("int val1 = stack.pop()");
                    System.out.println("  popped the right operand val1 = " + val1);
                    System.out.println("  stack (top first): " + stack);
                    // Python: val2 = int(stack.pop())
                    int val2 = stack.pop();
                    System.out.println("int val2 = stack.pop()");
                    System.out.println("  popped the left operand val2 = " + val2);
                    System.out.println("  stack (top first): " + stack);
                    // Java note: LeetCode guarantees every intermediate result fits in a
                    // 32-bit int, so int is safe for +, - and *.
                    stack.push(val2 + val1);
                    System.out.println("stack.push(val2 + val1)");
                    System.out.println("  " + val2 + " + " + val1 + " = " + (val2 + val1)
                            + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (tokens[i].equals("-")) {
                    System.out.println("tokens[i].equals(\"-\")");
                    // Python: val1 = int(stack.pop())
                    int val1 = stack.pop();
                    System.out.println("int val1 = stack.pop()");
                    System.out.println("  popped the right operand val1 = " + val1);
                    System.out.println("  stack (top first): " + stack);
                    // Python: val2 = int(stack.pop())
                    int val2 = stack.pop();
                    System.out.println("int val2 = stack.pop()");
                    System.out.println("  popped the left operand val2 = " + val2);
                    System.out.println("  stack (top first): " + stack);
                    // val2 was pushed first, so it is the left side: val2 - val1, not val1 - val2.
                    stack.push(val2 - val1);
                    System.out.println("stack.push(val2 - val1)");
                    System.out.println("  " + val2 + " - " + val1 + " = " + (val2 - val1)
                            + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (tokens[i].equals("*")) {
                    System.out.println("tokens[i].equals(\"*\")");
                    // Python: val1 = int(stack.pop())
                    int val1 = stack.pop();
                    System.out.println("int val1 = stack.pop()");
                    System.out.println("  popped the right operand val1 = " + val1);
                    System.out.println("  stack (top first): " + stack);
                    // Python: val2 = int(stack.pop())
                    int val2 = stack.pop();
                    System.out.println("int val2 = stack.pop()");
                    System.out.println("  popped the left operand val2 = " + val2);
                    System.out.println("  stack (top first): " + stack);
                    stack.push(val2 * val1);
                    System.out.println("stack.push(val2 * val1)");
                    System.out.println("  " + val2 + " * " + val1 + " = " + (val2 * val1)
                            + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (tokens[i].equals("/")) {
                    // The four operator checks plus the number check cover every token,
                    // so there is no final else.
                    System.out.println("tokens[i].equals(\"/\")");
                    // Python: val1 = int(stack.pop())
                    int val1 = stack.pop();
                    System.out.println("int val1 = stack.pop()");
                    System.out.println("  popped the right operand val1 = " + val1);
                    System.out.println("  stack (top first): " + stack);
                    // Python: val2 = int(stack.pop())
                    int val2 = stack.pop();
                    System.out.println("int val2 = stack.pop()");
                    System.out.println("  popped the left operand val2 = " + val2);
                    System.out.println("  stack (top first): " + stack);
                    // The problem says division truncates toward zero (14 / -4 = -3.5 -> -3).
                    // Python: stack.append(val2 / val1)
                    // Java note: Python's / is true division and pushes a float (-3.5); the
                    // int(...) on the next pop (or the final return) then truncates it toward
                    // zero (-3). Java's int / already truncates toward zero, so it pushes -3
                    // straight away and the answer is the same. Do NOT use Math.floorDiv here:
                    // it rounds down, giving -4.
                    stack.push(val2 / val1);
                    System.out.println("stack.push(val2 / val1)");
                    System.out.println("  " + val2 + " / " + val1 + " = " + (val2 / val1)
                            + " (truncated toward zero) -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                }

                // Python: i += 1
                i++;
                System.out.println("i++");
                System.out.println("  i: " + (i - 1) + " -> " + i);

                System.out.println("stack (top first) after token \"" + tokens[i - 1] + "\": " + stack);
            }

            // Print-only: the while loop has ended
            System.out.println("\ni == tokens.length");
            System.out.println("  every token was used -> the one value left on the stack is the answer");

            // Python: return int(stack.pop())
            System.out.println("return stack.pop()");
            System.out.println("\nFinal result: " + stack.peek());
            return stack.pop();
        }
    }

    /*
    # Python Solution
    class Solution:
        def evalRPN(self, tokens: List[str]) -> int:
            if len(tokens) == 1: return int(tokens[0])
            stack = []
            i = 0
            while i < len(tokens):
                if tokens[i] != '+' and tokens[i] != '-' and tokens[i] != '*' and tokens[i] != '/':
                    stack.append(tokens[i])
                elif tokens[i] == '+':
                    val1 = int(stack.pop())
                    val2 = int(stack.pop())
                    stack.append(val2 + val1)
                elif tokens[i] == '-':
                    val1 = int(stack.pop())
                    val2 = int(stack.pop())
                    stack.append(val2 - val1)
                elif tokens[i] == '*':
                    val1 = int(stack.pop())
                    val2 = int(stack.pop())
                    stack.append(val2 * val1)
                elif tokens[i] == '/':
                    val1 = int(stack.pop())
                    val2 = int(stack.pop())
                    stack.append(val2 / val1)
                i += 1
            return int(stack.pop())
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: tokens.length != 1, number pushed (including the negative
        // number "-4", which is not the "-" operator), +, *, -, / with a negative result that
        // truncates toward zero (14 / -4 = -3.5 -> -3), and the loop ending at i == tokens.length.
        // The early return for a single token cannot run in the same call: see Test 5.
        String[] tokens1 = {"7", "1", "+", "3", "*", "10", "-", "-4", "/"};
        System.out.println("Test 1: " + solution.evalRPN(tokens1));    // -3
        System.out.println("-----------------");

        // String[] tokens2 = {"2", "1", "+", "3", "*"};
        // System.out.println("Test 2: " + solution.evalRPN(tokens2));    // 9
        // System.out.println("-----------------");

        // String[] tokens3 = {"4", "13", "5", "/", "+"};
        // System.out.println("Test 3: " + solution.evalRPN(tokens3));    // 6
        // System.out.println("-----------------");

        // String[] tokens4 = {"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"};
        // System.out.println("Test 4: " + solution.evalRPN(tokens4));    // 22
        // System.out.println("-----------------");

        // // Single token: the early return runs and the loop never starts
        // String[] tokens5 = {"18"};
        // System.out.println("Test 5: " + solution.evalRPN(tokens5));    // 18
        // System.out.println("-----------------");
    }
}
