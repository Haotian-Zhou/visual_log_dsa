// Run: java Lc150_EvaluateReversePolishNotation_2.java

import java.util.*;

public class Lc150_EvaluateReversePolishNotation_2 {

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
        // Order matters for - and /: the first pop is the RIGHT operand (a) and the
        // second pop is the LEFT operand (b), so the code computes b - a and b / a.
        // For + and * the order does not matter, so this version adds or multiplies
        // the two pops directly without naming them.
        // Time: O(n): each token is pushed at most once and popped at most once.
        // Space: O(n): in the worst case about half the tokens are numbers waiting on the stack.
        public int evalRPN(String[] tokens) {
            System.out.println("Input tokens: " + Arrays.toString(tokens));

            // Numbers that are waiting for an operator.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
            // is synchronized (slower) and extends Vector, so it is avoided.
            // Java note: collections hold Integer (the boxed type), not int.
            Deque<Integer> stack = new ArrayDeque<>();
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            // A Python list prints the other way round (bottom first, top last).
            System.out.println("stack (top first): " + stack);

            // Look at each token from left to right.
            for (String c : tokens) {
                System.out.println("\n=== c = \"" + c + "\" ===");
                System.out.println("stack (top first): " + stack);

                // Java note: Strings are compared with .equals(). == would compare
                // object references, not the text. Python's == compares the text.
                if (c.equals("+")) {
                    System.out.println("c.equals(\"+\")");
                    // Print-only: read the top two values without removing them, so the log
                    // can show what the two pops below will take
                    Iterator<Integer> topTwo = stack.iterator();
                    int first = topTwo.next();
                    int second = topTwo.next();
                    // Java note: Java evaluates the left pop() first, like Python, so the
                    // top value is popped first. For + the order does not change the sum.
                    // Java note: LeetCode guarantees every intermediate result fits in a
                    // 32-bit int, so int is safe for +, - and *.
                    stack.push(stack.pop() + stack.pop());
                    System.out.println("stack.push(stack.pop() + stack.pop())");
                    System.out.println("  popped " + first + ", then " + second + " -> "
                            + first + " + " + second + " = " + stack.peek() + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (c.equals("-")) {
                    System.out.println("c.equals(\"-\")");
                    // Python: a, b = stack.pop(), stack.pop()
                    // Java note: Python evaluates the right side from left to right, so a gets
                    // the first pop and b the second. Java assigns one variable at a time,
                    // so the two pops are written in that same order.
                    int a = stack.pop();
                    System.out.println("int a = stack.pop()");
                    System.out.println("  popped the right operand a = " + a);
                    System.out.println("  stack (top first): " + stack);
                    int b = stack.pop();
                    System.out.println("int b = stack.pop()");
                    System.out.println("  popped the left operand b = " + b);
                    System.out.println("  stack (top first): " + stack);
                    // b was pushed first, so it is the left side: b - a, not a - b.
                    stack.push(b - a);
                    System.out.println("stack.push(b - a)");
                    System.out.println("  " + b + " - " + a + " = " + (b - a) + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (c.equals("*")) {
                    System.out.println("c.equals(\"*\")");
                    // Print-only: read the top two values without removing them, so the log
                    // can show what the two pops below will take
                    Iterator<Integer> topTwo = stack.iterator();
                    int first = topTwo.next();
                    int second = topTwo.next();
                    // For * the order of the two pops does not change the product.
                    stack.push(stack.pop() * stack.pop());
                    System.out.println("stack.push(stack.pop() * stack.pop())");
                    System.out.println("  popped " + first + ", then " + second + " -> "
                            + first + " * " + second + " = " + stack.peek() + " -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else if (c.equals("/")) {
                    System.out.println("c.equals(\"/\")");
                    // Python: a, b = stack.pop(), stack.pop()
                    int a = stack.pop();
                    System.out.println("int a = stack.pop()");
                    System.out.println("  popped the right operand a = " + a);
                    System.out.println("  stack (top first): " + stack);
                    int b = stack.pop();
                    System.out.println("int b = stack.pop()");
                    System.out.println("  popped the left operand b = " + b);
                    System.out.println("  stack (top first): " + stack);
                    // The problem says division truncates toward zero (14 / -4 = -3.5 -> -3).
                    // Python: stack.append(int(float(b) / a))
                    // Java note: in Python, b / a is true division (-3.5) and int(...) truncates
                    // it toward zero (-3). Python's // would round down (-4) instead, which is
                    // why the original avoids it. float(b) is not needed in Python 3, where /
                    // already gives a float. Java's int / truncates toward zero by itself, so
                    // b / a gives the same result. The literal translation
                    // (int) ((double) b / a) also works.
                    stack.push(b / a);
                    System.out.println("stack.push(b / a)");
                    System.out.println("  " + b + " / " + a + " = " + (b / a)
                            + " (truncated toward zero) -> pushed the result");
                    System.out.println("  stack (top first): " + stack);
                } else {
                    // Not an operator, so c is a number (it may be negative, like "-4",
                    // which is not equal to the one-character string "-").
                    System.out.println("!c.equals(\"+\") && !c.equals(\"-\") && !c.equals(\"*\") && !c.equals(\"/\")");
                    // Python: stack.append(int(c))
                    // Java note: Integer.parseInt turns a String such as "-4" into the int -4,
                    // like int("-4") in Python.
                    stack.push(Integer.parseInt(c));
                    System.out.println("stack.push(Integer.parseInt(c))");
                    System.out.println("  \"" + c + "\" is a number -> pushed " + stack.peek()
                            + " to wait for an operator");
                    System.out.println("  stack (top first): " + stack);
                }

                System.out.println("stack (top first) after token \"" + c + "\": " + stack);
            }

            // Print-only: the for loop has ended
            System.out.println("\nfor loop finished");
            System.out.println("  every token was used -> the one value left on the stack is the answer");

            // Python: return stack[0]
            // Original quirk: stack[0] is the BOTTOM of the Python stack, not the top.
            // It is still correct because a valid expression leaves exactly one value,
            // so the bottom and the top are the same value.
            // Here we read the top with peek(), the usual stack operation (like stack[-1]
            // in Python). It returns the same value, because only one value is left.
            // Java note: the word-for-word translation of stack[0] is stack.peekLast(),
            // because the bottom of an ArrayDeque used as a stack is its last item.
            // That treats the stack as a deque, so peek() is used instead. Both read the
            // value without removing it, like stack[0].
            System.out.println("return stack.peek()");
            System.out.println("  one value left " + stack + " -> top = bottom = " + stack.peek());
            System.out.println("\nFinal result: " + stack.peek());
            return stack.peek();
        }
    }

    /*
    # Python Solution
    class Solution:
        def evalRPN(self, tokens: List[str]) -> int:
            stack = []
            for c in tokens:
                if c == "+":
                    stack.append(stack.pop() + stack.pop())
                elif c == "-":
                    a, b = stack.pop(), stack.pop()
                    stack.append(b - a)
                elif c == "*":
                    stack.append(stack.pop() * stack.pop())
                elif c == "/":
                    a, b = stack.pop(), stack.pop()
                    stack.append(int(float(b) / a))
                else:
                    stack.append(int(c))
            return stack[0]
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits every branch: number pushed (including the negative number "-4", which
        // is not the "-" operator), +, *, -, / with a negative result that truncates toward
        // zero (14 / -4 = -3.5 -> -3), and the loop finishing with one value on the stack.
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

        // // Single token: one push, then stack[0] returns it
        // String[] tokens5 = {"18"};
        // System.out.println("Test 5: " + solution.evalRPN(tokens5));    // 18
        // System.out.println("-----------------");
    }
}
