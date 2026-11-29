// Run: java Lc155_MinStack.java

import java.util.*;

public class Lc155_MinStack {

    // LeetCode 155. Min Stack
    // Design a stack that supports push, pop, top and getMin, each in O(1) time.
    // Java note: design problems have no Solution class. LeetCode asks for a class named
    // MinStack, so MinStack is the nested static class here.
    static class MinStack {

        // Classic pattern: Auxiliary Min Stack (a second stack of running minimums).
        // 1) stack holds the real values.
        // 2) minStack grows and shrinks together with stack. Each entry in minStack is the
        //    minimum of stack from the bottom up to that same level.
        // 3) So the top of minStack is always the minimum of everything currently in stack.
        // Why it works: a stack only changes at the top. When the top value is popped, the
        // minimum of the values below it was already saved one level down in minStack,
        // so nothing has to be searched or recomputed.
        // Time: O(1) for every method: each one does a fixed number of push/pop/peek calls.
        // Space: O(n): minStack stores one extra number for every value in stack.

        // Java note: ArrayDeque is the recommended stack in Java. The old Stack class
        // is synchronized (slower) and extends Vector, so it is avoided.
        // Java note: collections hold Integer (the boxed type), not int.
        // Java note: the Python names are self.stack and self.min_stack. Java fields use
        // camelCase, so min_stack becomes minStack.
        private Deque<Integer> stack;
        private Deque<Integer> minStack;

        public MinStack() {
            stack = new ArrayDeque<>();
            minStack = new ArrayDeque<>();

            System.out.println("\n=== MinStack() ===");
            // Java note: push adds to the front of an ArrayDeque, so printing it shows the top first.
            // A Python list prints the other way round (bottom first, top last).
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);
        }

        public void push(int value) {
            System.out.println("\n=== push(" + value + ") ===");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            // Always put the real value on the main stack.
            // Python: self.stack.append(value)
            stack.push(value);
            System.out.println("stack.push(value)");
            System.out.println("  added " + value + " on top of stack");
            System.out.println("  stack (top first): " + stack);

            // Work out the minimum of the stack now that value is on top.
            // Java note: val is declared before the if so both branches can set it,
            // like the Python variable that both branches assign.
            int val;
            // Python: if self.min_stack:
            if (!minStack.isEmpty()) {
                // There are older values: the new minimum is the smaller of value and the
                // minimum of everything below it, which is the top of minStack.
                System.out.println("!minStack.isEmpty()");
                // Python: val = min(value, self.min_stack[-1])
                // Java note: peek() returns an Integer; Math.min unboxes it to int.
                val = Math.min(value, minStack.peek());
                System.out.println("val = Math.min(value, minStack.peek())");
                System.out.println("  min(" + value + ", " + minStack.peek() + ") = " + val);
                // Print-only: explain whether value became the new minimum
                if (value < minStack.peek()) {
                    System.out.println("  " + value + " is smaller than the old minimum " + minStack.peek()
                            + " -> " + value + " is the new minimum");
                } else {
                    System.out.println("  " + value + " is not smaller than the old minimum " + minStack.peek()
                            + " -> the minimum stays " + val);
                }
            } else {
                // The stack was empty before this push, so value is the only value
                // and therefore the minimum.
                System.out.println("minStack.isEmpty()");
                val = value;
                System.out.println("val = value");
                System.out.println("  stack had no other values -> " + value + " is the minimum");
            }

            // Save the minimum for this level, so minStack stays the same height as stack.
            // Python: self.min_stack.append(val)
            minStack.push(val);
            System.out.println("minStack.push(val)");
            System.out.println("  saved " + val + " as the minimum for this level ("
                    + stack.size() + " value(s) in stack)");
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            System.out.println("after push(" + value + "):");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);
        }

        public void pop() {
            System.out.println("\n=== pop() ===");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            // Remove the top from both stacks, so they stay the same height.
            // The minimum of the values that are left is then the new top of minStack.
            // LeetCode guarantees pop, top and getMin are only called on a non-empty stack.
            // Print-only: the values about to be removed, so the log can show them
            int removedValue = stack.peek();
            int removedMin = minStack.peek();

            // Java note: pop() also returns the removed value; like the Python, it is not used.
            stack.pop();
            System.out.println("stack.pop()");
            System.out.println("  removed the top value " + removedValue);
            System.out.println("  stack (top first): " + stack);

            minStack.pop();
            System.out.println("minStack.pop()");
            System.out.println("  removed the minimum saved for that level (" + removedMin + ")");
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            System.out.println("after pop():");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);
            // Print-only: say what the minimum is now
            if (minStack.isEmpty()) {
                System.out.println("  stack is empty -> no minimum until the next push");
            } else {
                System.out.println("  minimum is now " + minStack.peek());
            }
        }

        public int top() {
            System.out.println("\n=== top() ===");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            // The top of the main stack is the last value pushed.
            // Python: return self.stack[-1]
            // Java note: in a Python list the top is the last item [-1]. ArrayDeque.push adds
            // to the front, so here the top is peek() (the first item).
            // Java note: peek() returns an Integer; returning it from an int method unboxes it.
            // On an empty stack peek() returns null and unboxing it would throw a
            // NullPointerException, but LeetCode never calls top() on an empty stack.
            System.out.println("return stack.peek()");
            System.out.println("  top of stack is " + stack.peek() + " (the last value pushed)");
            return stack.peek();
        }

        public int getMin() {
            System.out.println("\n=== getMin() ===");
            System.out.println("  stack (top first): " + stack);
            System.out.println("  minStack (minimum at each level, top first): " + minStack);

            // The top of minStack is the minimum of every value currently in stack,
            // so no search through stack is needed.
            // Python: return self.min_stack[-1]
            System.out.println("return minStack.peek()");
            System.out.println("  top of minStack is " + minStack.peek()
                    + " -> the smallest value in " + stack);
            return minStack.peek();
        }
    }

    /*
    # Python Solution
    class MinStack:

        def __init__(self):
            self.stack = []
            self.min_stack = []

        def push(self, value: int) -> None:
            self.stack.append(value)
            if self.min_stack:
                val = min(value, self.min_stack[-1])
            else:
                val = value
            self.min_stack.append(val)

        def pop(self) -> None:
            self.stack.pop()
            self.min_stack.pop()

        def top(self) -> int:
            return self.stack[-1]

        def getMin(self) -> int:
            return self.min_stack[-1]
    */

    public static void main(String[] args) {
        // Test 1 (LeetCode example) hits every branch: push onto an empty minStack,
        // push a value that is not smaller than the minimum (0 after -2),
        // push a new smaller minimum (-3), getMin, pop (minimum goes back to -2), top.
        MinStack minStack1 = new MinStack();
        minStack1.push(-2);
        minStack1.push(0);
        minStack1.push(-3);
        System.out.println("Test 1 getMin(): " + minStack1.getMin());    // -3
        minStack1.pop();
        System.out.println("Test 1 top(): " + minStack1.top());    // 0
        System.out.println("Test 1 getMin(): " + minStack1.getMin());    // -2
        System.out.println("-----------------");

        // // Duplicate minimum: popping one 0 must leave the other 0 as the minimum
        // MinStack minStack2 = new MinStack();
        // minStack2.push(0);
        // minStack2.push(1);
        // minStack2.push(0);
        // System.out.println("Test 2 getMin(): " + minStack2.getMin());    // 0
        // minStack2.pop();
        // System.out.println("Test 2 getMin(): " + minStack2.getMin());    // 0
        // System.out.println("-----------------");

        // // Pop until empty, then push again: minStack is empty again, so the else branch runs
        // MinStack minStack3 = new MinStack();
        // minStack3.push(5);
        // minStack3.push(3);
        // minStack3.pop();
        // minStack3.pop();
        // minStack3.push(7);
        // System.out.println("Test 3 getMin(): " + minStack3.getMin());    // 7
        // System.out.println("Test 3 top(): " + minStack3.top());    // 7
        // System.out.println("-----------------");

        // // int limits: values go from -2^31 to 2^31 - 1, so int is enough (no sums are computed)
        // MinStack minStack4 = new MinStack();
        // minStack4.push(2147483647);
        // minStack4.push(-2147483648);
        // System.out.println("Test 4 getMin(): " + minStack4.getMin());    // -2147483648
        // minStack4.pop();
        // System.out.println("Test 4 getMin(): " + minStack4.getMin());    // 2147483647
        // System.out.println("-----------------");
    }
}
