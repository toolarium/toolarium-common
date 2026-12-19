/*
 * ByteRateTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.bandwidth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Duration;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link ByteRate}.
 *
 * @author patrick
 */
public class ByteRateTest {
    private static final double DELTA = 0.000001;


    /**
     * Test the units: bits decimal, bytes binary.
     */
    @Test
    public void testUnits() {
        assertEquals(125.0, ByteRate.of(1, ByteRateUnit.KILOBITS_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(125_000.0, ByteRate.of(1, ByteRateUnit.MEGABITS_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(125_000_000.0, ByteRate.of(1, ByteRateUnit.GIGABITS_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(0.125, ByteRate.of(1, ByteRateUnit.BITS_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(1.0, ByteRate.of(1, ByteRateUnit.BYTES_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(1024.0, ByteRate.of(1, ByteRateUnit.KIBIBYTES_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(1024.0 * 1024.0, ByteRate.of(1, ByteRateUnit.MEBIBYTES_PER_SECOND).getBytesPerSecond(), DELTA);
        assertEquals(1024.0 * 1024.0 * 1024.0, ByteRate.of(1, ByteRateUnit.GIBIBYTES_PER_SECOND).getBytesPerSecond(), DELTA);
    }


    /**
     * Test the conversion between units.
     */
    @Test
    public void testGetValue() {
        ByteRate rate = ByteRate.of(100, ByteRateUnit.MEGABITS_PER_SECOND);
        assertEquals(100.0, rate.getValue(ByteRateUnit.MEGABITS_PER_SECOND), DELTA);
        assertEquals(100_000.0, rate.getValue(ByteRateUnit.KILOBITS_PER_SECOND), DELTA);
        assertEquals(12_500_000.0, rate.getValue(ByteRateUnit.BYTES_PER_SECOND), DELTA);
        assertEquals(12_500_000.0 / 1024.0 / 1024.0, rate.getValue(ByteRateUnit.MEBIBYTES_PER_SECOND), DELTA);
        assertThrows(IllegalArgumentException.class, () -> rate.getValue(null));
    }


    /**
     * Test the creation from a measured transfer.
     */
    @Test
    public void testOfDuration() {
        assertEquals(512.0, ByteRate.of(1024, Duration.ofSeconds(2)).getBytesPerSecond(), DELTA);
        assertEquals(2048.0, ByteRate.of(1024, Duration.ofMillis(500)).getBytesPerSecond(), DELTA);
        assertEquals(0.0, ByteRate.of(0, Duration.ofSeconds(1)).getBytesPerSecond(), DELTA);

        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(-1, Duration.ofSeconds(1)));
        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(1, (Duration) null));
        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(1, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(1, Duration.ofSeconds(-1)));
    }


    /**
     * Test invalid values.
     */
    @Test
    public void testInvalid() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ByteRate.of(-1, ByteRateUnit.BYTES_PER_SECOND));
        assertEquals("Invalid byte rate -1.0, it must not be negative!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(Double.NaN, ByteRateUnit.BYTES_PER_SECOND));
        assertThrows(IllegalArgumentException.class, () -> ByteRate.of(1, (ByteRateUnit) null));
    }


    /**
     * Test unlimited.
     */
    @Test
    public void testUnlimited() {
        assertTrue(ByteRate.UNLIMITED.isUnlimited());
        assertSame(ByteRate.UNLIMITED, ByteRate.of(Double.POSITIVE_INFINITY, ByteRateUnit.BYTES_PER_SECOND));
        assertFalse(ByteRate.of(1, ByteRateUnit.BYTES_PER_SECOND).isUnlimited());
        assertEquals("Unlimited", ByteRate.UNLIMITED.toString());
        assertEquals(Double.POSITIVE_INFINITY, ByteRate.UNLIMITED.getValue(ByteRateUnit.MEBIBYTES_PER_SECOND), DELTA);
        assertTrue(ByteRate.UNLIMITED.compareTo(ByteRate.of(1, ByteRateUnit.GIBIBYTES_PER_SECOND)) > 0);
    }


    /**
     * Test to string: largest byte unit with a value of at least 1, at most two decimals.
     */
    @Test
    public void testToString() {
        assertEquals("0 B/s", ByteRate.of(0, ByteRateUnit.BYTES_PER_SECOND).toString());
        assertEquals("0.5 B/s", ByteRate.of(0.5, ByteRateUnit.BYTES_PER_SECOND).toString());
        assertEquals("1023 B/s", ByteRate.of(1023, ByteRateUnit.BYTES_PER_SECOND).toString());
        assertEquals("1 KiB/s", ByteRate.of(1024, ByteRateUnit.BYTES_PER_SECOND).toString());
        assertEquals("1.5 MiB/s", ByteRate.of(1.5, ByteRateUnit.MEBIBYTES_PER_SECOND).toString());
        assertEquals("11.92 MiB/s", ByteRate.of(100, ByteRateUnit.MEGABITS_PER_SECOND).toString());
        assertEquals("2048 GiB/s", ByteRate.of(2048, ByteRateUnit.GIBIBYTES_PER_SECOND).toString());
    }


    /**
     * Test equals, hash code and compare.
     */
    @Test
    public void testEqualsAndCompare() {
        ByteRate rate1 = ByteRate.of(1, ByteRateUnit.KIBIBYTES_PER_SECOND);
        ByteRate rate2 = ByteRate.of(1024, ByteRateUnit.BYTES_PER_SECOND);
        assertEquals(rate1, rate2);
        assertEquals(rate1.hashCode(), rate2.hashCode());
        assertEquals(0, rate1.compareTo(rate2));
        ByteRate rate3 = ByteRate.of(1, ByteRateUnit.MEBIBYTES_PER_SECOND);
        assertNotEquals(rate1, rate3);
        assertTrue(rate1.compareTo(rate3) < 0);
        assertTrue(rate3.compareTo(rate1) > 0);
        assertNotEquals(rate1, null);
        assertNotEquals(rate1, "1 KiB/s");
    }


    /**
     * Test serialization, unlimited stays the same instance.
     *
     * @throws IOException in case of an I/O error
     * @throws ClassNotFoundException in case the class could not be found
     */
    @Test
    public void testSerialization() throws IOException, ClassNotFoundException {
        assertSame(ByteRate.UNLIMITED, serializeAndDeserialize(ByteRate.UNLIMITED));
        ByteRate rate = ByteRate.of(1.5, ByteRateUnit.MEBIBYTES_PER_SECOND);
        assertEquals(rate, serializeAndDeserialize(rate));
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
