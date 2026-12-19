/*
 * AlphanumericComparator.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.compare;

import java.io.Serializable;
import java.util.Comparator;


/**
 * Compares strings in alphanumeric (natural sort) order: the strings are split into text and digit parts, the digit parts are compared
 * by their numeric value. Examples: <code>file2 &lt; file10 &lt; file10a</code> and <code>v1.9 &lt; v1.10 &lt; v1.10.1</code>.
 *
 * <ul>
 *   <li>Only the ASCII digits <code>0</code> to <code>9</code> form a number; signs, dots and all other characters
 *       are compared as text.</li>
 *   <li>Numbers of any length are supported, there is no overflow.</li>
 *   <li>If two numbers have the same value, the one with fewer leading zeros comes first, e.g.
 *       <code>a7 &lt; a07 &lt; a007 &lt; a8</code>. This tie-breaker is only applied if the rest of the strings is equal.</li>
 *   <li>The default instance is case-sensitive, {@link #CASE_INSENSITIVE} ignores the case.</li>
 *   <li><code>null</code> is sorted before any other value.</li>
 * </ul>
 *
 * <p>The case-sensitive comparator is consistent with {@link String#equals(Object)}: it returns 0 only for equal strings.</p>
 *
 * @author patrick
 */
public final class AlphanumericComparator implements Comparator<String>, Serializable {

    /** The case-insensitive alphanumeric comparator. */
    public static final AlphanumericComparator CASE_INSENSITIVE = new AlphanumericComparator(true);

    private static final long serialVersionUID = 1L;
    private final boolean ignoreCase;


    /**
     * Constructor for a case-sensitive alphanumeric comparator.
     */
    public AlphanumericComparator() {
        this(false);
    }


    /**
     * Constructor
     *
     * @param ignoreCase true to ignore the case
     */
    private AlphanumericComparator(boolean ignoreCase) {
        this.ignoreCase = ignoreCase;
    }


    /**
     * @see java.util.Comparator#compare(java.lang.Object, java.lang.Object)
     */
    @Override
    public int compare(String str1, String str2) {
        if (str1 == null || str2 == null) {
            return compareNull(str1, str2);
        }

        final int len1 = str1.length();
        final int len2 = str2.length();
        int i = 0;
        int j = 0;
        int leadingZeroTieBreaker = 0;

        while (i < len1 && j < len2) {
            final char c1 = str1.charAt(i);
            final char c2 = str2.charAt(j);

            if (isDigit(c1) && isDigit(c2)) {
                // skip leading zeros
                final int zeroStart1 = i;
                while (i < len1 && str1.charAt(i) == '0') {
                    i++;
                }

                final int zeroStart2 = j;
                while (j < len2 && str2.charAt(j) == '0') {
                    j++;
                }

                final int zeros1 = i - zeroStart1;
                final int zeros2 = j - zeroStart2;

                // significant digits
                final int numberStart1 = i;
                while (i < len1 && isDigit(str1.charAt(i))) {
                    i++;
                }

                final int numberStart2 = j;
                while (j < len2 && isDigit(str2.charAt(j))) {
                    j++;
                }

                final int numberLength1 = i - numberStart1;
                final int numberLength2 = j - numberStart2;
                if (numberLength1 != numberLength2) {
                    return Integer.compare(numberLength1, numberLength2);
                }

                for (int k = 0; k < numberLength1; k++) {
                    final int result = Character.compare(str1.charAt(numberStart1 + k), str2.charAt(numberStart2 + k));
                    if (result != 0) {
                        return result;
                    }
                }

                if (leadingZeroTieBreaker == 0 && zeros1 != zeros2) {
                    leadingZeroTieBreaker = Integer.compare(zeros1, zeros2);
                }
            } else {
                final int result = compareCharacter(c1, c2);
                if (result != 0) {
                    return result;
                }

                i++;
                j++;
            }
        }

        final int result = Integer.compare(len1 - i, len2 - j);
        if (result != 0) {
            return result;
        }

        return leadingZeroTieBreaker;
    }


    /**
     * Compare two strings where at least one is <code>null</code>; <code>null</code> is sorted first.
     *
     * @param str1 the first string
     * @param str2 the second string
     * @return the compare result
     */
    private int compareNull(String str1, String str2) {
        if (str1 == str2) {
            return 0;
        }

        if (str1 == null) {
            return -1;
        }

        return 1;
    }


    /**
     * Compare two text characters, case-insensitive the same way as {@link String#CASE_INSENSITIVE_ORDER}.
     *
     * @param c1 the first character
     * @param c2 the second character
     * @return the compare result
     */
    private int compareCharacter(char c1, char c2) {
        if (c1 == c2) {
            return 0;
        }

        if (!ignoreCase) {
            return Character.compare(c1, c2);
        }

        final char upper1 = Character.toUpperCase(c1);
        final char upper2 = Character.toUpperCase(c2);
        if (upper1 == upper2) {
            return 0;
        }

        return Character.compare(Character.toLowerCase(upper1), Character.toLowerCase(upper2));
    }


    /**
     * Check if the given character is an ASCII digit.
     *
     * @param c the character
     * @return true if it is an ASCII digit
     */
    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }


    /**
     * Keep the singleton for the case-insensitive comparator after deserialization.
     *
     * @return the resolved instance
     */
    private Object readResolve() {
        if (ignoreCase) {
            return CASE_INSENSITIVE;
        }

        return this;
    }
}
