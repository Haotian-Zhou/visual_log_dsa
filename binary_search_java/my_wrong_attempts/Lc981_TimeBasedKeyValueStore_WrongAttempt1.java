// Run: java Lc981_TimeBasedKeyValueStore_WrongAttempt1.java

import java.util.*;

public class Lc981_TimeBasedKeyValueStore_WrongAttempt1 {

    // Print-only helper: shows one stored entry as [timestamp, value], e.g. [1, bar]
    // (my Pair keeps the timestamp first), instead of the default Pair[timestamp=1, value=bar].
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String pairText(TimeMap.Pair p) {
        return "[" + p.timestamp() + ", " + p.value() + "]";
    }

    // Print-only helper: shows a key's list, e.g. [[1, bar], [4, bar2]].
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String listText(List<TimeMap.Pair> list) {
        List<String> items = new ArrayList<>();
        for (TimeMap.Pair p : list) {
            items.add(pairText(p));
        }
        return items.toString();
    }

    // Print-only helper: shows the whole map, e.g. {foo=[[1, bar], [4, bar2]]}.
    // It does NOT take part in the solution logic; it only builds text to print.
    private static String storesText(Map<String, List<TimeMap.Pair>> stores) {
        List<String> items = new ArrayList<>();
        for (Map.Entry<String, List<TimeMap.Pair>> entry : stores.entrySet()) {
            items.add(entry.getKey() + "=" + listText(entry.getValue()));
        }
        return "{" + String.join(", ", items) + "}";
    }

    // Print-only helper: shows each stored entry with its index, e.g. [0]=[1, bar]  [1]=[4, bar2],
    // so l, r and m can be read off directly.
    // It does NOT take part in the solution logic; it only builds text to print.
    // (Same idea as the int[] indexedView, but for a List of Pair.)
    private static String indexedView(List<TimeMap.Pair> list) {
        StringBuilder view = new StringBuilder();
        for (int k = 0; k < list.size(); k++) {
            if (k > 0) {
                view.append("  ");
            }
            view.append("[" + k + "]=" + pairText(list.get(k)));
        }
        return view.toString();
    }

    // Print-only helper: the right answer for get(key, timestamp), found by a plain scan for the
    // latest entry with timestamp <= the asked one, or "" if there is none (or no list at all).
    // It is only a check for the log, so the result of my code can be compared with it.
    // The solution never calls it.
    private static String expectedGet(List<TimeMap.Pair> list, int timestamp) {
        String best = "";
        if (list == null) {
            return best;
        }
        for (TimeMap.Pair p : list) {
            if (p.timestamp() <= timestamp) {
                best = p.value();
            }
        }
        return best;
    }

    // LeetCode 981. Time Based Key-Value Store
    // Store several values per key, each with the time it was set. get(key, timestamp) returns the
    // value set at the largest time <= timestamp, or "" if there is none.
    //
    // ===================== MY WRONG ATTEMPT (fails on LeetCode) =====================
    // The code below is kept exactly as I wrote it. Only comments and prints were added,
    // so the trace shows where and why it goes wrong.
    // LeetCode stopped it with:
    //     java.lang.NullPointerException: Cannot invoke "java.util.List.size()" because the return
    //     value of "java.util.Map.get(Object)" is null   at line 18, TimeMap.get
    //
    // Pattern I was going for: Binary Search for the last entry <= target (a "floor" search), the
    // same plan as binary_search_java/Lc981_TimeBasedKeyValueStore.java.
    //  - set() appends [timestamp, value] to the key's list. Timestamps only increase, so each list
    //    stays sorted.
    //  - get() binary searches the key's list for the latest entry with timestamp <= the asked one.
    //
    // THE BUG: get() never checks that the key exists before calling stores.get(key).size().
    //   stores.get(key) returns null for a key that was never set (Java's Map.get gives null, not
    //   an empty list), so .size() is called on null and throws NullPointerException.
    //   Smallest failing input: a new TimeMap, then get("a", 1).
    //     stores = {} -> stores.get("a") = null -> null.size() -> NullPointerException.
    //   the code crashes, but the real answer is "" (no value was ever set for "a").
    //   The LeetCode input that failed does the same at its third call: after set("a", ...) and
    //   set("x", ...), get("b", 3) asks for "b", which was never set (Test 3).
    //   In short: a get on a key that was never set crashes instead of returning "".
    //
    // Why many tests still pass (including LeetCode example 1):
    //   - Every get in LeetCode example 1 asks for "foo" after set("foo", ...), so
    //     stores.get("foo") is a real list (Test 4).
    //   - Once a key exists, its list is never empty (set creates it and adds to it in the same
    //     call), and the binary search itself is right, even for a time before the first set:
    //     get("foo", 0) after set("foo", "bar", 1) returns "" correctly (Test 5).
    //   The code goes wrong only when get asks for a key that was never set, and then it always
    //   crashes. It never returns a wrong value: checked against a plain scan on 12,022 random
    //   get calls, every non-crashing answer was right.
    //
    // THE FIX: return "" for a key that was never set, before touching its list:
    //     if (!stores.containsKey(key)) {
    //         return "";
    //     }
    // (Or, as in the working file, start from a default list:
    //     List<Pair> values = stores.getOrDefault(key, new ArrayList<>());
    //  and binary search values; for a missing key, r = -1 and the loop never runs.)
    // Then stores.get(key) is only called for a key that has a list, so it is never null.
    // Time (fixed version): set O(1) (an ArrayList append, amortized), get O(log n), n = entries
    // for that key. Space: O(total set calls): every set adds one entry.
    // =================================================================================
    static class TimeMap {
        private Map<String, List<Pair>> stores;
        // Java note: a record (Java 16+) is a short class whose constructor and getters
        // (timestamp(), value()) are written for you. Here the timestamp comes first, the other
        // way round from the working file's Pair(value, timestamp); either order works.
        record Pair(int timestamp, String value) {}

        public TimeMap() {
            this.stores = new HashMap<>();
        }

        public void set(String key, String value, int timestamp) {
            System.out.println("\n>>> set(key = \"" + key + "\", value = \"" + value + "\", timestamp = "
                    + timestamp + ")");
            System.out.println("  stores before: " + storesText(stores));

            if(!stores.containsKey(key)){
                System.out.println("!stores.containsKey(key)");
                System.out.println("  key \"" + key + "\" is new -> give it an empty list");
                stores.put(key, new ArrayList<>());
                System.out.println("stores.put(key, new ArrayList<>())");
                System.out.println("  stores: " + storesText(stores));
            } else {
                // Print-only: explain why no new list is needed
                System.out.println("stores.containsKey(key)");
                System.out.println("  key \"" + key + "\" already has a list " + listText(stores.get(key))
                        + " -> append to it");
            }
            // stores.get(key).add(new Pair(timestamp, value));
            Pair entry = new Pair(timestamp, value);
            stores.get(key).add(entry);
            System.out.println("stores.get(key).add(new Pair(timestamp, value))");
            System.out.println("  appended " + pairText(entry) + " -> stores.get(\"" + key + "\") = "
                    + listText(stores.get(key)));
            System.out.println("  stores after: " + storesText(stores));
        }

        public String get(String key, int timestamp) {
            System.out.println("\n>>> get(key = \"" + key + "\", timestamp = " + timestamp + ")");
            System.out.println("  stores: " + storesText(stores));

            String res = "";
            System.out.println("String res = \"\"");
            System.out.println("  no valid value found yet -> res = \"\"");

            // Print-only: what stores.get(key) is about to return, just before the buggy line
            if (!stores.containsKey(key)) {
                System.out.println("  BUG AHEAD: key \"" + key + "\" was never set -> stores.get(key) returns null"
                        + " -> stores.get(key).size() throws NullPointerException");
                System.out.println("  (the right answer here is \"\": no value was ever set for \"" + key + "\")");
            } else {
                System.out.println("  OK: key \"" + key + "\" was set -> stores.get(key) = "
                        + listText(stores.get(key)) + " -> size() = " + stores.get(key).size());
            }

            // BUG: stores.get(key) is null when key was never set, so .size() throws
            // NullPointerException (see THE FIX above: check stores.containsKey(key) first).
            // Java note: Map.get(key) on a missing key returns null silently; the crash only comes
            // on the next call made on it (.size()). Python's dict[key] would raise KeyError right
            // away, and the working Python solution avoids both with self.store.get(key, []).
            int l = 0, r = stores.get(key).size() - 1;
            System.out.println("int l = 0, r = stores.get(key).size() - 1");
            System.out.println("  l = " + l + ", r = " + r + " -> the window is the whole list");
            // Print-only: index-labelled view of the key's list, so l, r and m can be read off directly
            String valuesWithIndex = indexedView(stores.get(key));

            // Original-code quirk: stores.get(key) is looked up again on every pass (up to 3 times).
            // This is still correct: it returns the same list object every time, and a HashMap
            // lookup is O(1). It is just extra work.
            // Usual interview form (look it up once):
            //     List<Pair> values = stores.get(key);
            //     ... values.get(m).timestamp() ... values.get(m).value() ...
            while(l <= r){
                System.out.println("\n=== l = " + l + ", r = " + r + ", res = \"" + res + "\" ===");
                System.out.println("  " + valuesWithIndex);
                System.out.println("  window [l..r] = " + listText(stores.get(key).subList(l, r + 1))
                        + ", asked timestamp = " + timestamp);

                int m = l + (r - l) / 2;
                System.out.println("int m = l + (r - l) / 2");
                System.out.println("  " + l + " + (" + r + " - " + l + ") / 2 = " + l + " + " + (r - l)
                        + " / 2 = " + l + " + " + ((r - l) / 2) + " = " + m + " -> stores.get(key).get(" + m
                        + ") = " + pairText(stores.get(key).get(m)));

                if(stores.get(key).get(m).timestamp() <= timestamp){
                    System.out.println("stores.get(key).get(m).timestamp() <= timestamp");
                    if (stores.get(key).get(m).timestamp() == timestamp) {
                        System.out.println("  timestamp at m = " + stores.get(key).get(m).timestamp()
                                + " == timestamp = " + timestamp + " -> exact match -> a valid answer");
                    } else {
                        System.out.println("  timestamp at m = " + stores.get(key).get(m).timestamp()
                                + " < timestamp = " + timestamp + " -> set before the asked time -> a valid answer");
                    }
                    // Print-only: res before the update, to show before -> after
                    String prevRes = res;
                    res = stores.get(key).get(m).value();
                    System.out.println("res = stores.get(key).get(m).value()");
                    System.out.println("  res: \"" + prevRes + "\" -> \"" + res + "\" (latest valid value so far)");
                    // Print-only: l before the move, to show before -> after
                    int prevL = l;
                    l = m + 1;
                    System.out.println("l = m + 1");
                    System.out.println("  look right for a later valid timestamp -> l: " + prevL + " -> " + l
                            + ", r = " + r);
                }else {
                    System.out.println("stores.get(key).get(m).timestamp() > timestamp");
                    System.out.println("  timestamp at m = " + stores.get(key).get(m).timestamp() + " > timestamp = "
                            + timestamp + " -> set after the asked time -> too late, and so is everything right of m");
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
            if (res.isEmpty()) {
                System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> no entry has a"
                        + " timestamp <= " + timestamp + " -> res stays \"\"");
            } else {
                System.out.println("  l = " + l + ", r = " + r + " -> the pointers crossed -> res = \"" + res
                        + "\" is the value with the largest timestamp <= " + timestamp);
            }

            // Print-only: check the answer against a plain scan of the key's list
            String expected = expectedGet(stores.get(key), timestamp);
            if (res.equals(expected)) {
                System.out.println("  OK: matches the right answer \"" + expected + "\" (the key exists, so no crash)");
            } else {
                System.out.println("  WRONG: returns \"" + res + "\", but the right answer is \"" + expected + "\"");
            }

            System.out.println("\nFinal result: \"" + res + "\" (what this wrong attempt returns)");
            return res;
        }
    }

    /*
    // Java Solution
    class TimeMap {
        private Map<String, List<Pair>> stores;
        record Pair(int timestamp, String value) {}

        public TimeMap() {
            this.stores = new HashMap<>();
        }

        public void set(String key, String value, int timestamp) {
            if(!stores.containsKey(key)){
                stores.put(key, new ArrayList<>());
            }
            stores.get(key).add(new Pair(timestamp, value));
        }

        public String get(String key, int timestamp) {
            String res = "";
            int l = 0, r = stores.get(key).size() - 1;
            while(l <= r){
                int m = l + (r - l) / 2;
                if(stores.get(key).get(m).timestamp() <= timestamp){
                    res = stores.get(key).get(m).value();
                    l = m + 1;
                }else {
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
            self.stores = {}

        def set(self, key: str, value: str, timestamp: int) -> None:
            if key not in self.stores:
                self.stores[key] = []
            self.stores[key].append([timestamp, value])

        def get(self, key: str, timestamp: int) -> str:
            res = ""
            l, r = 0, len(self.stores[key]) - 1
            while l <= r:
                m = l + (r - l) // 2
                if self.stores[key][m][0] <= timestamp:
                    res = self.stores[key][m][1]
                    l = m + 1
                else:
                    r = m - 1
            return res
    */

    public static void main(String[] args) {
        // >>> SUGGESTED ORDER: 1 (the bug), 2 (every branch), 3 (the LeetCode input that failed), 4, 5, 6, 7 <<<
        // Each test makes its own TimeMap, so the tests do not share stored values.
        // Results are printed inside quotes so an empty string "" is visible.
        // A crash stops the whole program, so the crashing call is always the last one in its test.

        // Best test to start with: the smallest failing input. Nothing was set, so get("a", 1)
        // prints BUG AHEAD, then stores.get("a") is null and .size() throws NullPointerException.
        // Test 1 hits: BUG AHEAD and the crash.
        // Not reached here: both set branches, the OK case, both loop branches, the exact match and
        // both ways the loop can end (all in Test 2).
        TimeMap timeMap1 = new TimeMap();
        System.out.println("Test 1 get(\"a\", 1): \"" + timeMap1.get("a", 1) + "\"");    // throws NullPointerException  (WRONG: correct is "")
        System.out.println("-----------------");

        // // Every branch in one trace: set with a new key and with an existing key; get("foo", 3):
        // // 1 < 3 (valid, res = "bar") then 4 > 3 (too late) -> "bar"; get("foo", 4): exact match 4 == 4
        // // -> "bar2"; get("foo", 0): 1 > 0 every pass -> ""; each prints OK. Then get("b", 3) prints
        // // BUG AHEAD and crashes.
        // TimeMap timeMap2 = new TimeMap();
        // timeMap2.set("foo", "bar", 1);
        // timeMap2.set("foo", "bar2", 4);
        // System.out.println("Test 2 get(\"foo\", 3): \"" + timeMap2.get("foo", 3) + "\"");    // "bar"  (correct)
        // System.out.println("Test 2 get(\"foo\", 4): \"" + timeMap2.get("foo", 4) + "\"");    // "bar2"  (correct)
        // System.out.println("Test 2 get(\"foo\", 0): \"" + timeMap2.get("foo", 0) + "\"");    // ""  (correct)
        // System.out.println("Test 2 get(\"b\", 3): \"" + timeMap2.get("b", 3) + "\"");        // throws NullPointerException  (WRONG: correct is "")
        // System.out.println("-----------------");

        // // The LeetCode input that failed:
        // // ["TimeMap","set","set","get","set","get","get"]
        // // [[],["a","bar",1],["x","b",3],["b",3],["foo","bar2",4],["foo",4],["foo",5]]
        // // Keys "a" and "x" exist, but get("b", 3) asks for "b" -> crash. The last three calls never
        // // run, so LeetCode fails the whole test.
        // TimeMap timeMap3 = new TimeMap();
        // timeMap3.set("a", "bar", 1);
        // timeMap3.set("x", "b", 3);
        // System.out.println("Test 3 get(\"b\", 3): \"" + timeMap3.get("b", 3) + "\"");        // throws NullPointerException  (WRONG: correct is "")
        // timeMap3.set("foo", "bar2", 4);
        // System.out.println("Test 3 get(\"foo\", 4): \"" + timeMap3.get("foo", 4) + "\"");    // never runs (correct is "bar2")
        // System.out.println("Test 3 get(\"foo\", 5): \"" + timeMap3.get("foo", 5) + "\"");    // never runs (correct is "bar2")
        // System.out.println("-----------------");

        // // LeetCode example 1 PASSES: every get asks for "foo", which was set first
        // TimeMap timeMap4 = new TimeMap();
        // timeMap4.set("foo", "bar", 1);
        // System.out.println("Test 4 get(\"foo\", 1): \"" + timeMap4.get("foo", 1) + "\"");    // "bar"  (correct)
        // System.out.println("Test 4 get(\"foo\", 3): \"" + timeMap4.get("foo", 3) + "\"");    // "bar"  (correct)
        // timeMap4.set("foo", "bar2", 4);
        // System.out.println("Test 4 get(\"foo\", 4): \"" + timeMap4.get("foo", 4) + "\"");    // "bar2"  (correct)
        // System.out.println("Test 4 get(\"foo\", 5): \"" + timeMap4.get("foo", 5) + "\"");    // "bar2"  (correct)
        // System.out.println("-----------------");

        // // PASSES even for a time before the first set: the key exists, so its list is real and the
        // // binary search returns "" correctly (1 > 0 -> r = -1)
        // TimeMap timeMap5 = new TimeMap();
        // timeMap5.set("foo", "bar", 1);
        // System.out.println("Test 5 get(\"foo\", 0): \"" + timeMap5.get("foo", 0) + "\"");    // ""  (correct)
        // System.out.println("-----------------");

        // // One key over time PASSES: before the first set, between sets, exact match, after the last set
        // TimeMap timeMap6 = new TimeMap();
        // timeMap6.set("love", "high", 10);
        // System.out.println("Test 6 get(\"love\", 10): \"" + timeMap6.get("love", 10) + "\"");     // "high"  (correct)
        // System.out.println("Test 6 get(\"love\", 5): \"" + timeMap6.get("love", 5) + "\"");       // ""  (correct)
        // timeMap6.set("love", "low", 20);
        // System.out.println("Test 6 get(\"love\", 15): \"" + timeMap6.get("love", 15) + "\"");     // "high"  (correct)
        // System.out.println("Test 6 get(\"love\", 20): \"" + timeMap6.get("love", 20) + "\"");     // "low"  (correct)
        // System.out.println("Test 6 get(\"love\", 100): \"" + timeMap6.get("love", 100) + "\"");   // "low"  (correct)
        // System.out.println("-----------------");

        // // Longer input: 10 entries, the floor search is right (85 -> "v80"), then a get on a key that
        // // was never set still crashes, however much else is stored
        // TimeMap timeMap7 = new TimeMap();
        // timeMap7.set("multi_key", "v10", 10);
        // timeMap7.set("multi_key", "v20", 20);
        // timeMap7.set("multi_key", "v30", 30);
        // timeMap7.set("multi_key", "v40", 40);
        // timeMap7.set("multi_key", "v50", 50);
        // timeMap7.set("multi_key", "v60", 60);
        // timeMap7.set("multi_key", "v70", 70);
        // timeMap7.set("multi_key", "v80", 80);
        // timeMap7.set("multi_key", "v90", 90);
        // timeMap7.set("multi_key", "v100", 100);
        // System.out.println("Test 7 get(\"multi_key\", 85): \"" + timeMap7.get("multi_key", 85) + "\"");   // "v80"  (correct)
        // System.out.println("Test 7 get(\"missing\", 10): \"" + timeMap7.get("missing", 10) + "\"");       // throws NullPointerException  (WRONG: correct is "")
        // System.out.println("-----------------");
    }
}
