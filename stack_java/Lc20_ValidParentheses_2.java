// Run: java Lc20_ValidParentheses_2.java

import java.util.*;

public class Lc20_ValidParentheses_2 {

    // LeetCode 20. Valid Parentheses
    // Return true if every bracket in s is closed by the same type of bracket, in the right order.
    static class Solution {

        // Classic pattern: Stack (Last In, First Out) for bracket matching,
        // "push the expected closing bracket" variant.
        // 1) Opening bracket -> push the closing bracket it will need later
        //    ('(' pushes ')', '[' pushes ']', '{' pushes '}').
        // 2) Closing bracket -> it must be exactly the closing bracket on top of the stack.
        //    Pop it and compare. Empty stack or a different bracket -> invalid.
        // 3) At the end, the string is valid only if nothing is still expected.
        // Why a stack fits: brackets close in reverse order of opening ("([])" closes [ before (),
        // and a stack always gives back the most recently added item first.
        // Compared with the HashMap version, the stack already holds the answer we expect,
        // so a closing bracket is checked with one direct comparison and no lookup table.
        // Time: O(n): each character is pushed and popped at most once.
        // Space: O(n): in the worst case (all opening brackets) every character adds to the stack.
        public boolean isValid(String s) {
            // Closing brackets we still expect to see, the next one on top.
            // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
            // is synchronized (slower) and extends Vector, so it is avoided.
            // Java note: collections hold Character (the boxed type), not char.
            Deque<Character> stack = new ArrayDeque<>();

            System.out.println("Input s: \"" + s + "\"");
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            System.out.println("stack of expected closing brackets (top first): " + stack);

            // Java note: toCharArray() copies the String into a char[] so it can be looped over
            // with a for-each loop. s.charAt(i) with an index loop also works without the copy.
            for (char c : s.toCharArray()) {
                System.out.println("\n=== c = '" + c + "' ===");
                System.out.println("stack of expected closing brackets (top first): " + stack);

                // Print-only: the top of the stack before this character is handled,
                // so the log can show what pop() removed (null when the stack is empty)
                Character topBefore = stack.peek();

                if (c == '(') {
                    System.out.println("c == '('");
                    stack.push(')');
                    System.out.println("stack.push(')')");
                    System.out.println("  '(' opened -> from now on we expect ')' before anything opened earlier");
                    System.out.println("  stack (top first): " + stack);
                } else if (c == '[') {
                    System.out.println("c == '['");
                    stack.push(']');
                    System.out.println("stack.push(']')");
                    System.out.println("  '[' opened -> from now on we expect ']' before anything opened earlier");
                    System.out.println("  stack (top first): " + stack);
                } else if (c == '{') {
                    System.out.println("c == '{'");
                    stack.push('}');
                    System.out.println("stack.push('}')");
                    System.out.println("  '{' opened -> from now on we expect '}' before anything opened earlier");
                    System.out.println("  stack (top first): " + stack);
                } else if (stack.isEmpty() || stack.pop() != c) {
                    // c is a closing bracket, and it is not the one we expect.
                    // The isEmpty() check comes first, so pop() is never called on an empty stack
                    // (ArrayDeque.pop() on an empty stack throws NoSuchElementException).
                    // Note that pop() runs inside the condition: when the stack is not empty,
                    // the top is removed whether or not it matches.
                    // Java note: pop() returns a Character and c is a char, so Java unboxes the
                    // Character and compares the two char values. That makes != safe here.
                    // Comparing two Character objects with != would compare references instead.
                    if (topBefore == null) {
                        // Print-only: the first part of the condition was true, pop() never ran
                        System.out.println("stack.isEmpty()");
                        System.out.println("  '" + c + "' is a closing bracket but nothing is expected -> invalid");
                    } else {
                        // Print-only: pop() ran and removed a different closing bracket
                        System.out.println("stack.pop() != c");
                        System.out.println("  popped '" + topBefore + "' but got '" + c
                                + "' -> not the bracket we expected (wrong type or wrong order) -> invalid");
                    }
                    System.out.println("return false");
                    System.out.println("  stack (top first) at return: " + stack);
                    System.out.println("\nFinal result: false");
                    return false;
                } else {
                    // Print-only: pop() ran inside the condition above and the popped bracket equals c
                    System.out.println("stack.pop() == c");
                    System.out.println("  popped '" + topBefore + "' and got '" + c
                            + "' -> it is the bracket we expected -> pair closed");
                    System.out.println("  stack (top first): " + stack);
                }

                System.out.println("stack (top first) after c = '" + c + "': " + stack);
            }

            // Print-only: the for loop has ended
            System.out.println("\nall characters checked");
            System.out.println("  no closing bracket came in the wrong place");

            // Valid only if no closing bracket is still expected.
            // Print-only: explain which way the final check goes
            if (stack.isEmpty()) {
                System.out.println("stack.isEmpty()");
                System.out.println("  every opening bracket got its closing bracket -> valid");
                System.out.println("\nFinal result: true");
            } else {
                System.out.println("!stack.isEmpty()");
                System.out.println("  still expecting " + stack + " -> some brackets were never closed -> invalid");
                System.out.println("\nFinal result: false");
            }
            System.out.println("return stack.isEmpty()");
            return stack.isEmpty();
        }
    }

    /*
    # Python Solution
    class Solution:
        def isValid(self, s: str) -> bool:
            stack = []
            for c in s:
                if c == '(':
                    stack.append(')')
                elif c == '[':
                    stack.append(']')
                elif c == '{':
                    stack.append('}')
                elif not stack or stack.pop() != c:
                    return False
            return not stack
    */

    public static void main(String[] args) {
        Solution solution = new Solution();

        // Test 1 hits: all three opening branches ('(', '[', '{'), a closing bracket that matches
        // the popped one, the stack emptying in the middle and filling again, the loop ending,
        // and the final stack.isEmpty().
        // One run can only return once, so the false returns are in other tests:
        // wrong bracket popped (Tests 4 and 5), closing with an empty stack (Test 6),
        // brackets left open at the end (Test 7).
        String s1 = "{[]}()";
        System.out.println("Test 1: " + solution.isValid(s1));    // true
        System.out.println("-----------------");

        // String s2 = "()";
        // System.out.println("Test 2: " + solution.isValid(s2));    // true
        // System.out.println("-----------------");

        // String s3 = "()[]{}";
        // System.out.println("Test 3: " + solution.isValid(s3));    // true
        // System.out.println("-----------------");

        // // The popped expected bracket ')' does not match ']'
        // String s4 = "(]";
        // System.out.println("Test 4: " + solution.isValid(s4));    // false
        // System.out.println("-----------------");

        // // Right brackets, wrong nesting order: ')' arrives while ']' is expected
        // String s5 = "([)]";
        // System.out.println("Test 5: " + solution.isValid(s5));    // false
        // System.out.println("-----------------");

        // // Closing bracket with nothing expected
        // String s6 = "]";
        // System.out.println("Test 6: " + solution.isValid(s6));    // false
        // System.out.println("-----------------");

        // // Closing brackets still expected at the end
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
