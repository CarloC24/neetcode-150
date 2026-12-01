import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * Group Anagrams (LeetCode 49).
 *
 * <p>Given an array of strings {@code strs}, group the anagrams together.
 * Return the groups in any order, with the strings inside each group in any
 * order.
 *
 * <p>Constraints: 1 <= strs.length <= 10^4, 0 <= strs[i].length <= 100, and
 * strs[i] is lowercase English letters.
 *
 * <p>The two approaches from https://neetcode.io/solutions/group-anagrams,
 * ordered as NeetCode presents them. m is the number of strings and n is the
 * length of the longest one.
 */
public class GroupAnagrams {

    /**
     * Keys each string by its sorted letters; anagrams share the key.
     * Time: O(m * n log n). Space: O(m * n).
     */
    static List<List<String>> groupAnagramsSorting(String[] strs) {
        Map<String, List<String>> groups = new HashMap<>();
        for (String s : strs) {
            char[] chars = s.toCharArray();
            Arrays.sort(chars);
            groups.computeIfAbsent(new String(chars), k -> new ArrayList<>()).add(s);
        }
        return new ArrayList<>(groups.values());
    }

    /**
     * Keys each string by its 26 letter counts.
     * Time: O(m * n). Space: O(m) extra for the keys, O(m * n) for the output.
     *
     * <p>An int[] can't be the key: arrays use identity equals/hashCode, so
     * two equal count arrays would land in different groups. Turn it into a
     * String. Arrays.toString puts ", " between counts, so a=1, b=11 and
     * a=11, b=1 can't collide the way "111000..." would.
     */
    static List<List<String>> groupAnagramsHashTable(String[] strs) {
        Map<String, List<String>> groups = new HashMap<>();
        for (String s : strs) {
            int[] count = new int[26];
            for (char c : s.toCharArray()) {
                count[c - 'a']++;
            }
            groups.computeIfAbsent(Arrays.toString(count), k -> new ArrayList<>()).add(s);
        }
        return new ArrayList<>(groups.values());
    }

    /** Groups and the strings inside them may come in any order. */
    static List<List<String>> normalize(List<List<String>> groups) {
        List<List<String>> out = new ArrayList<>();
        for (List<String> g : groups) {
            List<String> copy = new ArrayList<>(g);
            Collections.sort(copy);
            out.add(copy);
        }
        out.sort((a, b) -> {
            for (int i = 0; i < Math.min(a.size(), b.size()); i++) {
                int c = a.get(i).compareTo(b.get(i));
                if (c != 0) {
                    return c;
                }
            }
            return Integer.compare(a.size(), b.size());
        });
        return out;
    }

    /** O(m^2) brute force: put each string in the first group whose head has
     *  the same letter counts. Shares no code with the two approaches. */
    static List<List<String>> reference(String[] strs) {
        List<List<String>> groups = new ArrayList<>();
        for (String s : strs) {
            boolean placed = false;
            for (List<String> g : groups) {
                if (sameCounts(g.get(0), s)) {
                    g.add(s);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                groups.add(new ArrayList<>(List.of(s)));
            }
        }
        return groups;
    }

    private static boolean sameCounts(String a, String b) {
        Map<Character, Integer> ca = new HashMap<>();
        Map<Character, Integer> cb = new HashMap<>();
        for (char c : a.toCharArray()) {
            ca.merge(c, 1, Integer::sum);
        }
        for (char c : b.toCharArray()) {
            cb.merge(c, 1, Integer::sum);
        }
        return ca.equals(cb);
    }

    private static List<List<String>> groups(String[]... gs) {
        List<List<String>> out = new ArrayList<>();
        for (String[] g : gs) {
            out.add(Arrays.asList(g));
        }
        return out;
    }

    public static void main(String[] args) {
        String b11 = "a" + "b".repeat(11);
        String a11 = "a".repeat(11) + "b";
        String z100 = "z".repeat(100);
        String y100 = "y".repeat(100);

        Object[][] cases = {
            {new String[] {"eat", "tea", "tan", "ate", "nat", "bat"},
                groups(new String[] {"bat"}, new String[] {"nat", "tan"}, new String[] {"ate", "eat", "tea"})},
            {new String[] {""}, groups(new String[] {""})}, // one empty string
            {new String[] {"a"}, groups(new String[] {"a"})}, // one letter
            {new String[] {"", ""}, groups(new String[] {"", ""})}, // empties group together
            {new String[] {"", "a"}, groups(new String[] {""}, new String[] {"a"})}, // empty vs not
            {new String[] {"ab", "ab", "ba"}, groups(new String[] {"ab", "ab", "ba"})}, // duplicates stay
            {new String[] {"aab", "abb"}, groups(new String[] {"aab"}, new String[] {"abb"})}, // counts differ
            {new String[] {"ad", "bc"}, groups(new String[] {"ad"}, new String[] {"bc"})}, // same letter sum
            {new String[] {"abc", "abcd"}, groups(new String[] {"abc"}, new String[] {"abcd"})}, // prefix
            {new String[] {b11, a11}, groups(new String[] {b11}, new String[] {a11})}, // "111000..." trap
            {new String[] {z100, y100}, groups(new String[] {y100}, new String[] {z100})}, // max length
            {new String[] {"abc", "def", "ghi"},
                groups(new String[] {"abc"}, new String[] {"def"}, new String[] {"ghi"})}, // no anagrams
        };

        Random rng = new Random(49);
        String[][] fuzz = new String[2000][];
        for (int i = 0; i < fuzz.length; i++) {
            fuzz[i] = new String[1 + rng.nextInt(12)];
            for (int j = 0; j < fuzz[i].length; j++) {
                StringBuilder sb = new StringBuilder();
                int len = rng.nextInt(5);
                for (int k = 0; k < len; k++) {
                    sb.append((char) ('a' + rng.nextInt(3)));
                }
                fuzz[i][j] = sb.toString();
            }
        }

        Map<String, Function<String[], List<List<String>>>> solutions = new LinkedHashMap<>();
        solutions.put("sorting", GroupAnagrams::groupAnagramsSorting);
        solutions.put("hash table", GroupAnagrams::groupAnagramsHashTable);

        for (Map.Entry<String, Function<String[], List<List<String>>>> solution : solutions.entrySet()) {
            int passed = 0;
            for (Object[] c : cases) {
                String[] strs = ((String[]) c[0]).clone();
                @SuppressWarnings("unchecked")
                List<List<String>> expected = (List<List<String>>) c[1];
                if (normalize(solution.getValue().apply(strs)).equals(normalize(expected))) {
                    passed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d cases%n",
                    passed == cases.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    passed,
                    cases.length);

            int agreed = 0;
            for (String[] strs : fuzz) {
                if (normalize(solution.getValue().apply(strs.clone())).equals(normalize(reference(strs)))) {
                    agreed++;
                }
            }
            System.out.printf(
                    "%s  %s: %d/%d random inputs match brute force%n",
                    agreed == fuzz.length ? "PASS" : "FAIL",
                    solution.getKey(),
                    agreed,
                    fuzz.length);
        }
    }
}
