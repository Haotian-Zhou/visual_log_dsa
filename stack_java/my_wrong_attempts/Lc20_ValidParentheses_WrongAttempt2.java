// Run: java Lc20_ValidParentheses_WrongAttempt2.java

import java.util.*;

public class Lc20_ValidParentheses_WrongAttempt2 {

    // Print-only helper: shows each character with its index, e.g. [0]=(  [1]=]  [2]=),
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
    //  - Closing bracket on an empty stack -> nothing to close -> return false.
    //  - Closing bracket whose partner is on top -> pop it.
    //  - At the end, s is valid only if no opening bracket is left on the stack.
    // Compared with WrongAttempt1, the stack.isEmpty() check now runs before any peek(), so the
    // NullPointerException is gone.
    //
    // THE BUG: no `else { return false; }` after the three closing checks, so a closing bracket
    //   that does not match the top of the stack is silently skipped.
    //   The three checks pop only when c's partner is on top. When the top is a different opening
    //   bracket, no check matches, and with no else the loop just moves on to the next character,
    //   as if that closing bracket were not in s at all.
    //   Smallest failing input: s = "(])".
    //     i = 0, '(': pushed -> stack ['('].
    //     i = 1, ']': the stack is not empty. ']' needs '[' but the top is '(' -> no check matches,
    //                 and there is no else -> ']' is skipped. The stack is still ['('].
    //     i = 2, ')': the top is '(' -> pop -> the stack is empty.
    //     The loop ends with an empty stack -> the code returns true, but the real answer is false
    //     (the ']' at i = 1 closes nothing).
    //   In short: a closing bracket that meets the wrong opening bracket should end the method with
    //   false; this code ignores it and returns true whenever the rest of s is balanced.
    //
    // Why many tests still pass (including all 3 LeetCode examples):
    //   - In a valid string, every closing bracket finds its partner on top, so nothing is ever
    //     skipped: "()" and "()[]{}" (LeetCode examples 1 and 2).
    //   - Skipping a closing bracket leaves the opening bracket it should have closed on the stack,
    //     so return stack.isEmpty() usually still gives false:
    //     "(]" (LeetCode example 3): ']' is skipped at i = 1, '(' stays -> false.
    //     "([)]": ')' is skipped at i = 2, ']' pops '[' at i = 3, '(' stays -> false.
    //   - A closing bracket on an empty stack is caught by if(stack.isEmpty()) return false: "]", "())".
    //   The answer goes wrong only when a closing bracket is skipped AND every opening bracket still
    //   gets closed later, so the stack ends empty ("(])", "([)])"). It is always a wrong true,
    //   never a wrong false. In a sweep of every string of length 1 to 6 over the 6 brackets,
    //   504 of 55,986 fail; the shortest have length 3.
    //
    // Worth knowing (not a problem here): an opening bracket also runs if(stack.isEmpty()) and the
    // three closing checks, because they are separate statements, not else-if branches of the push
    // `if`. That is harmless in this attempt: the stack was just pushed, so it is not empty, and an
    // opening c matches none of the closing checks, so nothing happens. But it is why adding only
    // `else { return false; }` rejects every opening bracket (see WrongAttempt3).
    //
    // THE FIX: end the closing checks with else return false, and use continue so an opening
    // bracket never reaches them:
    //     if(c == '(' || c == '{' || c == '['){
    //         stack.push(c);
    //         continue;
    //     }
    //     if(stack.isEmpty()) return false;
    //     if(c == ')' && stack.peek() == '('){
    //         ...
    //     }else{
    //         return false;
    //     }
    // Now every closing bracket either closes the most recent opening bracket (pop) or ends the
    // method with false, so nothing is skipped.
    // One-branch alternative (no continue): end the chain with
    //     }else if(c == ')' || c == '}' || c == ']'){ return false; }
    // which fires only for closing brackets, so opening brackets still pass through harmlessly.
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

            // Print-only: closing brackets this code skipped, e.g. [']' at i = 1]
            List<String> skipped = new ArrayList<>();
            // Print-only: index of c, for the iteration headers (the for-each loop has no index)
            int i = 0;
            for(char c : s.toCharArray()){
                System.out.println("\n=== i = " + i + " (c = '" + c + "') ===");
                System.out.println("  " + sWithIndex);
                System.out.println("  stack: " + stackText(stack));

                if(c == '(' || c == '{' || c == '['){
                    System.out.println("c == '(' || c == '{' || c == '['");
                    System.out.println("  '" + c + "' is an opening bracket -> push it and wait for its partner");
                    stack.push(c);
                    System.out.println("stack.push(c)");
                    System.out.println("  stack: " + stackText(stack));
                } else {
                    // Print-only: explain why nothing is pushed
                    System.out.println("!(c == '(' || c == '{' || c == '[')");
                    System.out.println("  '" + c + "' is a closing bracket -> nothing to push");
                }

                // Print-only: echo the empty-stack check below (the original line has no braces, so
                // its echo goes here, right before it)
                if (stack.isEmpty()) {
                    System.out.println("stack.isEmpty()");
                    System.out.println("  '" + c + "' is a closing bracket with nothing to close -> invalid");
                    System.out.println("return false");
                    System.out.println("\nFinal result: false (what this wrong attempt returns)");
                    System.out.println("  (check for the log) OK: the real answer is also false");
                } else if (c == '(' || c == '{' || c == '[') {
                    System.out.println("!stack.isEmpty()");
                    System.out.println("  '" + c + "' was just pushed, so the stack cannot be empty here"
                            + " (this check runs for opening brackets too, but never fires for them)");
                } else {
                    System.out.println("!stack.isEmpty()");
                    System.out.println("  '" + c + "' has an opening bracket to compare with: stack.peek() = '"
                            + stack.peek() + "'");
                }
                // A closing bracket with nothing to close -> invalid.
                // Thanks to this line, stack.peek() below never sees an empty stack (the crash in
                // WrongAttempt1 is gone).
                if(stack.isEmpty()) return false;

                // Print-only: say before the checks whether c is about to be skipped
                if (!(c == '(' || c == '{' || c == '[') && stack.peek() != openFor(c)) {
                    System.out.println("BUG AHEAD: '" + c + "' needs '" + openFor(c) + "' on top, but the top is '"
                            + stack.peek() + "'");
                    System.out.println("  none of the three checks below will match, and there is no else"
                            + " -> '" + c + "' will be skipped instead of returning false");
                }

                // These three checks are a separate statement from the push `if` above, so an opening
                // bracket runs them too. It matches none of them, and there is no else, so nothing happens.
                // Java note: stack.peek() == '(' compares a Character with a char: Java unboxes the
                // Character and compares the char values. peek() is not null here: the empty stack
                // already returned above.
                if(c == ')' && stack.peek() == '('){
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
                }
                // BUG: no else { return false; } here, so a closing bracket that does not match the
                // top is skipped. See THE FIX above.
                else {
                    // Print-only: the original code has no else. Every check above is false when:
                    //   c is an opening bracket (it matches no closing check), or
                    //   c is a closing bracket, but stack.peek() is not its partner.
                    if (c == '(' || c == '{' || c == '[') {
                        System.out.println("(no check matched)");
                        System.out.println("  '" + c + "' is an opening bracket, not ')' '}' ']' -> nothing happens (fine)");
                    } else {
                        System.out.println("(no check matched)");
                        System.out.println("  '" + c + "' is a closing bracket, but stack.peek() = '" + stack.peek()
                                + "' != '" + openFor(c) + "' -> no else -> '" + c + "' is silently skipped");
                        System.out.println("  WRONG: s is already invalid here, but the loop goes on with the stack unchanged");
                        skipped.add("'" + c + "' at i = " + i);
                    }
                }

                System.out.println("End of i = " + i + ": stack: " + stackText(stack));
                // Print-only: the check line: has any closing bracket been skipped so far?
                if (skipped.isEmpty()) {
                    System.out.println("  OK so far: every closing bracket closed its partner");
                } else {
                    System.out.println("  WRONG so far: skipped closing bracket(s) " + skipped
                            + " -> s is invalid, but the code no longer knows it");
                }
                i++;
            }

            // Print-only: why the for loop ended
            System.out.println("\ni == s.length()");
            System.out.println("  every character of s was read");

            // Print-only: explain which way the final check goes
            if (stack.isEmpty()) {
                System.out.println("stack.isEmpty()");
                System.out.println("  no opening bracket is left on the stack -> returns true");
            } else {
                System.out.println("!stack.isEmpty()");
                System.out.println("  opening bracket(s) " + stackText(stack) + " never got closed -> returns false");
            }
            System.out.println("return stack.isEmpty()");
            System.out.println("\nFinal result: " + stack.isEmpty() + " (what this wrong attempt returns)");
            // Print-only: compare with the real answer
            if (stack.isEmpty() == realAnswer(s)) {
                System.out.println("  (check for the log) OK: the real answer is also " + realAnswer(s));
            } else {
                System.out.println("  (check for the log) WRONG: the real answer is " + realAnswer(s)
                        + ": skipped closing bracket(s) " + skipped + " never closed anything");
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
                }

                if(stack.isEmpty()) return false;

                if(c == ')' && stack.peek() == '('){
                    stack.pop();
                }else if(c == '}' && stack.peek() == '{'){
                    stack.pop();
                }else if(c == ']' && stack.peek() == '['){
                    stack.pop();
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

                if not stack: return False

                if c == ')' and stack[-1] == '(':
                    stack.pop()
                elif c == '}' and stack[-1] == '{':
                    stack.pop()
                elif c == ']' and stack[-1] == '[':
                    stack.pop()
            return len(stack) == 0
    */

    public static void main(String[] args) {
        Solution solution = new Solution();
        // >>> SUGGESTED ORDER: 1, 2 (most branches), 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14 <<<

        // Best test to start with: the smallest failing input. At i = 1, ']' meets '(' on top:
        // BUG AHEAD, no check matches, ']' is skipped (WRONG so far). At i = 2, ')' pops '(', the
        // stack ends empty, and the code returns true.
        // Test 1 hits: push, the opening bracket passing through the closing checks, the skip,
        // the ')' pop, the loop ending, and return stack.isEmpty() with WRONG.
        // Not reached: the '}' and ']' pops (Test 2) and if(stack.isEmpty()) return false
        // (Tests 9, 10). A run ends with that return or with the final return, never both.
        String s1 = "(])";
        System.out.println("Test 1: " + solution.isValid(s1));    // true  (WRONG: correct is false)
        System.out.println("-----------------");

        // // Most branches in one trace: pushes at i = 0, 1, 3, the ']' pop at i = 2, ')' skipped at
        // // i = 4 (the top is '{'), the '}' pop at i = 5, the ')' pop at i = 6 -> returns true
        // String s2 = "([]{)})";
        // System.out.println("Test 2: " + solution.isValid(s2));    // true  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // The same bug with another bracket type: ']' skipped at i = 1, '}' pops '{' at i = 2
        // String s3 = "{]}";
        // System.out.println("Test 3: " + solution.isValid(s3));    // true  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // "([)]" (Test 8, passes) plus one ')': ')' skipped at i = 2, ']' pops '[' at i = 3,
        // // and the extra ')' at i = 4 pops the '(' that made Test 8 return false
        // String s4 = "([)])";
        // System.out.println("Test 4: " + solution.isValid(s4));    // true  (WRONG: correct is false)
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: nothing is skipped
        // String s5 = "()";
        // System.out.println("Test 5: " + solution.isValid(s5));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 PASSES: nothing is skipped
        // String s6 = "()[]{}";
        // System.out.println("Test 6: " + solution.isValid(s6));    // true  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES even though the bug fires: ']' is skipped at i = 1, but '(' stays
        // // on the stack, so return stack.isEmpty() gives false
        // String s7 = "(]";
        // System.out.println("Test 7: " + solution.isValid(s7));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES even though the bug fires: ')' is skipped at i = 2, ']' pops '[' at i = 3, '(' stays
        // String s8 = "([)]";
        // System.out.println("Test 8: " + solution.isValid(s8));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: a closing bracket on an empty stack -> if(stack.isEmpty()) return false at i = 0
        // String s9 = "]";
        // System.out.println("Test 9: " + solution.isValid(s9));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: the stack empties at i = 1, then ')' at i = 2 -> if(stack.isEmpty()) return false
        // // (this input crashes WrongAttempt1)
        // String s10 = "())";
        // System.out.println("Test 10: " + solution.isValid(s10));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: opening brackets left over -> return stack.isEmpty() gives false
        // String s11 = "((";
        // System.out.println("Test 11: " + solution.isValid(s11));    // false  (correct)
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 1), but the loop never runs and the code returns true
        // String s12 = "";
        // System.out.println("Test 12: " + solution.isValid(s12));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input that PASSES: the stack grows to 3 and unwinds
        // String s13 = "{[()]}";
        // System.out.println("Test 13: " + solution.isValid(s13));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer input that FAILS: ']' skipped at i = 3 (the top is '('), then ')', ']', '}' close
        // // everything that is left
        // String s14 = "{[(])]}";
        // System.out.println("Test 14: " + solution.isValid(s14));    // true  (WRONG: correct is false)
        // System.out.println("-----------------");
    }
}
