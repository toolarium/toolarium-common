/*
 * ByteRateUnit.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.bandwidth;


/**
 * Defines the units of a {@link ByteRate}. Bit units use the decimal prefixes (1000) as common in networking,
 * byte units use the binary prefixes (1024).
 *
 * @author patrick
 */
public enum ByteRateUnit {
    /** Bits per second. */
    BITS_PER_SECOND("bps", 1.0 / 8.0),

    /** Kilobits per second (1000 bits). */
    KILOBITS_PER_SECOND("kbps", 1000.0 / 8.0),

    /** Megabits per second (1000 * 1000 bits). */
    MEGABITS_PER_SECOND("Mbps", 1000.0 * 1000.0 / 8.0),

    /** Gigabits per second (1000 * 1000 * 1000 bits). */
    GIGABITS_PER_SECOND("Gbps", 1000.0 * 1000.0 * 1000.0 / 8.0),

    /** Bytes per second. */
    BYTES_PER_SECOND("B/s", 1.0),

    /** Kibibytes per second (1024 bytes). */
    KIBIBYTES_PER_SECOND("KiB/s", 1024.0),

    /** Mebibytes per second (1024 * 1024 bytes). */
    MEBIBYTES_PER_SECOND("MiB/s", 1024.0 * 1024.0),

    /** Gibibytes per second (1024 * 1024 * 1024 bytes). */
    GIBIBYTES_PER_SECOND("GiB/s", 1024.0 * 1024.0 * 1024.0);

    private final String symbol;
    private final double bytesPerSecond;


    /**
     * Constructor
     *
     * @param symbol the symbol
     * @param bytesPerSecond the number of bytes per second of one unit
     */
    ByteRateUnit(String symbol, double bytesPerSecond) {
        this.symbol = symbol;
        this.bytesPerSecond = bytesPerSecond;
    }


    /**
     * Get the symbol, e.g. <code>MiB/s</code>.
     *
     * @return the symbol
     */
    public String getSymbol() {
        return symbol;
    }


    /**
     * Get the number of bytes per second of one unit.
     *
     * @return the number of bytes per second
     */
    public double getBytesPerSecond() {
        return bytesPerSecond;
    }
}
