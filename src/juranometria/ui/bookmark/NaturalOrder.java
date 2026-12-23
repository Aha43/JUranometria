package juranometria.ui.bookmark;

import java.util.Comparator;
import java.util.Locale;

/**
 * The order a reader expects of text that holds numbers (#757, T-5): a run
 * of digits is compared as the number it writes, so 20 comes before 180,
 * and everything else as text without regard to case. An entry such as
 * {@code 42 × 120 s} is text with numeric parts and nothing more: no
 * quantity is computed from it. Texts that differ only in case or in
 * leading zeros still have one order, so sorting never depends on where
 * the rows happened to stand.
 */
final class NaturalOrder implements Comparator<String> {

    static final NaturalOrder INSTANCE = new NaturalOrder();

    private NaturalOrder() {
    }

    @Override
    public int compare(String a, String b) {
        int i = 0;
        int j = 0;
        while (i < a.length() && j < b.length()) {
            char x = a.charAt(i);
            char y = b.charAt(j);
            if (digit(x) && digit(y)) {
                int endA = run(a, i);
                int endB = run(b, j);
                int byNumber = number(a, i, endA, b, j, endB);
                if (byNumber != 0) {
                    return byNumber;
                }
                i = endA;
                j = endB;
            } else {
                int byLetter = Character.compare(fold(x), fold(y));
                if (byLetter != 0) {
                    return byLetter;
                }
                i++;
                j++;
            }
        }
        int byLength = Integer.compare(a.length() - i, b.length() - j);
        return byLength != 0 ? byLength : a.compareTo(b);
    }

    private static boolean digit(char c) {
        return c >= '0' && c <= '9';
    }

    private static char fold(char c) {
        return String.valueOf(c).toLowerCase(Locale.ROOT).charAt(0);
    }

    private static int run(String s, int from) {
        int end = from;
        while (end < s.length() && digit(s.charAt(end))) {
            end++;
        }
        return end;
    }

    /** Two digit runs as numbers of any length: fewer significant digits is smaller. */
    private static int number(String a, int fromA, int endA, String b, int fromB, int endB) {
        while (fromA < endA - 1 && a.charAt(fromA) == '0') {
            fromA++;
        }
        while (fromB < endB - 1 && b.charAt(fromB) == '0') {
            fromB++;
        }
        int byDigits = Integer.compare(endA - fromA, endB - fromB);
        if (byDigits != 0) {
            return byDigits;
        }
        for (int k = 0; k < endA - fromA; k++) {
            int byDigit = Character.compare(a.charAt(fromA + k), b.charAt(fromB + k));
            if (byDigit != 0) {
                return byDigit;
            }
        }
        return 0;
    }
}
