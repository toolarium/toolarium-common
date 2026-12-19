/*
 * AlphanumericComparatorTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.compare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link AlphanumericComparator}.
 *
 * @author patrick
 */
public class AlphanumericComparatorTest {
    private static final AlphanumericComparator COMPARATOR = new AlphanumericComparator();


    /**
     * Test numbers inside text.
     */
    @Test
    public void testNumbersInText() {
        assertOrder(COMPARATOR, "file1", "file2", "file10", "file10a", "file11", "file100");
        assertOrder(COMPARATOR, "2", "10", "100");
        assertOrder(COMPARATOR, "a", "a1", "b");
    }


    /**
     * Test version strings: dots are text, each part is compared as number.
     */
    @Test
    public void testVersions() {
        assertOrder(COMPARATOR, "v1.2", "v1.9", "v1.10", "v1.10.1", "v2.0");
    }


    /**
     * Test that signs are text and not part of the number.
     */
    @Test
    public void testSignsAreText() {
        assertOrder(COMPARATOR, "build-5", "build-10");
        assertTrue(COMPARATOR.compare("-5", "-10") < 0);
    }


    /**
     * Test leading zeros: numeric value first, fewer leading zeros as tie-breaker.
     */
    @Test
    public void testLeadingZeros() {
        assertOrder(COMPARATOR, "a7", "a07", "a007", "a8");
        assertOrder(COMPARATOR, "0", "00", "1");
        assertOrder(COMPARATOR, "a007b", "a7c");
        assertTrue(COMPARATOR.compare("a07", "a07") == 0);
    }


    /**
     * Test numbers longer than a long without overflow.
     */
    @Test
    public void testLargeNumbers() {
        assertOrder(COMPARATOR, "x9223372036854775807", "x9223372036854775808", "x123456789012345678901234567890");
    }


    /**
     * Test case sensitivity.
     */
    @Test
    public void testCase() {
        assertTrue(COMPARATOR.compare("File1", "file1") < 0);
        assertTrue(COMPARATOR.compare("file1", "File1") > 0);
        assertEquals(0, AlphanumericComparator.CASE_INSENSITIVE.compare("File10", "file10"));
        assertOrder(AlphanumericComparator.CASE_INSENSITIVE, "a2", "B10", "c1");
    }


    /**
     * Test null handling: null first.
     */
    @Test
    public void testNull() {
        assertEquals(0, COMPARATOR.compare(null, null));
        assertTrue(COMPARATOR.compare(null, "a") < 0);
        assertTrue(COMPARATOR.compare("a", null) > 0);
        assertTrue(COMPARATOR.compare(null, "") < 0);
        assertEquals(0, COMPARATOR.compare("", ""));
        assertTrue(COMPARATOR.compare("", "a") < 0);
    }


    /**
     * Test that the case-sensitive comparator is consistent with equals.
     */
    @Test
    public void testConsistentWithEquals() {
        List<String> values = Arrays.asList("a7", "a07", "a007", "A7", "a7 ", "a", "", "7", "07");
        assertEquals(values.size(), addAll(values).size());
        for (String a : values) {
            for (String b : values) {
                assertEquals(a.equals(b), COMPARATOR.compare(a, b) == 0, a + " / " + b);
                assertEquals(Integer.signum(COMPARATOR.compare(a, b)), -Integer.signum(COMPARATOR.compare(b, a)), a + " / " + b);
            }
        }
    }


    /**
     * Test that sorting a shuffled list gives the alphanumeric order.
     */
    @Test
    public void testSort() {
        List<String> expected = Arrays.asList("img1.png", "img2.png", "img10.png", "img12.png", "img100.png");
        List<String> list = new ArrayList<>(expected);
        Collections.reverse(list);
        Collections.sort(list, COMPARATOR);
        assertEquals(expected, list);
    }


    /**
     * Test that the case-insensitive constant stays the same instance after serialization.
     *
     * @throws IOException in case of an I/O error
     * @throws ClassNotFoundException in case the class could not be found
     */
    @Test
    public void testSerialization() throws IOException, ClassNotFoundException {
        assertSame(AlphanumericComparator.CASE_INSENSITIVE, serializeAndDeserialize(AlphanumericComparator.CASE_INSENSITIVE));
        Object comparator = serializeAndDeserialize(COMPARATOR);
        assertTrue(comparator instanceof AlphanumericComparator);
        assertTrue(((AlphanumericComparator) comparator).compare("File1", "file1") < 0);
    }


    /**
     * Assert that the given values are in strictly ascending order.
     *
     * @param comparator the comparator
     * @param values the values in expected order
     */
    private void assertOrder(AlphanumericComparator comparator, String... values) {
        for (int i = 0; i < values.length - 1; i++) {
            assertTrue(comparator.compare(values[i], values[i + 1]) < 0, values[i] + " < " + values[i + 1]);
            assertTrue(comparator.compare(values[i + 1], values[i]) > 0, values[i + 1] + " > " + values[i]);
        }
    }


    /**
     * Add all values to a tree set with the case-sensitive comparator.
     *
     * @param values the values
     * @return the tree set
     */
    private TreeSet<String> addAll(List<String> values) {
        TreeSet<String> set = new TreeSet<String>(COMPARATOR);
        set.addAll(values);
        return set;
    }


    /**
     * Serialize and deserialize the given object.
     *
     * @param object the object
     * @return the deserialized object
     * @throws IOException in case of an I/O error
     * @throws ClassNotFoundException in case the class could not be found
     */
    private Object serializeAndDeserialize(Object object) throws IOException, ClassNotFoundException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ObjectOutputStream objectOut = new ObjectOutputStream(out)) {
            objectOut.writeObject(object);
        }

        try (ObjectInputStream objectIn = new ObjectInputStream(new ByteArrayInputStream(out.toByteArray()))) {
            return objectIn.readObject();
        }
    }
}
