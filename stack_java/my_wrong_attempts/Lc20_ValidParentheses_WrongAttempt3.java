// Run: java Lc20_ValidParentheses_WrongAttempt3.java

import java.util.*;

public class Lc20_ValidParentheses_WrongAttempt3 {

    // Print-only helper: shows each character with its index, e.g. [0]=(  [1]=),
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
    //  - Closing bracket whose partner is on top -> pop it; any other closing bracket -> return false.
    //  - At the end, s is valid only if no opening bracket is left on the stack.
    // Compared with WrongAttempt2, this adds `else { return false; }`, so a closing bracket that
    // meets the wrong opening bracket is no longer skipped.
    //
    // THE BUG: the push `if` and the closing checks are two separate statements, so an opening
    //   bracket is pushed AND then runs the closing checks. It matches none of them, and the new
    //   else returns false.
    //   In WrongAttempt2 an opening bracket went through these checks harmlessly, because with no
    //   else, "no check matched" meant "do nothing". The added else turns "no check matched" into
    //   return false, and an opening bracket can never match a closing check.
    //   Smallest failing input: s = "()".
    //     i = 0, c = '(': pushed -> stack ['(']. if(stack.isEmpty()) does not fire.
    //     Then the closing checks: c == ')', c == '}', c == ']' are all false -> else -> return false.
    //     The code returns false at i = 0, before it ever reads the ')', but the real answer is true.
    //   In short: every opening bracket ends the method with false, so the code returns false for
    //   every non-empty s.
    //
    // Why some tests still pass (only LeetCode example 3):
    //   - Every non-empty s returns false at i = 0: an opening first character hits the else (the
    //     bug), and a closing first character hits if(stack.isEmpty()) return false (correct).
    //     So every INVALID s gets the right answer, by accident: "(]" (LeetCode example 3) returns
    //     false at i = 0 because of the '(', before it ever reads the ']'.
    //   - The empty string returns true, because the loop never runs (outside LeetCode's constraints).
    //   The answer is wrong exactly for valid non-empty strings, e.g. "()" and "()[]{}" (LeetCode
    //   examples 1 and 2). In a sweep of every string of length 1 to 6 over the 6 brackets, 156 of
    //   55,986 fail: every valid one.
    //
    // Note: since every run returns at i = 0, the loop never gets past its first character, and the
    // three pop branches never run (checked on the same sweep). A closing bracket can only reach them
    // with a non-empty stack, which needs an earlier opening bracket, which already returned false.
    //
    // THE FIX: one line: continue; right after stack.push(c), so an opening bracket skips the checks:
    //     if(c == '(' || c == '{' || c == '['){
    //         stack.push(c);
    //         continue;
    //     }
    // Then only closing brackets reach the checks: empty stack -> false, partner on top -> pop, any
    // other top -> the else returns false (now correct: it only sees closing brackets).
    // Same effect: chain everything with else, i.e. `}else if(stack.isEmpty()){ return false; }else if(c == ')' ...`.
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
                // BUG: no continue; here, so an opening bracket goes on to the closing checks below,
                // whose else returns false. See THE FIX above.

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
                if(stack.isEmpty()) return false;

                // Print-only: warn before the checks when an opening bracket is about to run them
                if (c == '(' || c == '{' || c == '[') {
                    System.out.println("BUG AHEAD: '" + c + "' is an opening bracket (just pushed), but it still runs"
                            + " the closing checks below: they are a separate statement from the push if");
                    System.out.println("  c == ')', c == '}' and c == ']' are all false for '" + c
                            + "' -> the else will return false");
                }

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
                }else{
                    // Reached when every check above is false, in one of two situations:
                    //   c is an opening bracket: c == ')', c == '}', c == ']' are all false (THE BUG:
                    //   '(' is waiting for its partner, it is not a bad closing bracket), or
                    //   c is a closing bracket, but stack.peek() is not its partner (a right false).
                    //   The second never happens in practice: see the note in the header.
                    System.out.println("else");
                    if (c == '(' || c == '{' || c == '[') {
                        System.out.println("  c = '" + c + "' is an opening bracket: c == ')', c == '}', c == ']' are all false");
                        System.out.println("  WRONG: '" + c + "' was just pushed to wait for its partner;"
                                + " it is not a bad closing bracket");
                    } else {
                        System.out.println("  c = '" + c + "' is a closing bracket, but stack.peek() = '" + stack.peek()
                                + "' != '" + openFor(c) + "' -> wrong order -> invalid");
                    }
                    System.out.println("return false");
                    System.out.println("  stack at return: " + stackText(stack));
                    System.out.println("\nFinal result: false (what this wrong attempt returns)");
                    // Print-only: compare with the real answer
                    if (realAnswer(s)) {
                        System.out.println("  (check for the log) WRONG: the real answer is true");
                    } else {
                        System.out.println("  (check for the log) OK: the real answer is also false"
                                + " (by accident: this return did not look at why s is invalid)");
                    }
                    return false;
                }

                // (Never printed: every non-empty s returns at i = 0, see the note in the header.)
                System.out.println("End of i = " + i + ": stack: " + stackText(stack));
                i++;
            }

            // Print-only: why the for loop ended (only when s is empty: the loop never runs)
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

                if not stack: return False

                if c == ')' and stack[-1] == '(':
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
        // >>> SUGGESTED ORDER: 1, 2, 3, 4, 5, 6, 7, 8, 9 <<<

        // Best test to start with: the smallest failing input. At i = 0, '(' is pushed, then runs the
        // closing checks (BUG AHEAD), matches none, and the else returns false before ')' is read.
        // Test 1 hits: push, !stack.isEmpty() for an opening bracket, and the else with an opening c.
        // No single test reaches every branch: every non-empty s returns at i = 0, either through the
        // else (an opening first character, this test) or through if(stack.isEmpty()) return false
        // (a closing first character, Test 2). The pop branches never run on any input.
        String s1 = "()";
        System.out.println("Test 1: " + solution.isValid(s1));    // false  (WRONG: correct is true)
        System.out.println("-----------------");

        // // The other way to return: a closing first character -> if(stack.isEmpty()) return false at i = 0
        // String s2 = "]";
        // System.out.println("Test 2: " + solution.isValid(s2));    // false  (correct)
        // System.out.println("-----------------");

        // // LeetCode example 2 FAILS: returns false at i = 0 because of the first '('
        // String s3 = "()[]{}";
        // System.out.println("Test 3: " + solution.isValid(s3));    // false  (WRONG: correct is true)
        // System.out.println("-----------------");

        // // Nested, valid: returns false at i = 0 because of '{'
        // String s4 = "{[]}";
        // System.out.println("Test 4: " + solution.isValid(s4));    // false  (WRONG: correct is true)
        // System.out.println("-----------------");

        // // LeetCode example 3 PASSES by accident: returns false at i = 0 because of the '(',
        // // before it ever reads the ']'
        // String s5 = "(]";
        // System.out.println("Test 5: " + solution.isValid(s5));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES by accident: returns false at i = 0 because of the '(', not because of the wrong nesting
        // String s6 = "([)]";
        // System.out.println("Test 6: " + solution.isValid(s6));    // false  (correct)
        // System.out.println("-----------------");

        // // PASSES: ')' at i = 0 on an empty stack -> if(stack.isEmpty()) return false
        // String s7 = ")(";
        // System.out.println("Test 7: " + solution.isValid(s7));    // false  (correct)
        // System.out.println("-----------------");

        // // Outside LeetCode's constraints (length >= 1), but the loop never runs and the code returns true
        // String s8 = "";
        // System.out.println("Test 8: " + solution.isValid(s8));    // true  (correct)
        // System.out.println("-----------------");

        // // Longer valid input: still returns false at i = 0
        // String s9 = "([{}])[]{}";
        // System.out.println("Test 9: " + solution.isValid(s9));    // false  (WRONG: correct is true)
        // System.out.println("-----------------");
    }
}
