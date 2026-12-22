// Run: java Ds04_DequeAllInOne.java

import java.util.*;

/*
 * ONE DEQUE, ALL THE METHODS:  Deque<Integer> dq = new LinkedList<>();
 *
 * A Deque ("deck", Double-Ended QUEue) is a line that is open at BOTH ends.
 * Picture it like this, front on the left:
 *
 *        FRONT                         BACK
 *          v                             v
 *          [  10,   20,   30,   40,   50  ]
 *
 * The methods you know, and which end they touch:
 *
 *     FRONT end                              BACK end
 *     ---------------------------------      ---------------------------------
 *     push(x)   put x at the front           add(x)        put x at the back
 *     pop()     remove the front  (throws)   removeLast()  remove the back (throws)
 *     remove()  remove the front  (throws)   pollLast()    remove the back (null)
 *     removeFirst()  same as pop() and remove()
 *     poll()    remove the front  (null)     peekLast()    look at the back (null)
 *     peek()    look at the front (null)
 *
 *   -> push, pop, remove, poll, peek ALL work on the FRONT. Only add() works on the BACK.
 *   -> pop() and remove() are the same method under two names (both = removeFirst()).
 *   -> There is no popLast(). The back-end pop() is removeLast().
 *
 *   That is why:
 *     add + poll + peek   = a QUEUE   (in at the back, out at the front)
 *     push + pop + peek   = a STACK   (in at the front, out at the front)
 *   and peek() is "look at the front" in both. For a stack the front IS the top,
 *   because push() put the newest element there.
 *
 * CLASSIC peek(): in BOTH a stack and a queue, the classic "look" is peek().
 * It always means "who comes out NEXT?":
 *     stack: peek() = the TOP   = what pop()  would remove next
 *     queue: peek() = the FRONT = what poll() would remove next
 * peekLast() is NOT the classic queue look. It is not even on the Queue
 * interface (Queue<Integer> q; q.peekLast() is a compile error). A plain queue
 * never needs its back: the back is just whatever you added most recently.
 * peekLast() is a Deque-only method for when you work at BOTH ends (section 7).
 *
 * Looking at the END: there is no end(), top() or tail() in Java. Use peekLast().
 *
 * Every method also has a name that says the end out loud, which is easier to
 * read when you use both ends (LeetCode 239 Sliding Window Maximum does):
 *
 *     front: addFirst(x)   = push(x)          back: addLast(x) = add(x)
 *            removeFirst() = pop() = remove()       removeLast()
 *            pollFirst()   = poll()                 pollLast()
 *            peekFirst()   = peek()                 peekLast()
 *
 * Empty deque: the poll / peek family returns null. pop() and remove() throw
 * NoSuchElementException (so do removeFirst(), removeLast(), getFirst(), getLast()).
 *
 * Sections below:
 *   1. Queue style:  add / peek / poll
 *   2. Stack style:  push / peek / pop
 *   3. Looking at the END: peekLast()   (and why end() / top() / tail() don't exist)
 *   4. Both ends at once: addFirst / addLast / pollFirst / pollLast / peekFirst / peekLast
 *   5. remove() / removeFirst() / removeLast()   (and the remove(x) trap)
 *   6. Empty deque: who returns null, who throws
 *   7. Where both ends matter: LeetCode 239 Sliding Window Maximum
 */
public class Ds04_DequeAllInOne {

    // Print-only helper: shows the deque with its FRONT on the left, e.g.
    //   front -> [10, 20, 30] <- back
    // Java note: printing a LinkedList lists it front first.
    private static void show(String label, Deque<Integer> dq) {
        System.out.printf("  %-16s front -> %-20s <- back%n", label, dq);
    }

    // Print-only helper for section 6: the window nums[from..to] as text.
    private static String window(int[] nums, int from, int to) {
        return Arrays.toString(Arrays.copyOfRange(nums, from, to + 1));
    }

    // LeetCode 239 Sliding Window Maximum, the classic "monotonic deque".
    // dq holds INDEXES; their values go from biggest (front) to smallest (back).
    //   back end:  pollLast()  throws away smaller values that can never be a max,
    //              addLast(i)  adds the new index
    //   front end: pollFirst() drops an index that slid out of the window,
    //              peekFirst() is the index of the current max
    private static int[] maxSlidingWindow(int[] nums, int k) {
        Deque<Integer> dq = new LinkedList<>();
        int[] res = new int[nums.length - k + 1];
        for (int i = 0; i < nums.length; i++) {
            while (!dq.isEmpty() && nums[dq.peekLast()] < nums[i]) {
                dq.pollLast();
            }
            dq.addLast(i);
            if (dq.peekFirst() <= i - k) {
                dq.pollFirst();
            }
            if (i >= k - 1) {
                res[i - k + 1] = nums[dq.peekFirst()];
                System.out.printf("  i=%d  window %-13s dq (indexes) %-10s max = nums[%d] = %d%n",
                        i, window(nums, i - k + 1, i), dq, dq.peekFirst(), res[i - k + 1]);
            }
        }
        return res;
    }

    public static void main(String[] args) {
        System.out.println("=== 1. Queue style: add / peek / poll ===");
        System.out.println("  add() joins at the BACK, poll() leaves from the FRONT");
        Deque<Integer> dq = new LinkedList<>();
        dq.add(10);
        show("add(10)", dq);
        dq.add(20);
        show("add(20)", dq);
        dq.add(30);
        show("add(30)", dq);
        System.out.println("  peek()  = " + dq.peek() + "   (front)");
        System.out.println("  poll()  = " + dq.poll() + "   (front leaves: first in, first out)");
        show("after poll()", dq);

        System.out.println();
        System.out.println("=== 2. Stack style: push / peek / pop ===");
        System.out.println("  push() joins at the FRONT, pop() leaves from the FRONT");
        dq = new LinkedList<>();
        dq.push(10);
        show("push(10)", dq);
        dq.push(20);
        show("push(20)", dq);
        dq.push(30);
        show("push(30)", dq);
        System.out.println("  peek()  = " + dq.peek() + "   (front = top of the stack)");
        System.out.println("  pop()   = " + dq.pop() + "   (front leaves: last in, first out)");
        show("after pop()", dq);

        System.out.println();
        System.out.println("=== 3. Looking at the END: peekLast() ===");
        dq = new LinkedList<>();
        dq.add(10);
        dq.add(20);
        dq.add(30);
        show("", dq);
        System.out.println("  peek()      = " + dq.peek() + "   front");
        System.out.println("  peekFirst() = " + dq.peekFirst() + "   front (same as peek)");
        System.out.println("  peekLast()  = " + dq.peekLast() + "   BACK  <- this is the 'look at the end' you asked about");
        System.out.println("  getLast()   = " + dq.getLast() + "   BACK too, but throws when empty instead of returning null");
        // These do NOT exist. Uncommenting any line is a compile error:
        //   dq.end();     // cannot find symbol
        //   dq.top();     // cannot find symbol
        //   dq.tail();    // cannot find symbol
        System.out.println("  dq.end() / dq.top() / dq.tail()  -> compile error: no such methods in Java");
        System.out.println("  (top of a STACK = peek(), because push() puts things at the front)");
        System.out.println();
        System.out.println("  CLASSIC: peek() is the classic look for BOTH stack and queue = 'who comes out next?'");
        System.out.println("    stack: peek() = TOP   = what pop()  removes next");
        System.out.println("    queue: peek() = FRONT = what poll() removes next");
        System.out.println("  peekLast() is NOT the classic queue look: Queue<Integer> q; q.peekLast() -> compile error.");
        System.out.println("  It exists only on Deque, for problems that use BOTH ends (section 7).");
        // Proof that peekLast() is Deque-only. Uncommenting the second line is a compile error:
        //   Queue<Integer> q = new LinkedList<>();
        //   q.peekLast();   // cannot find symbol: Queue has peek(), not peekLast()

        System.out.println();
        System.out.println("=== 4. Both ends at once: the First / Last names ===");
        dq = new LinkedList<>();
        dq.addLast(20);
        show("addLast(20)", dq);
        dq.addLast(30);
        show("addLast(30)", dq);
        dq.addFirst(10);
        show("addFirst(10)", dq);
        dq.addLast(40);
        show("addLast(40)", dq);
        System.out.println("  peekFirst() = " + dq.peekFirst() + ",  peekLast() = " + dq.peekLast());
        System.out.println("  pollFirst() = " + dq.pollFirst());
        show("after pollFirst", dq);
        System.out.println("  pollLast()  = " + dq.pollLast());
        show("after pollLast", dq);

        System.out.println();
        System.out.println("=== 5. remove(), removeFirst() and removeLast() ===");
        dq = new LinkedList<>();
        dq.add(10);
        dq.add(20);
        dq.add(30);
        dq.add(40);
        dq.add(50);
        show("", dq);
        System.out.println("  remove()      = " + dq.remove() + "   FRONT (same as pop(), same as removeFirst())");
        show("after remove()", dq);
        System.out.println("  removeFirst() = " + dq.removeFirst() + "   FRONT (the name says the end out loud)");
        show("after removeFirst", dq);
        System.out.println("  removeLast()  = " + dq.removeLast() + "   BACK  (the 'popLast()' that Java doesn't have)");
        show("after removeLast", dq);
        System.out.println("  Difference from poll() / pollLast(): on an EMPTY deque these throw (section 6).");

        // Trap: remove() with NO argument removes the front. remove(x) WITH an argument
        // is a different method: it searches for the value x and removes its first
        // occurrence, wherever it is. It returns true / false, not the element.
        dq = new LinkedList<>();
        dq.add(10);
        dq.add(20);
        dq.add(30);
        show("", dq);
        System.out.println("  remove(20)   = " + dq.remove(20) + "   searched for the VALUE 20 and removed it");
        show("after remove(20)", dq);
        System.out.println("  remove(99)   = " + dq.remove(99) + "  99 is not there, nothing removed");
        // Extra trap: if dq were declared as LinkedList<Integer> (not Deque<Integer>),
        // remove(1) would mean "remove INDEX 1" (List's remove(int index)). Declared
        // as Deque<Integer>, remove(1) can only mean "remove the VALUE 1".

        System.out.println();
        System.out.println("=== 6. Empty deque: who returns null, who throws ===");
        dq = new LinkedList<>();
        show("", dq);
        System.out.println("  peek()      = " + dq.peek());
        System.out.println("  peekFirst() = " + dq.peekFirst());
        System.out.println("  peekLast()  = " + dq.peekLast());
        System.out.println("  poll()      = " + dq.poll());
        System.out.println("  pollFirst() = " + dq.pollFirst());
        System.out.println("  pollLast()  = " + dq.pollLast());
        try {
            dq.pop();
        } catch (NoSuchElementException e) {
            System.out.println("  pop()       -> THROWS NoSuchElementException");
        }
        try {
            dq.remove();
        } catch (NoSuchElementException e) {
            System.out.println("  remove()    -> THROWS NoSuchElementException");
        }
        try {
            dq.removeFirst();
        } catch (NoSuchElementException e) {
            System.out.println("  removeFirst()-> THROWS NoSuchElementException");
        }
        try {
            dq.removeLast();
        } catch (NoSuchElementException e) {
            System.out.println("  removeLast()-> THROWS NoSuchElementException");
        }
        try {
            dq.getLast();
        } catch (NoSuchElementException e) {
            System.out.println("  getLast()   -> THROWS NoSuchElementException");
        }
        System.out.println("  Rule: peek* / poll* return null; pop / get* / remove* throw.");

        System.out.println();
        System.out.println("=== 7. Where both ends matter: LeetCode 239 Sliding Window Maximum ===");
        int[] nums = {1, 3, -1, -3, 5, 3, 6, 7};
        int k = 3;
        System.out.println("  nums = " + Arrays.toString(nums) + ", k = " + k);
        int[] res = maxSlidingWindow(nums, k);
        System.out.println("  result = " + Arrays.toString(res));   // expected [3, 3, 5, 5, 6, 7]
    }
}
