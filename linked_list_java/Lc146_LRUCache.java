// Run: java Lc146_LRUCache.java

import java.util.*;

public class Lc146_LRUCache {

    // Print-only: every box printed by printState starts at this column, so the boxes and
    // the pointer markers inside them line up from one print to the next.
    private static final int LABEL_WIDTH = 31;

    // Print-only helper: names a node for the log as key:val (e.g. 1:1), the two dummy nodes
    // as left and right, and a missing node as null.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String nodeName(Node node, Node left, Node right) {
        if (node == null) {
            return "null";
        }
        if (node == left) {
            return "left";
        }
        if (node == right) {
            return "right";
        }
        return node.key + ":" + node.val;
    }

    // Print-only helper: shows the cache's doubly linked list in a small box, from the left
    // dummy (least recently used side) to the right dummy (most recently used side), with an
    // optional marker under one node, then the hash map on the line below, e.g.
    //                                ┌────────────────────────────────┐
    //   list (key:val, LRU -> MRU):  │ left <-> 1:1 <-> 2:2 <-> right │
    //                                │          ↑                     │
    //                                │          lru                   │
    //                                └────────────────────────────────┘
    //   cache (key -> node): {1 -> 1:1, 2 -> 2:2}
    // It walks next from left to right, so call it only when every link is in place
    // (never halfway through remove or insert); then each next has a matching prev, so <-> is true.
    // name = null: no marker. A target that is not in the list is named below the box instead.
    // It does NOT take part in the solution logic; it only displays the state.
    private static void printState(Node left, Node right, Map<Integer, Node> cache,
                                   String name, Node target) {
        // Walk the list from left to right, remembering the column where the target starts
        StringBuilder text = new StringBuilder("left");
        int targetCol = -1;
        Node node = left;
        while (node != right && node != null) {
            node = node.next;
            text.append(" <-> ");
            if (node == target) {
                targetCol = text.length();
            }
            text.append(nodeName(node, left, right));
        }

        // Rows inside the box: the list, then (with a marker) the ↑ line and the name line
        List<String> rows = new ArrayList<>();
        rows.add(text.toString());
        if (name != null && targetCol >= 0) {
            rows.add(" ".repeat(targetCol) + "↑");
            rows.add(" ".repeat(targetCol) + name);
        }

        // The box is as wide as its widest row
        int inner = 0;
        for (int r = 0; r < rows.size(); r++) {
            inner = Math.max(inner, rows.get(r).length());
        }

        // Pad the label so the box always starts at column LABEL_WIDTH
        StringBuilder labelPad = new StringBuilder("  list (key:val, LRU -> MRU):");
        while (labelPad.length() < LABEL_WIDTH) {
            labelPad.append(' ');
        }
        String blankPad = " ".repeat(LABEL_WIDTH);

        System.out.println(blankPad + "┌" + "─".repeat(inner + 2) + "┐");
        for (int r = 0; r < rows.size(); r++) {
            String pad = r == 0 ? labelPad.toString() : blankPad;
            String row = rows.get(r);
            System.out.println(pad + "│ " + row + " ".repeat(inner - row.length()) + " │");
        }
        System.out.println(blankPad + "└" + "─".repeat(inner + 2) + "┘");
        if (name != null && targetCol < 0) {
            System.out.println("  (" + name + " = " + nodeName(target, left, right) + " is not in the list)");
        }

        // The hash map, one key -> node pair per entry
        // Java note: a HashMap does not keep insertion order. Small Integer keys happen to
        // come out in ascending order, which says nothing about how recently they were used.
        List<String> pairs = new ArrayList<>();
        for (Map.Entry<Integer, Node> entry : cache.entrySet()) {
            pairs.add(entry.getKey() + " -> " + nodeName(entry.getValue(), left, right));
        }
        System.out.println("  cache (key -> node): {" + String.join(", ", pairs) + "}");
    }

    // Print-only helper: printState with no marker.
    private static void printState(Node left, Node right, Map<Integer, Node> cache) {
        printState(left, right, cache, null, null);
    }

    // One node of the doubly linked list: a key, its value, and links both ways.
    static class Node {
        int key;
        int val;
        Node prev;
        Node next;

        Node(int key, int val) {
            // Python: self.key, self.val = key, val
            this.key = key;
            this.val = val;
            // Python: self.prev = self.next = None
            // Java note: object fields start as null in Java, so prev and next need no
            // assignment here.
        }
    }

    // LeetCode 146. LRU Cache
    // A cache holding at most capacity key -> value pairs. get(key) returns the value or -1,
    // put(key, value) adds or updates a pair, and when the cache is too full it drops the
    // Least Recently Used key. get and put must both run in O(1) time.
    //
    // In the comments and the log, a node is named key:val (node 1:1 holds key 1, value 1),
    // and the two dummy nodes are named left and right.
    //
    // Classic data-structure pattern: Hash Map + Doubly Linked List.
    //  - The doubly linked list keeps the nodes in order of use:
    //        left <-> least recently used <-> ... <-> most recently used <-> right
    //    left and right are dummy nodes that never hold a real key.
    //  - The hash map finds a key's node in O(1) time, without walking the list.
    //  - Using a key (get, or put) = remove its node from where it is, then insert it just
    //    before right. So the node just after left is always the least recently used one,
    //    the one to evict.
    // Why doubly linked: to remove a node you change the next of the node before it. With a
    // prev link, the node before is node.prev, found in O(1) (a singly linked list would have
    // to walk from the start to find it).
    // Why the dummies: every real node always has a node on both sides, so remove and insert
    // never need special cases for the first node, the last node, or an empty list.
    // Time: O(1) per get and put: one hash map lookup plus a fixed number of link changes.
    // Space: O(capacity): at most capacity + 1 nodes (for a moment, during put) and map entries.
    //
    // Java note: design problems have no Solution class. LeetCode asks for a class named
    // LRUCache, so LRUCache is the nested static class here.
    static class LRUCache {
        private int cap;
        // Maps each key to its node in the list.
        private Map<Integer, Node> cache;
        private Node left;
        private Node right;

        public LRUCache(int capacity) {
            System.out.println("\n=== LRUCache(capacity = " + capacity + ") ===");
            this.cap = capacity;
            System.out.println("this.cap = capacity");
            System.out.println("  the cache holds at most " + cap + " key(s)");

            // Python: self.cache = {}
            this.cache = new HashMap<>();
            System.out.println("this.cache = new HashMap<>()");
            System.out.println("  no keys yet");

            // Dummy nodes: left is before the least recently used node, right is after the
            // most recently used one. Their key and value (0, 0) are never read.
            // Python: self.left, self.right = Node(0, 0), Node(0, 0)
            this.left = new Node(0, 0);
            this.right = new Node(0, 0);
            System.out.println("this.left = new Node(0, 0)");
            System.out.println("this.right = new Node(0, 0)");
            System.out.println("  two dummy nodes that mark the ends of the list");

            // At first the two dummies point to each other: the list is empty.
            // Python: self.left.next, self.right.prev = self.right, self.left
            this.left.next = this.right;
            System.out.println("this.left.next = this.right");
            System.out.println("  left.next: null -> right");
            this.right.prev = this.left;
            System.out.println("this.right.prev = this.left");
            System.out.println("  right.prev: null -> left");
            printState(left, right, cache);
        }

        // Remove a node from the list by linking its two neighbours to each other:
        //     prev <-> node <-> nxt   becomes   prev <-> nxt
        // The node itself is not changed: its own prev and next still point at its old
        // neighbours, but no node in the list points to it any more.
        private void remove(Node node) {
            System.out.println("--- remove(node = " + nodeName(node, left, right) + ") ---");
            // Python: prev, nxt = node.prev, node.next
            Node prev = node.prev;
            System.out.println("Node prev = node.prev");
            System.out.println("  prev = " + nodeName(prev, left, right) + " (the node before it)");
            Node nxt = node.next;
            System.out.println("Node nxt = node.next");
            System.out.println("  nxt = " + nodeName(nxt, left, right) + " (the node after it)");

            // Python: prev.next, nxt.prev = nxt, prev
            prev.next = nxt;
            System.out.println("prev.next = nxt");
            // Before this line prev.next was node (node sits right after prev).
            System.out.println("  " + nodeName(prev, left, right) + ".next: " + nodeName(node, left, right)
                    + " -> " + nodeName(nxt, left, right) + " (going forwards, the list now skips "
                    + nodeName(node, left, right) + ")");
            nxt.prev = prev;
            System.out.println("nxt.prev = prev");
            // Before this line nxt.prev was node (node sits right before nxt).
            System.out.println("  " + nodeName(nxt, left, right) + ".prev: " + nodeName(node, left, right)
                    + " -> " + nodeName(prev, left, right) + " (going backwards, the list now skips "
                    + nodeName(node, left, right) + ")");
        }

        // Insert a node just before right: the most recently used end.
        private void insert(Node node) {
            System.out.println("--- insert(node = " + nodeName(node, left, right) + ") ---");
            // Python: prev, nxt = self.right.prev, self.right
            Node prev = right.prev;
            System.out.println("Node prev = right.prev");
            if (prev == left) {
                // Print-only: the list is empty
                System.out.println("  prev = left: the list is empty, so the node goes right after left");
            } else {
                // Print-only: prev is a real node
                System.out.println("  prev = " + nodeName(prev, left, right)
                        + ", the most recently used node so far");
            }
            Node nxt = right;
            System.out.println("Node nxt = right");
            System.out.println("  nxt = right, the dummy at the most recently used end");

            // Original code (chained assignment): prev.next = nxt.prev = node
            // Python assigns the targets of a chain from left to right, each one the same
            // value: first prev.next = node, then nxt.prev = node.
            // (Java would run a chain right to left, so it is split here in Python's order.)
            prev.next = node;
            System.out.println("prev.next = node");
            // Before this line prev.next was nxt (prev sat right before right).
            System.out.println("  " + nodeName(prev, left, right) + ".next: " + nodeName(nxt, left, right)
                    + " -> " + nodeName(node, left, right));
            nxt.prev = node;
            System.out.println("nxt.prev = node");
            // Before this line nxt.prev was prev.
            System.out.println("  right.prev: " + nodeName(prev, left, right) + " -> "
                    + nodeName(node, left, right));

            // Print-only: node's own links before they are set. A new node has null; a node
            // moved by get still has the links from where it was before remove.
            // The solution logic never reads these.
            Node nextBefore = node.next;
            Node prevBefore = node.prev;

            // Python: node.next, node.prev = nxt, prev
            node.next = nxt;
            System.out.println("node.next = nxt");
            System.out.println("  " + nodeName(node, left, right) + ".next: " + nodeName(nextBefore, left, right)
                    + " -> right");
            node.prev = prev;
            System.out.println("node.prev = prev");
            System.out.println("  " + nodeName(node, left, right) + ".prev: " + nodeName(prevBefore, left, right)
                    + " -> " + nodeName(prev, left, right));
            if (nextBefore == nxt && prevBefore == prev) {
                // Print-only: get moved the node that was already the most recently used
                System.out.println("  (the same links it had before remove: it was already the most"
                        + " recently used, so it is back in the same place)");
            } else if (nextBefore != null) {
                // Print-only: say where the overwritten links came from
                System.out.println("  (" + nodeName(nextBefore, left, right) + " and "
                        + nodeName(prevBefore, left, right) + " were left over from before remove;"
                        + " both links are now overwritten)");
            }
        }

        public int get(int key) {
            System.out.println("\n=== get(" + key + ") ===");
            printState(left, right, cache);

            if (cache.containsKey(key)) {
                System.out.println("cache.containsKey(key)");
                System.out.println("  key " + key + " is in the cache");

                // The key exists, so its node is found in O(1) time.
                Node node = cache.get(key);
                System.out.println("Node node = cache.get(key)");
                System.out.println("  node = " + nodeName(node, left, right));
                printState(left, right, cache, "node", node);

                // The key was just used, so it becomes the most recently used:
                // take its node out, then put it back at the right end.
                System.out.println("remove(node)");
                remove(node);
                printState(left, right, cache, "node", node);
                System.out.println("insert(node)");
                insert(node);
                System.out.println("  node " + nodeName(node, left, right)
                        + " is now the most recently used (the node just before right)");
                printState(left, right, cache, "node", node);

                System.out.println("return node.val");
                System.out.println("  get(" + key + ") returns " + node.val);
                return node.val;
            }

            // Print-only: the key is not in the cache (the if above was false)
            System.out.println("!cache.containsKey(key)");
            System.out.println("  key " + key + " is not in the cache: nothing moves");
            System.out.println("return -1");
            System.out.println("  get(" + key + ") returns -1");
            return -1;
        }

        public void put(int key, int value) {
            System.out.println("\n=== put(" + key + ", " + value + ") ===");
            printState(left, right, cache);

            // Print-only: the node the map holds for key before this put (null for a new key),
            // so the log can name the node that gets replaced. The solution logic never reads it.
            Node oldNode = cache.get(key);

            // Original-code quirk: for a key that is already there, the old node is removed
            // and a brand new node is created for it below. This is still correct: the old
            // node leaves the list here, and cache.put below makes the map point to the new
            // node, so nothing refers to the old node any more.
            // Usual interview form (reuse the node: change its value and move it):
            //     if (cache.containsKey(key)) {
            //         Node node = cache.get(key);
            //         node.val = value;
            //         remove(node);
            //         insert(node);
            //         return;
            //     }
            if (cache.containsKey(key)) {
                System.out.println("cache.containsKey(key)");
                System.out.println("  key " + key + " is already in the cache (node "
                        + nodeName(oldNode, left, right) + ") -> take its old node out of the list;"
                        + " a new node replaces it below");
                System.out.println("remove(cache.get(key))");
                remove(cache.get(key));
                printState(left, right, cache);
            } else {
                // Print-only: explain why there is no old node to remove
                System.out.println("!cache.containsKey(key)");
                System.out.println("  key " + key + " is new: no old node to remove");
            }

            // Create the node and store it in the hash map.
            // Java note: Map.put on a key that is already there replaces its value.
            // Python: self.cache[key] = Node(key, value)
            cache.put(key, new Node(key, value));
            System.out.println("cache.put(key, new Node(key, value))");
            if (oldNode != null) {
                // Print-only: the map entry was replaced
                System.out.println("  cache[" + key + "]: " + nodeName(oldNode, left, right) + " -> "
                        + nodeName(cache.get(key), left, right) + " (a new node; the old one is in"
                        + " neither the map nor the list now)");
            } else {
                // Print-only: a new map entry
                System.out.println("  cache[" + key + "] = new node " + nodeName(cache.get(key), left, right)
                        + " (in the map, not in the list yet)");
            }

            // A newly added or updated key is the most recently used.
            System.out.println("insert(cache.get(key))");
            insert(cache.get(key));
            printState(left, right, cache, "new node", cache.get(key));

            // One key too many: evict the least recently used one. The new node is never
            // evicted: it was just inserted at the right end, and capacity is at least 1,
            // so left.next is a different, older node.
            // (The list holds capacity + 1 nodes only between insert above and remove below.)
            if (cache.size() > cap) {
                System.out.println("cache.size() > cap");
                System.out.println("  cache.size() = " + cache.size() + " > cap = " + cap
                        + ": one key too many");

                // The node right after the left dummy is the least recently used one.
                Node lru = left.next;
                System.out.println("Node lru = left.next");
                System.out.println("  lru = " + nodeName(lru, left, right)
                        + ", the node right after left: the least recently used key");
                printState(left, right, cache, "lru", lru);

                System.out.println("remove(lru)");
                remove(lru);
                // Java note: lru.key is an int, so Java boxes it to an Integer and calls
                // Map.remove(Object key). (On a List<Integer>, remove(int) would remove by index.)
                // Python: del self.cache[lru.key]
                cache.remove(lru.key);
                System.out.println("cache.remove(lru.key)");
                System.out.println("  key " + lru.key + " is evicted: gone from both the list and the map");
            } else {
                // Print-only: explain why nothing is evicted
                System.out.println("cache.size() <= cap");
                System.out.println("  cache.size() = " + cache.size() + " <= cap = " + cap
                        + ": nothing to evict");
                if (oldNode != null) {
                    // Print-only: an update never grows the cache
                    System.out.println("  (updating key " + key + " replaced its map entry,"
                            + " so the size did not grow)");
                }
            }
            printState(left, right, cache);
        }
    }

    /*
    // Java Solution
    class Node {
        int key;
        int val;
        Node prev;
        Node next;

        Node(int key, int val) {
            this.key = key;
            this.val = val;
        }
    }

    class LRUCache {
        private int cap;
        private Map<Integer, Node> cache;
        private Node left;
        private Node right;

        public LRUCache(int capacity) {
            this.cap = capacity;
            this.cache = new HashMap<>();
            this.left = new Node(0, 0);
            this.right = new Node(0, 0);
            this.left.next = this.right;
            this.right.prev = this.left;
        }

        private void remove(Node node) {
            Node prev = node.prev;
            Node nxt = node.next;
            prev.next = nxt;
            nxt.prev = prev;
        }

        private void insert(Node node) {
            Node prev = right.prev;
            Node nxt = right;
            prev.next = node;
            nxt.prev = node;
            node.next = nxt;
            node.prev = prev;
        }

        public int get(int key) {
            if (cache.containsKey(key)) {
                Node node = cache.get(key);
                remove(node);
                insert(node);
                return node.val;
            }
            return -1;
        }

        public void put(int key, int value) {
            if (cache.containsKey(key)) {
                remove(cache.get(key));
            }
            cache.put(key, new Node(key, value));
            insert(cache.get(key));

            if (cache.size() > cap) {
                Node lru = left.next;
                remove(lru);
                cache.remove(lru.key);
            }
        }
    }
    */

    /*
    # Python Solution
    class Node:
        def __init__(self, key, val):
            self.key, self.val = key, val
            self.prev = self.next = None


    class LRUCache:
        def __init__(self, capacity: int):
            self.cap = capacity
            self.cache = {}
            self.left, self.right = Node(0, 0), Node(0, 0)
            self.left.next, self.right.prev = self.right, self.left

        def remove(self, node):
            prev, nxt = node.prev, node.next
            prev.next, nxt.prev = nxt, prev

        def insert(self, node):
            prev, nxt = self.right.prev, self.right
            prev.next = nxt.prev = node
            node.next, node.prev = nxt, prev

        def get(self, key: int) -> int:
            if key in self.cache:
                node = self.cache[key]
                self.remove(node)
                self.insert(node)
                return node.val
            return -1

        def put(self, key: int, value: int) -> None:
            if key in self.cache:
                self.remove(self.cache[key])
            self.cache[key] = Node(key, value)
            self.insert(self.cache[key])

            if len(self.cache) > self.cap:
                lru = self.left.next
                self.remove(lru)
                del self.cache[lru.key]
    */

    public static void main(String[] args) {
        // >>> SUGGESTED ORDER: 3, 2 (the rare update at full capacity), 1, 4 <<<

        // // Test 1 hits: put of a new key without eviction, put of a new key with eviction,
        // // get of a key that is there (its node moves to the most recently used end), and get of
        // // a key that is not there (-1).
        // // Not reached: put of a key that is already there (the update branch): Tests 2 and 4.
        // // LeetCode Example 1. get(1) makes key 1 the most recently used, so put(3) evicts key 2.
        // LRUCache lruCache1 = new LRUCache(2);
        // lruCache1.put(1, 1);
        // lruCache1.put(2, 2);
        // System.out.println("Test 1 get(1): " + lruCache1.get(1));    // 1
        // System.out.println("-----------------");
        // lruCache1.put(3, 3);    // evicts key 2
        // System.out.println("Test 1 get(2): " + lruCache1.get(2));    // -1
        // System.out.println("-----------------");
        // lruCache1.put(4, 4);    // evicts key 1
        // System.out.println("Test 1 get(1): " + lruCache1.get(1));    // -1
        // System.out.println("-----------------");
        // System.out.println("Test 1 get(3): " + lruCache1.get(3));    // 3
        // System.out.println("-----------------");
        // System.out.println("Test 1 get(4): " + lruCache1.get(4));    // 4
        // System.out.println("-----------------");

        // Rare branch: put of a key that is already there while the cache is full.
        // It fires only when the key is already in the map AND the map is at capacity.
        // It looks like it should evict (a put on a full cache), but it does not: cache.put
        // replaces the key's entry, so cache.size() stays at cap and cache.size() > cap is false.
        // The update also makes the key the most recently used, which changes which key the
        // next eviction drops. Ordinary puts use new keys and never reach it.

        // Best test to start with: the smallest test with both hard points of put.
        // put(1, 100) on a full cache: the old node 1:10 is removed, a new node 1:100 goes to the
        // most recently used end, cache.size() = 2 <= cap = 2 so nothing is evicted.
        // Then put(3, 30) evicts key 2, not key 1, because the update made key 1 more recent.
        LRUCache lruCache2 = new LRUCache(2);
        lruCache2.put(1, 10);
        lruCache2.put(2, 20);
        System.out.println("Test 2 get(1): " + lruCache2.get(1));    // 10
        System.out.println("-----------------");
        lruCache2.put(1, 100);
        System.out.println("Test 2 get(1): " + lruCache2.get(1));    // 100
        System.out.println("-----------------");
        lruCache2.put(3, 30);    // evicts key 2
        System.out.println("Test 2 get(2): " + lruCache2.get(2));    // -1
        System.out.println("-----------------");

        // // Capacity 1: the smallest eviction. put(2, 2) evicts key 1 at once.
        // LRUCache lruCache3 = new LRUCache(1);
        // lruCache3.put(1, 1);
        // lruCache3.put(2, 2);    // evicts key 1
        // System.out.println("Test 3 get(1): " + lruCache3.get(1));    // -1
        // System.out.println("-----------------");
        // System.out.println("Test 3 get(2): " + lruCache3.get(2));    // 2
        // System.out.println("-----------------");

        // // Edge cases: get on an empty cache (-1), get of the key that is already the most
        // // recently used (remove and insert put it back in the same place), and an update on a
        // // cache that is not full.
        // LRUCache lruCache4 = new LRUCache(2);
        // System.out.println("Test 4 get(1): " + lruCache4.get(1));    // -1
        // System.out.println("-----------------");
        // lruCache4.put(1, 1);
        // System.out.println("Test 4 get(1): " + lruCache4.get(1));    // 1
        // System.out.println("-----------------");
        // lruCache4.put(1, 5);
        // System.out.println("Test 4 get(1): " + lruCache4.get(1));    // 5
        // System.out.println("-----------------");
    }
}
