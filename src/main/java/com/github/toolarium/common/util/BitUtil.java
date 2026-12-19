/*
 * BitUtil.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;


/**
 * Bit util class. The bit index is 0-based: the lowest bit has the index 0, the highest bit of a <code>long</code>
 * has the index 63. An index outside of this range throws an {@link IllegalArgumentException}.
 *
 * @author patrick
 */
public final class BitUtil {
    private static final int MAX_BIT_INDEX = Long.SIZE - 1;


    /**
     * Private class, the only instance of the singleton which will be created by accessing the holder class.
     */
    private static final class HOLDER {
        static final BitUtil INSTANCE = new BitUtil();
    }


    /**
     * Constructor
     */
    private BitUtil() {
        // NOP
    }


    /**
     * Get the instance.
     *
     * @return the instance
     */
    public static BitUtil getInstance() {
        return HOLDER.INSTANCE;
    }


    /**
     * Check if a bit is set.
     *
     * @param value the value
     * @param bitIndex the 0-based bit index
     * @return true if the bit is set
     * @throws IllegalArgumentException in case the bit index is not between 0 and 63
     */
    public boolean isBitSet(long value, int bitIndex) {
        return (value & bitMask(bitIndex)) != 0;
    }


    /**
     * Set a bit.
     *
     * @param value the value
     * @param bitIndex the 0-based bit index
     * @return the value with the bit set
     * @throws IllegalArgumentException in case the bit index is not between 0 and 63
     */
    public long setBit(long value, int bitIndex) {
        return value | bitMask(bitIndex);
    }


    /**
     * Clear a bit.
     *
     * @param value the value
     * @param bitIndex the 0-based bit index
     * @return the value with the bit cleared
     * @throws IllegalArgumentException in case the bit index is not between 0 and 63
     */
    public long clearBit(long value, int bitIndex) {
        return value & ~bitMask(bitIndex);
    }


    /**
     * Get the mask of a bit.
     *
     * @param bitIndex the 0-based bit index
     * @return the mask, <code>1L &lt;&lt; bitIndex</code>
     * @throws IllegalArgumentException in case the bit index is not between 0 and 63
     */
    public long bitMask(int bitIndex) {
        if (bitIndex < 0 || bitIndex > MAX_BIT_INDEX) {
            throw new IllegalArgumentException("Invalid bit index " + bitIndex + ", must be between 0 and " + MAX_BIT_INDEX + "!");
        }

        return 1L << bitIndex;
    }


    /**
     * Get the bit length: the position of the highest set bit plus one, e.g. 4 for the value 8 and 0 for the value 0.
     * A negative value has the bit length 64.
     *
     * @param value the value
     * @return the bit length
     */
    public int bitLength(long value) {
        return Long.SIZE - Long.numberOfLeadingZeros(value);
    }


    /**
     * Get the bits as boolean array.
     *
     * @param value the value
     * @return the bits, the entry 0 is the lowest bit; the length is the {@link #bitLength(long) bit length}
     */
    public boolean[] toBooleanArray(long value) {
        final boolean[] result = new boolean[bitLength(value)];
        for (int i = 0; i < result.length; i++) {
            result[i] = isBitSet(value, i);
        }

        return result;
    }


    /**
     * Get the value as binary string, padded with leading zeros to the given width, e.g. <code>00000101</code> for the
     * value 5 and the width 8. If the value needs more digits than the width, the full binary string is returned.
     *
     * @param value the value
     * @param width the minimal width
     * @return the binary string
     */
    public String toBinaryString(long value, int width) {
        final String binary = Long.toBinaryString(value);
        if (binary.length() >= width) {
            return binary;
        }

        return StringUtil.getInstance().newString('0', width - binary.length()) + binary;
    }
}
