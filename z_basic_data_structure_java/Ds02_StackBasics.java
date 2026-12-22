// Run: java Ds02_StackBasics.java

import java.util.*;

/*
 * STACK = Last In, First Out (LIFO). Think of a pile of plates:
 * you put a plate on TOP and you take a plate off the TOP.
 *
 *     Deque<Integer> stack = new ArrayDeque<>();   // the usual choice
 *     Deque<Integer> stack = new LinkedList<>();   // also fine: same methods, same results
 *
 *     stack.push(x)    put x on TOP
 *     stack.pop()      remove and return the TOP      (empty stack -> THROWS NoSuchElementException)
 *     stack.peek()     look at the TOP, don't remove   (empty stack -> returns null)
 *     stack.isEmpty()  true if there are no plates     <- check this before pop()
 *     stack.size()     how many plates
 *
 * Why Deque and not the Stack class? Java has an old class Stack<Integer> with the
 * same push / pop / peek, but its own docs say to use Deque instead. Interviewers
 * accept either; Deque + ArrayDeque is the modern answer.
 *
 * Sections below:
 *   1. Stack with ArrayDeque: push / peek / pop, step by step
 *   2. Stack with LinkedList: the same steps, the same output
 *   3. The usual pattern: Valid Parentheses (LeetCode 20)
 *   4. Trap: comparing two peek() values with ==
 */
public class Ds02_StackBasics {

    // Print-only helper: shows the stack with its TOP on the LEFT, e.g.
    //   top -> [3, 2, 1] <- bottom
    // Java note: push(x) puts x at the FRONT of the deque, and printing a deque
    // lists it front first, so the top of the stack is printed first.
    // (This surprises people: the last number pushed shows up on the left.)
    private static void show(String label, Deque<Integer> stack) {
        System.out.printf("  %-22s top -> %s <- bottom%n", label, stack);
    }

    // Runs the same steps on whichever stack it is given, so sections 1 and 2
    // can show that ArrayDeque and LinkedList behave the same way.
    private static void demoStack(Deque<Integer> stack) {
        show("start", stack);

        stack.push(1);
        show("push(1)", stack);
        stack.push(2);
        show("push(2)", stack);
        stack.push(3);
        show("push(3)", stack);

        // peek() looks at the top but leaves it there
        System.out.println("  peek()  returns " + stack.peek() + "   (top, still on the stack)");
        show("after peek()", stack);

        // pop() takes the top off
        System.out.println("  pop()   returns " + stack.pop() + "   (3 went in last, so 3 comes out first)");
        show("after pop()", stack);

        stack.push(4);
        show("push(4)", stack);

        System.out.println("  pop()   returns " + stack.pop());
        System.out.println("  pop()   returns " + stack.pop());
        System.out.println("  pop()   returns " + stack.pop());
        show("after 3 pops", stack);

        // Empty stack: peek() returns null, but pop() CRASHES
        System.out.println("  isEmpty() = " + stack.isEmpty() + ", size() = " + stack.size());
        System.out.println("  peek()  on empty returns " + stack.peek());
        try {
            stack.pop();
        } catch (NoSuchElementException e) {
            System.out.println("  pop()   on empty THROWS NoSuchElementException");
        }
    }

    // LeetCode 20 Valid Parentheses: the classic push / pop / isEmpty pattern.
    // Every opening bracket is pushed; every closing bracket must match the top.
    private static boolean isValid(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(' || c == '[' || c == '{') {
                stack.push(c);
            } else {
                // isEmpty() first: pop() on an empty stack would throw
                if (stack.isEmpty()) {
                    return false;
                }
                char open = stack.pop();
                if ((c == ')' && open != '(') || (c == ']' && open != '[') || (c == '}' && open != '{')) {
                    return false;
                }
            }
        }
        return stack.isEmpty();     // leftover opening brackets mean it's invalid
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Deque<Integer> stack = new ArrayDeque<>(); ===");
        Deque<Integer> stack1 = new ArrayDeque<>();
        demoStack(stack1);

        System.out.println();
        System.out.println("=== 2. Deque<Integer> stack = new LinkedList<>(); ===");
        System.out.println("  (same steps as section 1: the output is identical)");
        Deque<Integer> stack2 = new LinkedList<>();
        demoStack(stack2);

        System.out.println();
        System.out.println("=== 3. The usual pattern: Valid Parentheses (LeetCode 20) ===");
        for (String s : new String[] {"([]{})", "([)]", "((", ")"}) {
            System.out.printf("  isValid(\"%s\") = %s%n", s, isValid(s));
        }

        System.out.println();
        System.out.println("=== 4. Trap: comparing two peek() values with == ===");
        // peek() and pop() return Integer (an object), not int. == on two Integer
        // objects compares whether they are the SAME object, not the same number.
        // Java reuses objects only for -128..127, so small numbers seem to work and
        // big ones fail. This bites people in LeetCode 155 (Min Stack).
        Deque<Integer> a = new ArrayDeque<>();
        Deque<Integer> b = new ArrayDeque<>();
        a.push(100);
        b.push(100);
        System.out.println("  both peek() = 100:   a.peek() == b.peek()      -> " + (a.peek() == b.peek()));
        a.push(1000);
        b.push(1000);
        System.out.println("  both peek() = 1000:  a.peek() == b.peek()      -> " + (a.peek() == b.peek()) + "   <- wrong!");
        System.out.println("  both peek() = 1000:  a.peek().equals(b.peek()) -> " + a.peek().equals(b.peek()));
        int top = a.peek();     // unboxed to an int
        System.out.println("  int top = a.peek();  top == b.peek()           -> " + (top == b.peek())
                + "   (one side is an int, so Java compares numbers)");
        System.out.println("  Rule: use .equals(), or store one side in an int first.");
    }
}
