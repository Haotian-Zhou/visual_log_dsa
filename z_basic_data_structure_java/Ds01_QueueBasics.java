// Run: java Ds01_QueueBasics.java

import java.util.*;

/*
 * QUEUE = First In, First Out (FIFO). Think of a line at a coffee shop:
 * people join at the BACK and leave from the FRONT.
 *
 *     Queue<Integer> q = new ArrayDeque<>();   // the usual choice
 *     Queue<Integer> q = new LinkedList<>();   // also fine: same methods, same results
 *
 *     q.add(x)      put x at the BACK of the line
 *     q.poll()      remove and return the FRONT      (empty queue -> returns null)
 *     q.peek()      look at the FRONT, don't remove   (empty queue -> returns null)
 *     q.isEmpty()   true if the line is empty         <- every BFS loop uses this
 *     q.size()      how many are in the line          <- level-by-level BFS uses this
 *
 * You will also see q.offer(x) in LeetCode code. For ArrayDeque and LinkedList,
 * offer(x) and add(x) do exactly the same thing, so pick one and stick with it.
 *
 * Sections below:
 *   1. Queue with ArrayDeque: add / peek / poll, step by step
 *   2. Queue with LinkedList: the same steps, the same output
 *   3. The BFS loop pattern (isEmpty + size + poll + add)
 *   4. The ONE real difference: null elements
 *   5. Trap: int x = q.poll() on an empty queue
 */
public class Ds01_QueueBasics {

    // Print-only helper: shows the queue with its front on the LEFT, e.g.
    //   front -> [1, 2, 3] <- back
    // Java note: printing an ArrayDeque or LinkedList lists it front first.
    private static void show(String label, Queue<Integer> q) {
        System.out.printf("  %-22s front -> %s <- back%n", label, q);
    }

    // Runs the same steps on whichever queue it is given, so sections 1 and 2
    // can show that ArrayDeque and LinkedList behave the same way.
    private static void demoQueue(Queue<Integer> q) {
        show("start", q);

        q.add(1);
        show("add(1)", q);
        q.add(2);
        show("add(2)", q);
        q.add(3);
        show("add(3)", q);

        // peek() looks at the front but leaves it there
        System.out.println("  peek()  returns " + q.peek() + "   (front, still in the queue)");
        show("after peek()", q);

        // poll() takes the front out
        System.out.println("  poll()  returns " + q.poll() + "   (1 came in first, so 1 leaves first)");
        show("after poll()", q);

        q.add(4);
        show("add(4)", q);

        System.out.println("  poll()  returns " + q.poll());
        System.out.println("  poll()  returns " + q.poll());
        System.out.println("  poll()  returns " + q.poll());
        show("after 3 polls", q);

        // Empty queue: poll() and peek() do NOT crash, they return null
        System.out.println("  isEmpty() = " + q.isEmpty() + ", size() = " + q.size());
        System.out.println("  peek()  on empty returns " + q.peek());
        System.out.println("  poll()  on empty returns " + q.poll());
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Queue<Integer> q = new ArrayDeque<>(); ===");
        Queue<Integer> q1 = new ArrayDeque<>();
        demoQueue(q1);

        System.out.println();
        System.out.println("=== 2. Queue<Integer> q = new LinkedList<>(); ===");
        System.out.println("  (same steps as section 1: the output is identical)");
        Queue<Integer> q2 = new LinkedList<>();
        demoQueue(q2);

        System.out.println();
        System.out.println("=== 3. The BFS loop pattern ===");
        // A toy BFS with no tree class: start at 1, and each number n has
        // "children" 2n and 2n + 1 while they stay <= 7. That is the tree
        //            1
        //          2   3
        //         4 5 6 7
        // The loop below is the exact shape of LeetCode 102 (level order traversal).
        Queue<Integer> q = new ArrayDeque<>();
        q.add(1);
        int level = 0;
        while (!q.isEmpty()) {                 // keep going until the line is empty
            int size = q.size();               // how many are on THIS level, fixed before the loop
            List<Integer> thisLevel = new ArrayList<>();
            show("level " + level + " starts", q);
            for (int i = 0; i < size; i++) {
                int n = q.poll();              // safe: the queue is not empty here
                thisLevel.add(n);
                if (2 * n <= 7) {
                    q.add(2 * n);              // children go to the BACK,
                }
                if (2 * n + 1 <= 7) {
                    q.add(2 * n + 1);          // so they wait behind this level
                }
            }
            System.out.println("  level " + level + " = " + thisLevel);
            level++;
        }

        System.out.println();
        System.out.println("=== 4. The ONE real difference: null ===");
        // In tree BFS you may be tempted to write q.add(node.left) without checking
        // for null. LinkedList accepts null; ArrayDeque throws.
        Queue<Integer> linked = new LinkedList<>();
        linked.add(null);
        System.out.println("  LinkedList.add(null) works:  " + linked);
        Queue<Integer> array = new ArrayDeque<>();
        try {
            array.add(null);
        } catch (NullPointerException e) {
            System.out.println("  ArrayDeque.add(null) throws: NullPointerException");
        }
        System.out.println("  Rule: with ArrayDeque, check 'if (node.left != null)' before adding.");

        System.out.println();
        System.out.println("=== 5. Trap: int x = q.poll() on an empty queue ===");
        Queue<Integer> empty = new ArrayDeque<>();
        Integer boxed = empty.poll();          // fine: an Integer can hold null
        System.out.println("  Integer x = q.poll()  ->  x = " + boxed);
        try {
            int x = empty.poll();              // null cannot become an int
            System.out.println("  never printed " + x);
        } catch (NullPointerException e) {
            System.out.println("  int x = q.poll()      ->  NullPointerException (null can't be an int)");
        }
        System.out.println("  Rule: check !q.isEmpty() before polling into an int.");
    }
}
