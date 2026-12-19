/*
 * ByteRate.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.bandwidth;

import java.io.Serializable;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.util.Locale;


/**
 * Defines an immutable byte rate, e.g. the throughput of a transfer. Internally the rate is kept in bytes per second.
 *
 * @author patrick
 */
public final class ByteRate implements Comparable<ByteRate>, Serializable {

    /** The unlimited byte rate. */
    public static final ByteRate UNLIMITED = new ByteRate(Double.POSITIVE_INFINITY);

    private static final long serialVersionUID = 1L;
    private static final double NANOS_PER_SECOND = 1_000_000_000.0;
    private static final String UNLIMITED_TEXT = "Unlimited";
    private static final ByteRateUnit[] TO_STRING_UNITS = {ByteRateUnit.GIBIBYTES_PER_SECOND, ByteRateUnit.MEBIBYTES_PER_SECOND, ByteRateUnit.KIBIBYTES_PER_SECOND};
    private final double bytesPerSecond;


    /**
     * Constructor
     *
     * @param bytesPerSecond the bytes per second
     */
    private ByteRate(double bytesPerSecond) {
        this.bytesPerSecond = bytesPerSecond;
    }


    /**
     * Create a byte rate.
     *
     * @param value the value in the given unit
     * @param unit the unit
     * @return the byte rate
     * @throws IllegalArgumentException in case the value is negative or not a number, or the unit is <code>null</code>
     */
    public static ByteRate of(double value, ByteRateUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Invalid byte rate unit, it must not be null!");
        }

        if (Double.isNaN(value) || value < 0) {
            throw new IllegalArgumentException("Invalid byte rate " + value + ", it must not be negative!");
        }

        if (Double.isInfinite(value)) {
            return UNLIMITED;
        }

        return new ByteRate(value * unit.getBytesPerSecond());
    }


    /**
     * Create a byte rate from a measured transfer.
     *
     * @param bytes the number of transferred bytes
     * @param duration the duration of the transfer
     * @return the byte rate
     * @throws IllegalArgumentException in case the bytes are negative or the duration is <code>null</code>, zero or negative
     */
    public static ByteRate of(long bytes, Duration duration) {
        if (bytes < 0) {
            throw new IllegalArgumentException("Invalid number of bytes " + bytes + ", it must not be negative!");
        }

        if (duration == null || duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("Invalid duration " + duration + ", it must be positive!");
        }

        final double seconds = duration.getSeconds() + duration.getNano() / NANOS_PER_SECOND;
        return new ByteRate(bytes / seconds);
    }


    /**
     * Get the bytes per second.
     *
     * @return the bytes per second, {@link Double#POSITIVE_INFINITY} if it is unlimited
     */
    public double getBytesPerSecond() {
        return bytesPerSecond;
    }


    /**
     * Get the value in the given unit.
     *
     * @param unit the unit
     * @return the value in the given unit, {@link Double#POSITIVE_INFINITY} if it is unlimited
     * @throws IllegalArgumentException in case the unit is <code>null</code>
     */
    public double getValue(ByteRateUnit unit) {
        if (unit == null) {
            throw new IllegalArgumentException("Invalid byte rate unit, it must not be null!");
        }

        return bytesPerSecond / unit.getBytesPerSecond();
    }


    /**
     * Check if the byte rate is unlimited.
     *
     * @return true if it is unlimited
     */
    public boolean isUnlimited() {
        return Double.isInfinite(bytesPerSecond);
    }


    /**
     * @see java.lang.Comparable#compareTo(java.lang.Object)
     */
    @Override
    public int compareTo(ByteRate other) {
        return Double.compare(bytesPerSecond, other.bytesPerSecond);
    }


    /**
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return Double.hashCode(bytesPerSecond);
    }


    /**
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        return Double.compare(bytesPerSecond, ((ByteRate) obj).bytesPerSecond) == 0;
    }


    /**
     * Get the byte rate in the largest byte unit with a value of at least 1 and at most two decimals, e.g. <code>1.5 MiB/s</code>.
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        if (isUnlimited()) {
            return UNLIMITED_TEXT;
        }

        ByteRateUnit unit = ByteRateUnit.BYTES_PER_SECOND;
        for (ByteRateUnit toStringUnit : TO_STRING_UNITS) {
            if (getValue(toStringUnit) >= 1.0) {
                unit = toStringUnit;
                break;
            }
        }

        final DecimalFormat format = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));
        return format.format(getValue(unit)) + " " + unit.getSymbol();
    }


    /**
     * Keep the singleton for the unlimited byte rate after deserialization.
     *
     * @return the resolved instance
     */
    private Object readResolve() {
        if (isUnlimited()) {
            return UNLIMITED;
        }

        return this;
    }
}
