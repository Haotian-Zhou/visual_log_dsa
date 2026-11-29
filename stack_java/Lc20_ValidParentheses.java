// Run: java Lc20_ValidParentheses.java

import java.util.*;

public class Lc20_ValidParentheses {

    // LeetCode 20. Valid Parentheses
    // Return true if every bracket in s is closed by the same type of bracket, in the right order.
    static class Solution {

        // Classic pattern: Stack (Last In, First Out) for bracket matching.
        // 1) Opening bracket -> push it; it waits for its closing partner.
        // 2) Closing bracket -> it must match the most recent unclosed opening bracket,
        //    which is exactly the top of the stack. Match -> pop it. No match -> invalid.
        // 3) At the end, the string is valid only if no opening bracket is left waiting.
        // Why a stack fits: brackets close in reverse order of opening ("([])" closes [ before (),
        // and a stack always gives back the most recently added item first.
        // Time: O(n): each character is pushed and popped at most once.
        // Space: O(n): in the worst case (all opening brackets) every character is on the stack.
        public boolean isValid(String s) {
            // Opening brackets that are still waiting for their closing partner.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
            // is synchronized (slower) and extends Vector, so it is avoided.
            // Java note: collections hold Character (the boxed type), not char.
            Deque<Character> stack = new ArrayDeque<>();

            // Maps each closing bracket to the opening bracket it needs.
            // The name says "openToClose", but the keys are the closing brackets and the
            // values are the opening ones. The original name is kept so it matches the Python.
            // Python: openToClose = {')':'(',']':'[','}':'{'}
            // Java note: Map.of(')', '(', ']', '[', '}', '{') also works (Java 9+), but it is read-only.
            Map<Character, Character> openToClose = new HashMap<>();
            openToClose.put(')', '(');
            openToClose.put(']', '[');
            openToClose.put('}', '{');

            System.out.println("Input s: \"" + s + "\"");
            System.out.println("openToClose (closing -> opening it needs): " + openToClose);
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            // A Python list prints the other way round (bottom first, top last).
            System.out.println("stack (top first): " + stack);

            // Look at each character from left to right.
            // Python: for c in s:
            // Java note: a Java String cannot be looped over directly like a Python str,
            // so we loop over the index and read the character with charAt.
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);

                System.out.println("\n=== i = " + i + " (c = '" + c + "') ===");
                System.out.println("stack (top first): " + stack);

                // Python: if c in openToClose:
                if (openToClose.containsKey(c)) {
                    // c is a closing bracket.
                    System.out.println("openToClose.containsKey(c)");
                    System.out.println("  '" + c + "' is a closing bracket -> it needs '"
                            + openToClose.get(c) + "' on top of the stack");

                    // The top of the stack is the most recent unclosed opening bracket.
                    // It must be the partner of c, otherwise the brackets are in the wrong order.
                    // Python: if stack and stack[-1] == openToClose[c]:
                    // Java note: peek() and get() both return a Character object, so compare them
                    // with .equals(). == would compare object references, not the characters.
                    // Java note: the isEmpty() check comes first, so peek() is never called
                    // on an empty stack (it would return null and .equals would throw).
                    if (!stack.isEmpty() && stack.peek().equals(openToClose.get(c))) {
                        System.out.println("!stack.isEmpty() && stack.peek().equals(openToClose.get(c))");
                        stack.pop();
                        System.out.println("stack.pop()");
                        System.out.println("  top '" + openToClose.get(c) + "' matches '" + c
                                + "' -> pair closed -> removed it from the stack");
                        System.out.println("  stack (top first): " + stack);
                    } else {
                        // Print-only: explain which of the two reasons makes this invalid
                        if (stack.isEmpty()) {
                            System.out.println("stack.isEmpty()");
                            System.out.println("  no opening bracket is waiting -> '" + c
                                    + "' has nothing to close -> invalid");
                        } else {
                            System.out.println("!stack.peek().equals(openToClose.get(c))");
                            System.out.println("  top of stack is '" + stack.peek() + "' but '" + c
                                    + "' needs '" + openToClose.get(c) + "' -> wrong order -> invalid");
                        }
                        System.out.println("return false");
                        System.out.println("  stack (top first) at return: " + stack);
                        System.out.println("\nFinal result: false");
                        return false;
                    }
                } else {
                    // c is an opening bracket.
                    // Anything that is not a closing bracket is treated as opening; this is fine
                    // because s only contains the six bracket characters.
                    System.out.println("!openToClose.containsKey(c)");
                    System.out.println("  '" + c + "' is an opening bracket -> push it and wait for its partner");
                    // Python: stack.append(c)
                    stack.push(c);
                    System.out.println("stack.push(c)");
                    System.out.println("  stack (top first): " + stack);
                }

                System.out.println("stack (top first) after i = " + i + ": " + stack);
            }

            // Print-only: the for loop has ended
            System.out.println("\ni == s.length()");
            System.out.println("  every character was checked without finding a bad closing bracket");

            // Valid only if every opening bracket found its partner.
            // Python: return False if stack else True
            // Original quirk: this is the same as return stack.isEmpty();
            // the longer form is kept so it matches the original line.
            // Print-only: explain which way the final check goes
            if (!stack.isEmpty()) {
                System.out.println("!stack.isEmpty()");
                System.out.println("  opening bracket(s) " + stack + " never got closed -> invalid");
                System.out.println("\nFinal result: false");
            } else {
                System.out.println("stack.isEmpty()");
                System.out.println("  every opening bracket was closed in the right order -> valid");
                System.out.println("\nFinal result: true");
            }
            System.out.println("return !stack.isEmpty() ? false : true");
            return !stack.isEmpty() ? false : true;
        }
    }

    /*
    # Python Solution
    class Solution:
        def isValid(self, s: str) -> bool:
            stack = []
            openToClose = {')':'(',']':'[','}':'{'}
            for c in s:
                if c in openToClose:
                    if stack and stack[-1] == openToClose[c]:
                        stack.pop()
                    else:
                        return False
                else:
                    stack.append(c)
            return False if stack else True
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits: opening bracket pushed, closing bracket matches the top -> pop,
        // the stack emptying in the middle and filling again, the loop ending, and the final stack.isEmpty().
        // One run can only return once, so the three false returns are in other tests:
        // wrong order (Test 4), closing with an empty stack (Test 6), openings left over (Test 7).
        String s1 = "{[]}()";
        System.out.println("Test 1: " + solution.isValid(s1));    // true
        System.out.println("-----------------");

        // String s2 = "()";
        // System.out.println("Test 2: " + solution.isValid(s2));    // true
        // System.out.println("-----------------");

        // String s3 = "()[]{}";
        // System.out.println("Test 3: " + solution.isValid(s3));    // true
        // System.out.println("-----------------");

        // // Closing bracket does not match the top of the stack
        // String s4 = "(]";
        // System.out.println("Test 4: " + solution.isValid(s4));    // false
        // System.out.println("-----------------");

        // // Right brackets, wrong nesting order: ) arrives while [ is on top
        // String s5 = "([)]";
        // System.out.println("Test 5: " + solution.isValid(s5));    // false
        // System.out.println("-----------------");

        // // Closing bracket with nothing on the stack
        // String s6 = "]";
        // System.out.println("Test 6: " + solution.isValid(s6));    // false
        // System.out.println("-----------------");

        // // Opening brackets left on the stack at the end
        // String s7 = "((";
        // System.out.println("Test 7: " + solution.isValid(s7));    // false
        // System.out.println("-----------------");

        // // Deep nesting: the stack grows to 3 before unwinding
        // String s8 = "([{}])";
        // System.out.println("Test 8: " + solution.isValid(s8));    // true
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 1), but the loop never runs and the code returns true
        // String s9 = "";
        // System.out.println("Test 9: " + solution.isValid(s9));    // true
        // System.out.println("-----------------");
    }
}
