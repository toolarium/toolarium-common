/*
 * ValidityRangeTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.datetime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link ValidityRange}.
 *
 * @author patrick
 */
public class ValidityRangeTest {
    private static final Instant JAN = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant FEB = Instant.parse("2026-02-01T00:00:00Z");
    private static final Instant MAR = Instant.parse("2026-03-01T00:00:00Z");
    private static final Instant APR = Instant.parse("2026-04-01T00:00:00Z");


    /**
     * Test the boundaries: valid from inclusive, valid till exclusive.
     */
    @Test
    public void testContainsInstant() {
        ValidityRange range = ValidityRange.of(JAN, FEB);
        assertTrue(range.contains(JAN));
        assertTrue(range.contains(FEB.minusNanos(1)));
        assertFalse(range.contains(FEB));
        assertFalse(range.contains(JAN.minusNanos(1)));
        assertThrows(IllegalArgumentException.class, () -> range.contains((Instant) null));
    }


    /**
     * Test the maximum valid till: a valid till after it is capped.
     */
    @Test
    public void testMaxValidTill() {
        assertEquals(Instant.parse("9999-12-31T12:00:00Z"), ValidityRange.DEFAULT_MAX_VALID_TILL);
        assertEquals(ValidityRange.DEFAULT_MAX_VALID_TILL, ValidityRange.getMaxValidTill());
        assertEquals(ValidityRange.DEFAULT_MAX_VALID_TILL, ValidityRange.of(JAN, Instant.MAX).getValidTill());
        assertEquals(ValidityRange.DEFAULT_MAX_VALID_TILL, ValidityRange.of(JAN, ValidityRange.DEFAULT_MAX_VALID_TILL.plusNanos(1)).getValidTill());
        assertEquals(ValidityRange.DEFAULT_MAX_VALID_TILL, ValidityRange.of(JAN, ValidityRange.DEFAULT_MAX_VALID_TILL).getValidTill());
        assertTrue(ValidityRange.of(JAN, Instant.MAX).contains(Instant.parse("9999-12-31T11:59:59Z")));
        assertFalse(ValidityRange.of(JAN, Instant.MAX).contains(ValidityRange.DEFAULT_MAX_VALID_TILL));
    }


    /**
     * Test set max valid till: applies to ranges created afterwards, existing ranges are not changed.
     */
    @Test
    public void testSetMaxValidTill() {
        ValidityRange before = ValidityRange.of(JAN, Instant.MAX);
        try {
            ValidityRange.setMaxValidTill(MAR);
            assertEquals(MAR, ValidityRange.getMaxValidTill());
            assertEquals(MAR, ValidityRange.of(JAN, Instant.MAX).getValidTill());
            assertEquals(MAR, ValidityRange.of(JAN, APR).getValidTill());
            assertEquals(FEB, ValidityRange.of(JAN, FEB).getValidTill());
            assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(MAR, APR));
            assertEquals(ValidityRange.DEFAULT_MAX_VALID_TILL, before.getValidTill());

            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ValidityRange.setMaxValidTill(null));
            assertEquals("Invalid max valid till, it must not be null!", e.getMessage());
            assertThrows(IllegalArgumentException.class, () -> ValidityRange.setMaxValidTill(Instant.EPOCH));
            assertThrows(IllegalArgumentException.class, () -> ValidityRange.setMaxValidTill(Instant.EPOCH.minusSeconds(1)));
            assertEquals(MAR, ValidityRange.getMaxValidTill());
        } finally {
            ValidityRange.setMaxValidTill(ValidityRange.DEFAULT_MAX_VALID_TILL);
        }
    }


    /**
     * Test invalid ranges: valid from and valid till must not be null, valid from must be before valid till.
     */
    @Test
    public void testInvalid() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(FEB, JAN));
        assertEquals("Invalid validity range, valid from 2026-02-01T00:00:00Z must be before valid till 2026-01-01T00:00:00Z!", e.getMessage());
        e = assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(null, FEB));
        assertEquals("Invalid validity range, valid from must not be null!", e.getMessage());
        e = assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(JAN, null));
        assertEquals("Invalid validity range, valid till must not be null!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(null, null));
        assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(JAN, JAN));
        assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(ValidityRange.DEFAULT_MAX_VALID_TILL, Instant.MAX));
        assertThrows(IllegalArgumentException.class, () -> ValidityRange.of(ValidityRange.DEFAULT_MAX_VALID_TILL.plusSeconds(1), Instant.MAX));
    }


    /**
     * Test contains range.
     */
    @Test
    public void testContainsRange() {
        ValidityRange range = ValidityRange.of(JAN, MAR);
        assertTrue(range.contains(ValidityRange.of(JAN, MAR)));
        assertTrue(range.contains(ValidityRange.of(JAN, FEB)));
        assertTrue(range.contains(ValidityRange.of(FEB, MAR)));
        assertFalse(range.contains(ValidityRange.of(FEB, APR)));
        assertFalse(range.contains(ValidityRange.of(JAN.minusNanos(1), FEB)));
        assertFalse(range.contains(ValidityRange.of(FEB, Instant.MAX)));
        assertTrue(ValidityRange.of(JAN, Instant.MAX).contains(ValidityRange.of(FEB, Instant.MAX)));
        assertTrue(ValidityRange.of(JAN, Instant.MAX).contains(range));
        assertThrows(IllegalArgumentException.class, () -> range.contains((ValidityRange) null));
    }


    /**
     * Test overlaps: consecutive ranges do not overlap.
     */
    @Test
    public void testOverlaps() {
        ValidityRange range = ValidityRange.of(JAN, MAR);
        assertTrue(range.overlaps(ValidityRange.of(FEB, APR)));
        assertTrue(ValidityRange.of(FEB, APR).overlaps(range));
        assertTrue(range.overlaps(ValidityRange.of(FEB, FEB.plusSeconds(1))));
        assertTrue(range.overlaps(range));
        assertFalse(range.overlaps(ValidityRange.of(MAR, APR)));
        assertFalse(ValidityRange.of(MAR, APR).overlaps(range));
        assertFalse(range.overlaps(ValidityRange.of(JAN.minusSeconds(1), JAN)));
        assertTrue(range.overlaps(ValidityRange.of(MAR.minusNanos(1), Instant.MAX)));
        assertFalse(range.overlaps(ValidityRange.of(MAR, Instant.MAX)));
        assertThrows(IllegalArgumentException.class, () -> range.overlaps(null));
    }


    /**
     * Test equals, hash code and to string.
     */
    @Test
    public void testEqualsAndToString() {
        assertEquals(ValidityRange.of(JAN, FEB), ValidityRange.of(JAN, FEB));
        assertEquals(ValidityRange.of(JAN, FEB).hashCode(), ValidityRange.of(JAN, FEB).hashCode());
        assertEquals(ValidityRange.of(JAN, Instant.MAX), ValidityRange.of(JAN, ValidityRange.DEFAULT_MAX_VALID_TILL));
        assertNotEquals(ValidityRange.of(JAN, FEB), ValidityRange.of(JAN, MAR));
        assertNotEquals(ValidityRange.of(JAN, FEB), null);

        assertEquals("[2026-01-01T00:00:00Z, 2026-02-01T00:00:00Z)", ValidityRange.of(JAN, FEB).toString());
        assertEquals("[2026-01-01T00:00:00Z, 9999-12-31T12:00:00Z)", ValidityRange.of(JAN, Instant.MAX).toString());
    }
}
