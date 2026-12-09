// Run: java Lc981_TimeBasedKeyValueStore.java

import java.util.*;

public class Lc981_TimeBasedKeyValueStore {

    // Print-only helper: shows each stored [value, timestamp] with its index,
    // e.g. [0]=[bar, 1]  [1]=[bar2, 4], so l, r and m can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but for a List of Pair.)
    private static String indexedView(List<Pair> values) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < values.size(); k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + values.get(k));
        }
        return view.toString();
    }

    // One stored entry: the value and the time it was set.
    // Python: self.store[key].append([value, timestamp])
    // Java note: Python keeps [value, timestamp] as a 2-item list holding a str and an int. A Java
    // List holds one type only, so this small record names the two fields instead:
    // values[m][0] -> values.get(m).value(), values[m][1] -> values.get(m).timestamp().
    // Java note: a record (Java 16+) is a short class whose constructor, getters, equals and
    // hashCode are written for you. AbstractMap.SimpleEntry<String, Integer> would also work.
    //
    // ======================= Equivalent class: what the record writes for you =======================
    // The one line  record Pair(String value, int timestamp) {}  is the same as writing this class:
    //
    //     static final class Pair {                  // a record is final: no subclasses
    //         private final String value;            // every field is private final: set once,
    //         private final int timestamp;           // never changed
    //
    //         Pair(String value, int timestamp) {    // constructor with every field, in order
    //             this.value = value;
    //             this.timestamp = timestamp;
    //         }
    //
    //         public String value() { return value; }        // getters named like the fields,
    //         public int timestamp() { return timestamp; }   // with no "get" prefix
    //
    //         // + equals(), hashCode() and toString(), all built from the two fields
    //     }
    //
    // The classic generic Pair below works the same way in this solution (store two values, read
    // them back), but it is not identical:
    //
    //     private static class Pair<K, V> {
    //         private final K key;
    //         private final V value;
    //         public Pair(K key, V value) { this.key = key; this.value = value; }
    //         public K getKey() { return key; }
    //         public V getValue() { return value; }
    //     }
    //
    //  - Types: it is generic, so here it would be Pair<String, Integer>, and the timestamp is a
    //    boxed Integer, not an int.
    //  - Names: getKey() / getValue() instead of value() / timestamp(). Here getKey() would return
    //    the value and getValue() the timestamp, which is easy to mix up:
    //        values.get(m).timestamp() <= timestamp   ->   values.get(m).getValue() <= timestamp
    //        res = values.get(m).value()              ->   res = values.get(m).getKey()
    //  - No equals / hashCode / toString: two Pairs with the same fields are not equals(), and
    //    printing one shows something like Pair@1b6d3586. This solution never compares or hashes
    //    a Pair, so that does not change the answer.
    // ===================================================================================================
    record Pair(String value, int timestamp) {
        // Print-only: shows the entry like the Python list, e.g. [bar, 1], instead of the
        // default Pair[value=bar, timestamp=1]. The solution logic never calls it.
        @Override
        public String toString() {
            return "[" + value + ", " + timestamp + "]";
        }
    }

    // LeetCode 981. Time Based Key-Value Store
    // Store several values per key, each with the time it was set. get(key, timestamp) returns the
    // value set at the largest time <= timestamp, or "" if there is none.
    static class TimeMap {

        // Classic algorithm: Binary Search for the last entry <= target (a "floor" search).
        // Main idea: set() is called with strictly increasing timestamps (LeetCode constraint), so
        // each key's list is already sorted by timestamp, just by appending.
        // get() binary searches that list for the latest entry whose timestamp is <= the asked time:
        //  - values[m].timestamp <= timestamp: values[m] is a valid answer (set at or before the asked
        //    time). Save it in res, then look right for a later valid one (l = m + 1).
        //  - values[m].timestamp > timestamp: values[m] was set too late, and so was everything right
        //    of it. Look left (r = m - 1).
        // Every move right happens after saving a valid entry, so the last saved value is the one
        // with the largest valid timestamp.
        // Time: set O(1) (an ArrayList append, amortized), get O(log n), n = entries for that key.
        // Space: O(total set calls): every set adds one entry.

        // Dictionary that maps:
        // key -> list of [value, timestamp]
        //
        // Example:
        // {
        //     "foo": [["bar", 1], ["bar2", 4]]
        // }
        //
        // The timestamps are guaranteed to be inserted in increasing order,
        // so each list remains sorted by timestamp.
        // Java note: collections hold objects, so the list holds Pair objects (no primitive types).
        private Map<String, List<Pair>> store;

        public TimeMap() {
            store = new HashMap<>();
        }

        public void set(String key, String value, int timestamp) {
            System.out.println("\n>>> set(key = \"" + key + "\", value = \"" + value + "\", timestamp = "
                    + timestamp + ")");
            System.out.println("  store before: " + store);

            // If this key has never been seen before,
            // create an empty list for it.
            if (!store.containsKey(key)) {
                System.out.println("!store.containsKey(key)");
                System.out.println("  key \"" + key + "\" is new -> give it an empty list");
                store.put(key, new ArrayList<>());
                System.out.println("store.put(key, new ArrayList<>())");
                System.out.println("  store: " + store);
            } else {
                // Print-only: explain why no new list is needed
                System.out.println("store.containsKey(key)");
                System.out.println("  key \"" + key + "\" already has a list " + store.get(key)
                        + " -> append to it");
            }

            // Store the value together with its timestamp.
            // Java note: store.get(key) returns the same list object that is inside the map, so adding
            // to it updates the map directly, just like Python's self.store[key].append(...).
            // store.get(key).add(new Pair(value, timestamp));
            Pair entry = new Pair(value, timestamp);
            store.get(key).add(entry);
            System.out.println("store.get(key).add(new Pair(value, timestamp))");
            System.out.println("  appended " + entry + " -> store.get(\"" + key + "\") = " + store.get(key)
                    + " (still sorted by timestamp)");
            System.out.println("  store after: " + store);
        }

        public String get(String key, int timestamp) {
            System.out.println("\n>>> get(key = \"" + key + "\", timestamp = " + timestamp + ")");

            // Default result if no valid timestamp is found.
            String res = "";
            System.out.println("String res = \"\"");
            System.out.println("  no valid value found yet -> res = \"\"");

            // Get all stored values for this key.
            // If the key doesn't exist, return an empty list.
            // Python: values = self.store.get(key, [])
            // Java note: getOrDefault(key, default) is Python's dict.get(key, default). The new
            // ArrayList is only a stand-in for a missing key; nothing is added to the map.
            List<Pair> values = store.getOrDefault(key, new ArrayList<>());
            System.out.println("List<Pair> values = store.getOrDefault(key, new ArrayList<>())");
            if (store.containsKey(key)) {
                System.out.println("  key \"" + key + "\" found -> values = " + values);
            } else {
                System.out.println("  key \"" + key + "\" not in store -> values = [] (empty list)");
            }
            // Print-only: index-labelled view of values, so l, r and m can be read off directly
            String valuesWithIndex = indexedView(values);
            if (!values.isEmpty()) {
                System.out.println("  " + valuesWithIndex);
            }

            // -----------------------------
            // Binary Search
            //
            // We want the value whose timestamp is the
            // largest timestamp <= requested timestamp.
            // -----------------------------
            // Python: l, r = 0, len(values) - 1
            int l = 0;
            int r = values.size() - 1;
            System.out.println("int l = 0, r = values.size() - 1");
            if (!values.isEmpty()) {
                System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole list");
            } else {
                System.out.println("  l = " + l + ", r = " + r + " -> r < l: the window is empty");
            }

            while (l <= r) {
                System.out.println("\n=== l = " + l + ", r = " + r + ", res = \"" + res + "\" ===");
                System.out.println("  " + valuesWithIndex);
                System.out.println("  window values[l..r] = " + values.subList(l, r + 1)
                        + ", asked timestamp = " + timestamp);

                // Python: m = (l + r) // 2
                // Java note: l + r can go past Integer.MAX_VALUE (about 2.1 billion) in Java when both
                // are large, and the sum wraps around to a negative number. l + (r - l) / 2 never adds
                // two big numbers, so it cannot overflow. Here a key has at most 2 * 10^5 entries, so
                // l + r would fit, but the safe form is the habit. Another common safe form: (l + r) >>> 1.
                // Java note: it gives the same m as Python's (l + r) // 2: r - l is never negative
                // inside the loop, so Java's / rounds down here just like Python's //.
                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> values[" + m + "] = "
                        + values.get(m));

                // If this timestamp is valid,
                // save its value and continue searching right
                // to find a later valid timestamp.
                // <= (not <) matters for an exact match, values[m].timestamp == timestamp: a value set
                // exactly at the asked time is a valid answer.
                //  - Timestamps of one key strictly increase (LeetCode constraint), so at most one m
                //    can be equal.
                //  - Going right after it is still right: every timestamp right of m is bigger, so too
                //    late, and res keeps this value.
                //  - With <, set("foo", "bar", 1) then get("foo", 1) would see 1 < 1 is false, do
                //    r = m - 1 = -1 and return "" (wrong: "bar").
                // Python: if values[m][1] <= timestamp:
                if (values.get(m).timestamp() <= timestamp) {
                    System.out.println("values.get(m).timestamp() <= timestamp");
                    if (values.get(m).timestamp() == timestamp) {
                        System.out.println("  values[" + m + "].timestamp = " + values.get(m).timestamp()
                                + " == timestamp = " + timestamp + " -> exact match -> a valid answer");
                    } else {
                        System.out.println("  values[" + m + "].timestamp = " + values.get(m).timestamp()
                                + " < timestamp = " + timestamp
                                + " -> set before the asked time -> a valid answer");
                    }

                    // Print-only: res before the update, to show before -> after
                    String prevRes = res;
                    // Why a plain overwrite, not a max: every new save is later than the one before.
                    //  - After each save, l = m + 1, so every later m is to the RIGHT of this m.
                    //  - values is sorted by timestamp, so right of m means a LARGER timestamp.
                    //  - So each save replaces res with a later valid entry than the last one, and
                    //    the last save has the largest timestamp <= the asked one.
                    // Nothing larger and valid is skipped either:
                    //  - Going right (l = m + 1) only drops values[l..m], whose timestamps are <= this one.
                    //  - Going left (r = m - 1) only drops values[m..r], which are all too late.
                    // A max would need the timestamps, since res holds the value string ("bar"):
                    //     if (values.get(m).timestamp() > bestTimestamp) { bestTimestamp = ...; res = ...; }
                    // That check would always be true here, so the plain overwrite is enough.
                    // e.g. 10 entries v10..v100, get(85): saves v50 (m = 4), then v80 (m = 7), never
                    // anything smaller after v80 -> returns "v80".
                    // Python: res = values[m][0]
                    res = values.get(m).value();
                    System.out.println("res = values.get(m).value()");
                    System.out.println("  res: \"" + prevRes + "\" -> \"" + res
                            + "\" (latest valid value so far)");

                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  look right for a later valid timestamp -> l: " + prevL + " -> " + l
                            + ", r = " + r);
                } else {
                    // Current timestamp is too large,
                    // search the left half.
                    System.out.println("values.get(m).timestamp() > timestamp");
                    System.out.println("  values[" + m + "].timestamp = " + values.get(m).timestamp()
                            + " > timestamp = " + timestamp + " -> set after the asked time -> too late,"
                            + " and so is everything right of m");

                    // Print-only: r before the move, to show before -> after
                    int prevR = r;
                    r = m - 1;
                    System.out.println("r = m - 1");
                    System.out.println("  search left -> r: " + prevR + " -> " + r + ", l = " + l);
                }

                System.out.println("End of this pass: l = " + l + ", r = " + r + ", res = \"" + res + "\"");
            }

            // Print-only: explain why the while loop ended
            System.out.println("\nl > r");
            if (values.isEmpty()) {
                System.out.println("  l = " + l + ", r = " + r + " -> values is empty -> the loop never ran"
                        + " -> res stays \"\"");
            } else if (res.isEmpty()) {
                System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> no entry has a"
                        + " timestamp <= " + timestamp + " -> res stays \"\"");
            } else {
                System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> res = \"" + res
                        + "\" is the value with the largest timestamp <= " + timestamp);
            }

            System.out.println("\nFinal result: \"" + res + "\"");
            return res;
        }
    }

    /*
    // Java Solution
    record Pair(String value, int timestamp) {}

    class TimeMap {
        private Map<String, List<Pair>> store;

        public TimeMap() {
            store = new HashMap<>();
        }

        public void set(String key, String value, int timestamp) {
            if (!store.containsKey(key)) {
                store.put(key, new ArrayList<>());
            }

            store.get(key).add(new Pair(value, timestamp));
        }

        public String get(String key, int timestamp) {
            String res = "";

            List<Pair> values = store.getOrDefault(key, new ArrayList<>());

            int l = 0;
            int r = values.size() - 1;

            while (l <= r) {
                int m = l + (r - l) / 2;

                if (values.get(m).timestamp() <= timestamp) {
                    res = values.get(m).value();
                    l = m + 1;
                } else {
                    r = m - 1;
                }
            }
            return res;
        }
    }
    */

    /*
    # Python Solution
    class TimeMap:

        def __init__(self):
            self.store = {}

        def set(self, key: str, value: str, timestamp: int) -> None:
            if key not in self.store:
                self.store[key] = []

            self.store[key].append([value, timestamp])

        def get(self, key: str, timestamp: int) -> str:
            res = ""

            values = self.store.get(key, [])

            l, r = 0, len(values) - 1

            while l <= r:
                m = (l + r) // 2

                if values[m][1] <= timestamp:
                    res = values[m][0]
                    l = m + 1
                else:
                    r = m - 1
            return res
    */

    public static void main(String[] args) {
        // >>> SUGGESTED ORDER: 3, 4, 6, 7 (the rare branches), 1, 2, 5, 8, 9, 10 <<<
        // Each test makes its own TimeMap, so the tests do not share stored values.
        // Results are printed inside quotes so an empty string "" is visible.

        // Test 1 hits every branch: set with a new key (foo, first set) and with an existing key
        // (foo, second set); get where values[m].timestamp < timestamp (1 < 3) and > timestamp
        // (4 > 3, and 1 > 0); the loop ending with res found ("bar"), with no valid entry
        // (get("foo", 0) -> ""), and without running at all (get("missing", 1): key not in store).
        // Not reached here: the exact match values[m].timestamp == timestamp (Tests 2, 4, 8, 10).
        TimeMap timeMap1 = new TimeMap();
        timeMap1.set("foo", "bar", 1);
        timeMap1.set("foo", "bar2", 4);
        System.out.println("Test 1 get(\"foo\", 3): \"" + timeMap1.get("foo", 3) + "\"");          // "bar"
        System.out.println("Test 1 get(\"foo\", 0): \"" + timeMap1.get("foo", 0) + "\"");          // ""
        System.out.println("Test 1 get(\"missing\", 1): \"" + timeMap1.get("missing", 1) + "\"");  // ""
        System.out.println("-----------------");

        // // LeetCode example 1
        // TimeMap timeMap2 = new TimeMap();
        // timeMap2.set("foo", "bar", 1);
        // System.out.println("Test 2 get(\"foo\", 1): \"" + timeMap2.get("foo", 1) + "\"");    // "bar"
        // System.out.println("Test 2 get(\"foo\", 3): \"" + timeMap2.get("foo", 3) + "\"");    // "bar"
        // timeMap2.set("foo", "bar2", 4);
        // System.out.println("Test 2 get(\"foo\", 4): \"" + timeMap2.get("foo", 4) + "\"");    // "bar2"
        // System.out.println("Test 2 get(\"foo\", 5): \"" + timeMap2.get("foo", 5) + "\"");    // "bar2"
        // System.out.println("-----------------");

        // // Smallest test with both moves: m = 0 is valid (1 <= 3) -> l = 1, m = 1 is too late (4 > 3) -> r = 0
        // TimeMap timeMap3 = new TimeMap();
        // timeMap3.set("foo", "bar", 1);
        // timeMap3.set("foo", "bar2", 4);
        // System.out.println("Test 3 get(\"foo\", 3): \"" + timeMap3.get("foo", 3) + "\"");    // "bar"
        // System.out.println("-----------------");

        // Rare branches:
        // - Exact match, values[m].timestamp == timestamp (Test 4): needs the asked time to be one of
        //   the stored times, and binary search to land on it. It still counts as valid (<=), and the
        //   search still goes right afterwards, where everything is too late.
        // - No valid entry, the key exists but res stays "" (Test 6): needs the asked time to be before
        //   the first set of that key, so every pass goes left.
        // - Key not in store (Test 7): values is an empty list, r = -1, and the loop never runs.

        // // Best test to start with: the exact match and both moves in 2 passes. m = 1: 2 == 2 -> exact
        // // match, res = "y", l = 2 (keep looking right); m = 2: 3 > 2 -> too late, r = 1 -> l > r -> "y".
        // TimeMap timeMap4 = new TimeMap();
        // timeMap4.set("a", "x", 1);
        // timeMap4.set("a", "y", 2);
        // timeMap4.set("a", "z", 3);
        // System.out.println("Test 4 get(\"a\", 2): \"" + timeMap4.get("a", 2) + "\"");    // "y"
        // System.out.println("-----------------");

        // // res is replaced by a later valid value: m = 1 -> res = "y", then m = 2 -> res = "z"
        // TimeMap timeMap5 = new TimeMap();
        // timeMap5.set("a", "x", 1);
        // timeMap5.set("a", "y", 2);
        // timeMap5.set("a", "z", 3);
        // System.out.println("Test 5 get(\"a\", 5): \"" + timeMap5.get("a", 5) + "\"");    // "z"
        // System.out.println("-----------------");

        // // Timestamp before the first set: every pass goes left, res stays ""
        // TimeMap timeMap6 = new TimeMap();
        // timeMap6.set("foo", "bar", 1);
        // timeMap6.set("foo", "bar2", 4);
        // System.out.println("Test 6 get(\"foo\", 0): \"" + timeMap6.get("foo", 0) + "\"");    // ""
        // System.out.println("-----------------");

        // // Key does not exist: values is empty, the loop never runs
        // TimeMap timeMap7 = new TimeMap();
        // System.out.println("Test 7 get(\"missing\", 10): \"" + timeMap7.get("missing", 10) + "\"");    // ""
        // System.out.println("-----------------");

        // // One key over time: before the first set, between sets, exact match, after the last set
        // TimeMap timeMap8 = new TimeMap();
        // timeMap8.set("love", "high", 10);
        // System.out.println("Test 8 get(\"love\", 10): \"" + timeMap8.get("love", 10) + "\"");     // "high"
        // System.out.println("Test 8 get(\"love\", 5): \"" + timeMap8.get("love", 5) + "\"");       // ""
        // timeMap8.set("love", "low", 20);
        // System.out.println("Test 8 get(\"love\", 15): \"" + timeMap8.get("love", 15) + "\"");     // "high"
        // System.out.println("Test 8 get(\"love\", 20): \"" + timeMap8.get("love", 20) + "\"");     // "low"
        // System.out.println("Test 8 get(\"love\", 100): \"" + timeMap8.get("love", 100) + "\"");   // "low"
        // System.out.println("-----------------");

        // // Two keys are stored separately: "love" values never answer a "foo" get, and the other way round
        // TimeMap timeMap9 = new TimeMap();
        // timeMap9.set("foo", "bar", 1);
        // timeMap9.set("love", "high", 10);
        // System.out.println("Test 9 get(\"foo\", 2): \"" + timeMap9.get("foo", 2) + "\"");     // "bar"
        // System.out.println("Test 9 get(\"love\", 5): \"" + timeMap9.get("love", 5) + "\"");   // ""
        // System.out.println("-----------------");

        // // Longer input: 10 entries for one key, several passes per get.
        // // Comment out the gets you do not need: each one prints a full trace.
        // TimeMap timeMap10 = new TimeMap();
        // timeMap10.set("multi_key", "v10", 10);
        // timeMap10.set("multi_key", "v20", 20);
        // timeMap10.set("multi_key", "v30", 30);
        // timeMap10.set("multi_key", "v40", 40);
        // timeMap10.set("multi_key", "v50", 50);
        // timeMap10.set("multi_key", "v60", 60);
        // timeMap10.set("multi_key", "v70", 70);
        // timeMap10.set("multi_key", "v80", 80);
        // timeMap10.set("multi_key", "v90", 90);
        // timeMap10.set("multi_key", "v100", 100);
        // // Between two entries: floors to the earlier one
        // System.out.println("Test 10 get(\"multi_key\", 85): \"" + timeMap10.get("multi_key", 85) + "\"");     // "v80"
        // // Exact match on the first, middle and last entries
        // System.out.println("Test 10 get(\"multi_key\", 10): \"" + timeMap10.get("multi_key", 10) + "\"");     // "v10"
        // System.out.println("Test 10 get(\"multi_key\", 50): \"" + timeMap10.get("multi_key", 50) + "\"");     // "v50"
        // System.out.println("Test 10 get(\"multi_key\", 100): \"" + timeMap10.get("multi_key", 100) + "\"");   // "v100"
        // // Between middle entries, near the lower end, near the upper end
        // System.out.println("Test 10 get(\"multi_key\", 55): \"" + timeMap10.get("multi_key", 55) + "\"");     // "v50"
        // System.out.println("Test 10 get(\"multi_key\", 12): \"" + timeMap10.get("multi_key", 12) + "\"");     // "v10"
        // System.out.println("Test 10 get(\"multi_key\", 99): \"" + timeMap10.get("multi_key", 99) + "\"");     // "v90"
        // // Before the smallest timestamp and after the largest
        // System.out.println("Test 10 get(\"multi_key\", 5): \"" + timeMap10.get("multi_key", 5) + "\"");       // ""
        // System.out.println("Test 10 get(\"multi_key\", 200): \"" + timeMap10.get("multi_key", 200) + "\"");   // "v100"
        // System.out.println("-----------------");
    }
}
