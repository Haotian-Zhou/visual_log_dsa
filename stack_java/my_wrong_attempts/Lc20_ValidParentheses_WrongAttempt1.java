// Run: java Lc20_ValidParentheses_WrongAttempt1.java

import java.util.*;

public class Lc20_ValidParentheses_WrongAttempt1 {

    // Print-only helper: shows each character with its index, e.g. [0]=(  [1]=)  [2]=],
    // so the position of c can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but for a String.)
    private static String indexedView(String s) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < s.length(); k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + s.charAt(k));
        }
        return view.toString();
    }

    // Print-only helper: shows the stack with each bracket in quotes, top first, e.g. ['[', '('].
    // Printing the Deque directly would give [[, (], which is hard to read with brackets inside.
    // It does NOT take part in the solution logic; it only builds text to print.
    // Java note: iterating an ArrayDeque used as a stack goes from the top (last push) down.
    private static String stackText(Deque<Character> stack) {
        List<String> items = new ArrayList<>();
        for (char x : stack) {
            items.add("'" + x + "'");
        }
        return items.toString() + " (top first)";
    }

    // Print-only helper: the opening bracket a closing bracket needs, e.g. ']' -> '['.
    // It does NOT take part in the solution logic; it only feeds the log text and realAnswer.
    private static char openFor(char close) {
        if (close == ')') {
            return '(';
        }
        if (close == '}') {
            return '{';
        }
        return '[';
    }

    // Print-only helper: the explanation for a closing bracket whose partner is on top, e.g.
    // c = ')' and stack.peek() = '(' -> its partner is on top -> pop it.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String matchText(char c) {
        return "c = '" + c + "' and stack.peek() = '" + openFor(c) + "' -> its partner is on top -> pop it";
    }

    // Print-only helper: the correct answer for s, used only as a check for the log, so the trace
    // can say OK or WRONG. The solution never calls it.
    private static boolean realAnswer(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '{' || c == '[') {
                st.push(c);
            } else if (st.isEmpty() || st.pop() != openFor(c)) {
                return false;
            }
        }
        return st.isEmpty();
    }

    // LeetCode 20. Valid Parentheses
    // s holds only the characters ( ) { } [ ]. Return true if every bracket is closed by the
    // same type of bracket, in the right order.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    //
    // Pattern I was going for: Stack (Last In, First Out) for bracket matching (the same plan as
    // stack_java/Lc20_ValidParentheses.java).
    //  - Opening bracket -> push it; it waits for its closing partner.
    //  - Closing bracket -> it must match the top of the stack (the most recent unclosed opening
    //    bracket): partner on top -> pop it; anything else -> return false.
    //  - At the end, s is valid only if no opening bracket is left on the stack.
    //
    // THE BUG: stack.peek() is compared with a char without checking first that the stack is
    //   not empty, so a closing bracket that arrives on an empty stack crashes the method.
    //   ArrayDeque.peek() does not throw on an empty stack: it returns null. `stack.peek() == '('`
    //   compares a Character with a char, so Java first unboxes the Character (calls charValue()
    //   on it), and unboxing null throws a NullPointerException.
    //   Smallest failing input: s = ")".
    //     i = 0, c = ')': it is not an opening bracket, so the next check runs:
    //     c == ')' is true, so stack.peek() == '(' is evaluated on the empty stack.
    //     stack.peek() returns null -> unboxing null -> NullPointerException:
    //       Cannot invoke "java.lang.Character.charValue()" because the return value of
    //       "java.util.Deque.peek()" is null
    //     The code crashes, but the real answer is false (')' has nothing to close).
    //   For '}' or ']' the crash comes one or two checks later: c == ')' is false, so && skips
    //   that peek(), and the check for c's own type is the first one that calls peek().
    //   In short: every closing bracket that arrives while the stack is empty crashes the method
    //   instead of returning false.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - In a valid string, every closing bracket finds its partner on top, so the stack is never
    //     empty when one arrives: "()[]{}" (LeetCode example 2) pushes and pops 3 times, and the
    //     stack is empty only when the next character is an opening bracket.
    //   - A closing bracket that meets the WRONG opening bracket on top reaches the else and returns
    //     false correctly: "(]" (LeetCode example 3): at i = 1, the top is '(' but ']' needs '['.
    //   - Opening brackets left over at the end: return stack.isEmpty() gives false correctly ("((").
    //   The code goes wrong only when a closing bracket arrives while the stack is empty: s starts
    //   with one ("]"), or the closing brackets get ahead of the opening ones ("())"). Then it
    //   always crashes; it never returns a wrong true or false. In a sweep of every string of
    //   length 1 to 6 over the 6 brackets, 30,702 of 55,986 crash, and all the others are right.
    //
    // (The Python block below uses stack[-1], which raises IndexError on an empty list at the same
    // step, so it crashes on the same inputs.)
    //
    // THE FIX: return false for a closing bracket on an empty stack, before any peek() runs:
    //     if(c == '(' || c == '{' || c == '['){
    //         stack.push(c);
    //     }else if(stack.isEmpty()){
    //         return false;
    //     }else if(c == ')' && stack.peek() == '('){
    //     ...
    // The new branch comes right after the opening-bracket check, so c is a closing bracket there,
    // and an empty stack means it has nothing to close. Every later peek() then sees a non-empty
    // stack and never returns null.
    // Time (fixed version): O(n): each character is pushed and popped at most once.
    // Space: O(n): in the worst case (all opening brackets) every character is on the stack.
    // =================================================================================
    static class Solution {

        public boolean isValid(String s) {
            // Opening brackets still waiting for their closing partner.
            // Java note: ArrayDeque is the recommended stack in Java (the old Stack class is
            // synchronized and slower). Collections hold Character (the boxed type), not char.
            Deque<Character> stack = new ArrayDeque<>();

            // Print-only: index-labelled view of s, so the position of c can be read off directly
            String sWithIndex = indexedView(s);
            System.out.println("Input s: \"" + s + "\"");
            System.out.println("         " + sWithIndex);
            System.out.println("Deque<Character> stack = new ArrayDeque<>()");
            System.out.println("  stack: " + stackText(stack));

            // Print-only: index of c, for the iteration headers (the for-each loop has no index)
            int i = 0;
            for(char c : s.toCharArray()){
                System.out.println("\n=== i = " + i + " (c = '" + c + "') ===");
                System.out.println("  " + sWithIndex);
                System.out.println("  stack: " + stackText(stack));

                // Print-only: warn before the if / else if chain below calls stack.peek() on an empty stack
                if (!(c == '(' || c == '{' || c == '[') && stack.isEmpty()) {
                    System.out.println("BUG AHEAD: c = '" + c + "' is a closing bracket and the stack is empty");
                    System.out.println("  the first check that calls peek() is: c == '" + c
                            + "' && stack.peek() == '" + openFor(c) + "'");
                    System.out.println("  stack.peek() returns null -> null == '" + openFor(c)
                            + "' unboxes null -> NullPointerException");
                    System.out.println("  (the right answer here is return false: '" + c + "' has nothing to close)");
                }

                if(c == '(' || c == '{' || c == '['){
                    System.out.println("c == '(' || c == '{' || c == '['");
                    System.out.println("  '" + c + "' is an opening bracket -> push it and wait for its partner");
                    stack.push(c);
                    System.out.println("stack.push(c)");
                    System.out.println("  stack: " + stackText(stack));
                // Java note: stack.peek() == '(' compares a Character with a char. Java unboxes the
                // Character and compares the two char values, which is right whenever peek() is not
                // null. (Two Character objects compared with == would compare references instead.)
                // && checks c first, so peek() runs only in the check for c's own bracket type.
                // BUG: on an empty stack, peek() returns null and unboxing null throws
                // NullPointerException. See THE FIX above: else if(stack.isEmpty()) return false; first.
                }else if(c == ')' && stack.peek() == '('){
                    System.out.println("c == ')' && stack.peek() == '('");
                    System.out.println("  " + matchText(c));
                    stack.pop();
                    System.out.println("stack.pop()");
                    System.out.println("  stack: " + stackText(stack));
                }else if(c == '}' && stack.peek() == '{'){
                    System.out.println("c == '}' && stack.peek() == '{'");
                    System.out.println("  " + matchText(c));
                    stack.pop();
                    System.out.println("stack.pop()");
                    System.out.println("  stack: " + stackText(stack));
                }else if(c == ']' && stack.peek() == '['){
                    System.out.println("c == ']' && stack.peek() == '['");
                    System.out.println("  " + matchText(c));
                    stack.pop();
                    System.out.println("stack.pop()");
                    System.out.println("  stack: " + stackText(stack));
                }else{
                    // Reached only when every check above is false:
                    //   NOT (c == '(' || c == '{' || c == '[')  ->  c is a closing bracket
                    //   For c's own type, c == ... is true, so the false part is
                    //   stack.peek() == <its partner>: the top is a different opening bracket.
                    //   (An empty stack never gets here: it crashes in that check first.)
                    // Together: a closing bracket that does not close the most recent opening bracket.
                    System.out.println("else");
                    System.out.println("  c = '" + c + "' is a closing bracket, so its check c == '" + c
                            + "' && stack.peek() == '" + openFor(c) + "' is the one that matters");
                    System.out.println("  stack.peek() = '" + stack.peek() + "' != '" + openFor(c)
                            + "' -> wrong order -> invalid");
                    System.out.println("return false");
                    System.out.println("  stack at return: " + stackText(stack));
                    System.out.println("\nFinal result: false (what this wrong attempt returns)");
                    System.out.println("  (check for the log) OK: the real answer is also false");
                    return false;
                }

                System.out.println("End of i = " + i + ": stack: " + stackText(stack));
                // Print-only: the check line: is the next peek() safe?
                if (stack.isEmpty()) {
                    System.out.println("  stack is empty -> if the next character is a closing bracket,"
                            + " stack.peek() returns null and the code crashes (the bug)");
                } else {
                    System.out.println("  OK: stack.peek() = '" + stack.peek()
                            + "' -> comparing it with a char is safe");
                }
                i++;
            }

            // Print-only: why the for loop ended
            System.out.println("\ni == s.length()");
            System.out.println("  every character of s was read without a crash or a bad closing bracket");

            // Print-only: explain which way the final check goes
            if (stack.isEmpty()) {
                System.out.println("stack.isEmpty()");
                System.out.println("  every opening bracket was closed in the right order -> valid");
            } else {
                System.out.println("!stack.isEmpty()");
                System.out.println("  opening bracket(s) " + stackText(stack) + " never got closed -> invalid");
            }
            System.out.println("return stack.isEmpty()");
            System.out.println("\nFinal result: " + stack.isEmpty() + " (what this wrong attempt returns)");
            // Print-only: compare with the real answer
            if (stack.isEmpty() == realAnswer(s)) {
                System.out.println("  (check for the log) OK: the real answer is also " + realAnswer(s));
            } else {
                System.out.println("  (check for the log) WRONG: the real answer is " + realAnswer(s));
            }
            return stack.isEmpty();
        }
    }

    /*
    // Java Solution
    class Solution {
        public boolean isValid(String s) {
            Deque<Character> stack = new ArrayDeque<>();
            for(char c : s.toCharArray()){
                if(c == '(' || c == '{' || c == '['){
                    stack.push(c);
                }else if(c == ')' && stack.peek() == '('){
                    stack.pop();
                }else if(c == '}' && stack.peek() == '{'){
                    stack.pop();
                }else if(c == ']' && stack.peek() == '['){
                    stack.pop();
                }else{
                    return false;
                }
            }
            return stack.isEmpty();
        }
    }
    */

    /*
    # Python Solution
    class Solution:
        def isValid(self, s: str) -> bool:
            stack = []
            for c in s:
                if c == '(' or c == '{' or c == '[':
                    stack.append(c)
                elif c == ')' and stack[-1] == '(':
                    stack.pop()
                elif c == '}' and stack[-1] == '{':
                    stack.pop()
                elif c == ']' and stack[-1] == '[':
                    stack.pop()
                else:
                    return False
            return len(stack) == 0
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1, 2 (most branches), 3, 4, 5, 6, 7, 8, 9, 10, 11, 12 <<<

        // Best test to start with: the smallest failing input. At i = 0, ')' arrives on an empty
        // stack, BUG AHEAD fires, and c == ')' && stack.peek() == '(' throws NullPointerException.
        // Test 1 hits: the BUG AHEAD warning and the crash in the first else if.
        // Not reached: push and pop (Test 2), the else / return false (Tests 6, 7), the loop ending
        // and return stack.isEmpty() (Tests 4, 5, 8, 9). A run ends with a crash, return false or
        // the final return, never two of them.
        String s1 = ")";
        System.out.println("Test 1: " + solution.isValid(s1));    // throws NullPointerException  (WRONG: correct is false)
        System.out.println("-----------------");

        // // Most branches in one trace: push '(' at i = 0, pop at i = 1 (stack empty again), then ']'
        // // on the empty stack: c == ')' and c == '}' are false, so && skips their peek(), and
        // // c == ']' && stack.peek() == '[' throws
        // String s2 = "()]";
        // System.out.println("Test 2: " + solution.isValid(s2));    // throws NullPointerException  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // The closing brackets get ahead: after "()" the stack is empty, and the second ')' crashes at i = 2
        // String s3 = "())";
        // System.out.println("Test 3: " + solution.isValid(s3));    // throws NullPointerException  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: ')' arrives while '(' is on top
        // String s4 = "()";
        // System.out.println("Test 4: " + solution.isValid(s4));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: the stack is empty only before an opening bracket
        // String s5 = "()[]{}";
        // System.out.println("Test 5: " + solution.isValid(s5));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES: at i = 1, ']' meets '(' on top -> else -> return false
        // String s6 = "(]";
        // System.out.println("Test 6: " + solution.isValid(s6));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: right brackets, wrong nesting; at i = 2, ')' meets '[' on top -> else -> return false
        // String s7 = "([)]";
        // System.out.println("Test 7: " + solution.isValid(s7));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: opening brackets left over -> return stack.isEmpty() gives false
        // String s8 = "((";
        // System.out.println("Test 8: " + solution.isValid(s8));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: all three pop branches (']' at i = 2, '}' at i = 3, ')' at i = 5)
        // String s9 = "{[]}()";
        // System.out.println("Test 9: " + solution.isValid(s9));    // true  (correct)
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 1), but the loop never runs and the code returns true
        // String s10 = "";
        // System.out.println("Test 10: " + solution.isValid(s10));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input that PASSES: the stack grows to 3, unwinds, then two more pairs
        // String s11 = "([{}])[]{}";
        // System.out.println("Test 11: " + solution.isValid(s11));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input that CRASHES: the same string plus one extra '}' at i = 10, on an empty stack
        // String s12 = "([{}])[]{}}";
        // System.out.println("Test 12: " + solution.isValid(s12));    // throws NullPointerException  (WRONG: correct is false)
        // System.out.println("-----------------");
    }
}
