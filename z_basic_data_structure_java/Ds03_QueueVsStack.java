// Run: java Ds03_QueueVsStack.java

import java.util.*;

/*
 * CHEAT SHEET: Queue vs Stack in Java (both built on ArrayDeque or LinkedList)
 *
 *                     QUEUE (FIFO)                     STACK (LIFO)
 *   declare           Queue<Integer> q                 Deque<Integer> stack
 *                       = new ArrayDeque<>();            = new ArrayDeque<>();
 *                       = new LinkedList<>();            = new LinkedList<>();
 *   put in            q.add(x)      -> at the BACK     stack.push(x)  -> on the TOP
 *   take out          q.poll()      <- from the FRONT  stack.pop()    <- from the TOP
 *   look              q.peek()      the FRONT          stack.peek()   the TOP
 *   empty: take out   poll() returns null              pop() THROWS NoSuchElementException
 *   empty: look       peek() returns null              peek() returns null
 *   loop              while (!q.isEmpty())             while (!stack.isEmpty())
 *
 *   ArrayDeque vs LinkedList: same methods, same results. The only difference you
 *   will hit is that ArrayDeque refuses null elements (see Ds01 section 4).
 *
 *   peek() is the same idea in both: "who comes out next?"
 *     queue: peek() = what poll() would return
 *     stack: peek() = what pop()  would return
 *
 * Sections below:
 *   1. Same input, opposite output order
 *   2. peek() always shows the next one out
 *   3. Trap: mixing push() and add() on one Deque
 *   4. Why declare the queue as Queue, not Deque
 */
public class Ds03_QueueVsStack {

    // Print-only helpers: show each structure with its "next out" end on the LEFT.
    private static void showQueue(String label, Queue<Integer> q) {
        System.out.printf("  %-14s queue: front -> %-12s <- back%n", label, q);
    }

    private static void showStack(String label, Deque<Integer> stack) {
        System.out.printf("  %-14s stack: top   -> %-12s <- bottom%n", label, stack);
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Same input, opposite output order ===");
        Queue<Integer> q = new ArrayDeque<>();
        Deque<Integer> stack = new ArrayDeque<>();
        for (int x = 1; x <= 3; x++) {
            q.add(x);
            stack.push(x);
            showQueue("add(" + x + ")", q);
            showStack("push(" + x + ")", stack);
        }
        List<Integer> queueOut = new ArrayList<>();
        List<Integer> stackOut = new ArrayList<>();
        while (!q.isEmpty()) {
            queueOut.add(q.poll());
        }
        while (!stack.isEmpty()) {
            stackOut.add(stack.pop());
        }
        System.out.println("  put in 1, 2, 3");
        System.out.println("  queue poll() order: " + queueOut + "   first in, first out");
        System.out.println("  stack pop()  order: " + stackOut + "   last in, first out");

        System.out.println();
        System.out.println("=== 2. peek() always shows the next one out ===");
        q.add(1);
        q.add(2);
        q.add(3);
        stack.push(1);
        stack.push(2);
        stack.push(3);
        showQueue("", q);
        showStack("", stack);
        System.out.println("  queue: peek() = " + q.peek() + ", then poll() = " + q.poll());
        System.out.println("  stack: peek() = " + stack.peek() + ", then pop()  = " + stack.pop());

        System.out.println();
        System.out.println("=== 3. Trap: mixing push() and add() on one Deque ===");
        // A Deque is open at BOTH ends, so it has queue methods AND stack methods.
        // All of these work on the FRONT:  pop(), poll(), peek()
        // Only the two "put in" methods differ:
        //   push(x) puts x at the FRONT  (stack style)
        //   add(x)  puts x at the BACK   (queue style)
        // Mix them and the order stops making sense.
        Deque<Integer> mixed = new ArrayDeque<>();
        mixed.push(1);
        System.out.printf("  %-10s front -> %s <- back%n", "push(1)", mixed);
        mixed.add(2);
        System.out.printf("  %-10s front -> %s <- back   (2 went to the BACK)%n", "add(2)", mixed);
        mixed.push(3);
        System.out.printf("  %-10s front -> %s <- back   (3 went to the FRONT)%n", "push(3)", mixed);
        System.out.println("  pop() = " + mixed.pop() + ", pop() = " + mixed.pop() + ", pop() = " + mixed.pop()
                + "   -> neither stack order nor queue order");
        System.out.println("  Rule: a stack uses only push / pop / peek; a queue uses only add / poll / peek.");

        System.out.println();
        System.out.println("=== 4. Why declare the queue as Queue, not Deque ===");
        // With 'Queue<Integer> q', the compiler only lets you call queue methods.
        // q.push(5) or q.pop() is a compile error, so the trap in section 3 can't happen.
        // A stack has no Stack interface of its own, so it is declared as Deque.
        //
        //     Queue<Integer> q = new ArrayDeque<>();
        //     q.push(5);    // compile error: cannot find symbol push(int)
        //
        System.out.println("  Queue<Integer> q = new ArrayDeque<>();  q.push(5);  -> compile error");
        System.out.println("  So declaring it as Queue stops you from using a stack method by accident.");
    }
}
