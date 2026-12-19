/*
 * BitUtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;


/**
 * Test the {@link BitUtil}.
 *
 * @author patrick
 */
public class BitUtilTest {

    /**
     * Test that getInstance always returns the same singleton.
     */
    @Test
    public void testSingleton() {
        assertSame(BitUtil.getInstance(), BitUtil.getInstance());
    }


    /**
     * Test is bit set with a 0-based index.
     */
    @Test
    public void testIsBitSet() {
        assertTrue(BitUtil.getInstance().isBitSet(1L, 0));
        assertFalse(BitUtil.getInstance().isBitSet(1L, 1));
        assertFalse(BitUtil.getInstance().isBitSet(1L, 5));
        assertTrue(BitUtil.getInstance().isBitSet(5L, 2));
        assertFalse(BitUtil.getInstance().isBitSet(0L, 63));
        assertTrue(BitUtil.getInstance().isBitSet(Long.MIN_VALUE, 63));
        assertTrue(BitUtil.getInstance().isBitSet(-1L, 63));
    }


    /**
     * Test set and clear bit.
     */
    @Test
    public void testSetAndClearBit() {
        assertEquals(1L, BitUtil.getInstance().setBit(0L, 0));
        assertEquals(5L, BitUtil.getInstance().setBit(1L, 2));
        assertEquals(5L, BitUtil.getInstance().setBit(5L, 2));
        assertEquals(Long.MIN_VALUE, BitUtil.getInstance().setBit(0L, 63));
        assertEquals(1L, BitUtil.getInstance().clearBit(5L, 2));
        assertEquals(5L, BitUtil.getInstance().clearBit(5L, 1));
        assertEquals(Long.MAX_VALUE, BitUtil.getInstance().clearBit(-1L, 63));
    }


    /**
     * Test bit mask and invalid bit indexes.
     */
    @Test
    public void testBitMask() {
        assertEquals(1L, BitUtil.getInstance().bitMask(0));
        assertEquals(8L, BitUtil.getInstance().bitMask(3));
        assertEquals(Long.MIN_VALUE, BitUtil.getInstance().bitMask(63));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> BitUtil.getInstance().bitMask(64));
        assertEquals("Invalid bit index 64, must be between 0 and 63!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> BitUtil.getInstance().bitMask(-1));
        assertThrows(IllegalArgumentException.class, () -> BitUtil.getInstance().isBitSet(1L, 64));
        assertThrows(IllegalArgumentException.class, () -> BitUtil.getInstance().setBit(1L, -1));
        assertThrows(IllegalArgumentException.class, () -> BitUtil.getInstance().clearBit(1L, 64));
    }


    /**
     * Test bit length.
     */
    @Test
    public void testBitLength() {
        assertEquals(0, BitUtil.getInstance().bitLength(0L));
        assertEquals(1, BitUtil.getInstance().bitLength(1L));
        assertEquals(4, BitUtil.getInstance().bitLength(8L));
        assertEquals(4, BitUtil.getInstance().bitLength(15L));
        assertEquals(63, BitUtil.getInstance().bitLength(Long.MAX_VALUE));
        assertEquals(64, BitUtil.getInstance().bitLength(-1L));
    }


    /**
     * Test to boolean array.
     */
    @Test
    public void testToBooleanArray() {
        assertArrayEquals(new boolean[0], BitUtil.getInstance().toBooleanArray(0L));
        assertArrayEquals(new boolean[] {true}, BitUtil.getInstance().toBooleanArray(1L));
        assertArrayEquals(new boolean[] {true, false, true}, BitUtil.getInstance().toBooleanArray(5L));
        assertArrayEquals(new boolean[] {false, false, false, true}, BitUtil.getInstance().toBooleanArray(8L));
        assertEquals(64, BitUtil.getInstance().toBooleanArray(-1L).length);
    }


    /**
     * Test to binary string with padding.
     */
    @Test
    public void testToBinaryString() {
        assertEquals("00000101", BitUtil.getInstance().toBinaryString(5L, 8));
        assertEquals("101", BitUtil.getInstance().toBinaryString(5L, 3));
        assertEquals("101", BitUtil.getInstance().toBinaryString(5L, 2));
        assertEquals("101", BitUtil.getInstance().toBinaryString(5L, 0));
        assertEquals("0000", BitUtil.getInstance().toBinaryString(0L, 4));
        assertEquals(64, BitUtil.getInstance().toBinaryString(-1L, 8).length());
    }
}
