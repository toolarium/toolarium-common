/*
 * ValidityRange.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.datetime;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;


/**
 * Defines an immutable validity range: an instant <code>x</code> is valid if <code>validFrom &lt;= x &lt; validTill</code>.
 * The valid from is inclusive, the valid till is exclusive, so consecutive ranges connect without gap and without overlap.
 * A valid till after the {@link #getMaxValidTill() maximum valid till} (e.g. {@link Instant#MAX} for a range without end)
 * is capped to the maximum valid till, the same as in the toolarium-temporality-handler.
 *
 * @author patrick
 */
public final class ValidityRange implements Serializable {

    /** The default maximum valid till: 9999-12-31T12:00:00Z. */
    public static final Instant DEFAULT_MAX_VALID_TILL = Instant.parse("9999-12-31T12:00:00Z");

    private static final long serialVersionUID = 1L;
    private static volatile Instant maxValidTill = DEFAULT_MAX_VALID_TILL;
    private final Instant validFrom;
    private final Instant validTill;


    /**
     * Constructor
     *
     * @param validFrom the valid from (inclusive)
     * @param validTill the valid till (exclusive)
     */
    private ValidityRange(Instant validFrom, Instant validTill) {
        this.validFrom = validFrom;
        this.validTill = validTill;
    }


    /**
     * Create a validity range.
     *
     * @param validFrom the valid from (inclusive)
     * @param validTill the valid till (exclusive); a value after the {@link #getMaxValidTill() maximum valid till}
     *        (e.g. {@link Instant#MAX}) is capped to the maximum valid till
     * @return the validity range
     * @throws IllegalArgumentException in case the valid from or valid till is <code>null</code> or the valid from is not before the valid till
     */
    public static ValidityRange of(Instant validFrom, Instant validTill) {
        if (validFrom == null) {
            throw new IllegalArgumentException("Invalid validity range, valid from must not be null!");
        }

        if (validTill == null) {
            throw new IllegalArgumentException("Invalid validity range, valid till must not be null!");
        }

        final Instant localMaxValidTill = maxValidTill;
        Instant till = validTill;
        if (till.isAfter(localMaxValidTill)) {
            till = localMaxValidTill;
        }

        if (!validFrom.isBefore(till)) {
            throw new IllegalArgumentException("Invalid validity range, valid from " + validFrom + " must be before valid till " + till + "!");
        }

        return new ValidityRange(validFrom, till);
    }


    /**
     * Get the maximum valid till, a valid till after it is capped. The default is {@link #DEFAULT_MAX_VALID_TILL}.
     *
     * @return the maximum valid till
     */
    public static Instant getMaxValidTill() {
        return maxValidTill;
    }


    /**
     * Set the maximum valid till, a valid till after it is capped. It applies to all ranges created afterwards
     * in this JVM; existing ranges are not changed.
     *
     * @param newMaxValidTill the maximum valid till, must not be <code>null</code> and must be after the epoch (1970-01-01T00:00:00Z)
     * @throws IllegalArgumentException in case the maximum valid till is <code>null</code> or not after the epoch
     */
    public static void setMaxValidTill(Instant newMaxValidTill) {
        if (newMaxValidTill == null) {
            throw new IllegalArgumentException("Invalid max valid till, it must not be null!");
        }

        if (!newMaxValidTill.isAfter(Instant.EPOCH)) {
            throw new IllegalArgumentException("Invalid max valid till " + newMaxValidTill + ", it must be after the epoch (1970-01-01T00:00:00Z)!");
        }

        maxValidTill = newMaxValidTill;
    }


    /**
     * Get the valid from (inclusive).
     *
     * @return the valid from, never <code>null</code>
     */
    public Instant getValidFrom() {
        return validFrom;
    }


    /**
     * Get the valid till (exclusive).
     *
     * @return the valid till, never <code>null</code> and never after the maximum valid till at creation time
     */
    public Instant getValidTill() {
        return validTill;
    }


    /**
     * Check if the given instant is valid: <code>validFrom &lt;= instant &lt; validTill</code>.
     *
     * @param instant the instant
     * @return true if the instant is inside the range
     * @throws IllegalArgumentException in case the instant is <code>null</code>
     */
    public boolean contains(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("Invalid instant, it must not be null!");
        }

        return !instant.isBefore(validFrom) && instant.isBefore(validTill);
    }


    /**
     * Check if the given range is completely inside this range.
     *
     * @param other the other range
     * @return true if the other range is inside this range
     * @throws IllegalArgumentException in case the other range is <code>null</code>
     */
    public boolean contains(ValidityRange other) {
        if (other == null) {
            throw new IllegalArgumentException("Invalid validity range, it must not be null!");
        }

        return !other.validFrom.isBefore(validFrom) && !other.validTill.isAfter(validTill);
    }


    /**
     * Check if the given range overlaps with this range: at least one instant is valid in both ranges.
     * Consecutive ranges, where the valid till of one is the valid from of the other, do not overlap.
     *
     * @param other the other range
     * @return true if the ranges overlap
     * @throws IllegalArgumentException in case the other range is <code>null</code>
     */
    public boolean overlaps(ValidityRange other) {
        if (other == null) {
            throw new IllegalArgumentException("Invalid validity range, it must not be null!");
        }

        return validFrom.isBefore(other.validTill) && other.validFrom.isBefore(validTill);
    }


    /**
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return Objects.hash(validFrom, validTill);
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

        final ValidityRange other = (ValidityRange) obj;
        return validFrom.equals(other.validFrom) && validTill.equals(other.validTill);
    }


    /**
     * Get the range as string, e.g. <code>[2026-01-01T00:00:00Z, 2026-02-01T00:00:00Z)</code>.
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return "[" + validFrom + ", " + validTill + ")";
    }


    /**
     * Validate the range after deserialization. The configured maximum valid till is not applied: it is only used for
     * new ranges.
     *
     * @param in the stream
     * @throws IOException in case of a read error
     * @throws InvalidObjectException in case of an invalid range
     * @throws ClassNotFoundException in case a class can not be found
     */
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        if (validFrom == null || validTill == null) {
            throw new InvalidObjectException("Invalid validity range, valid from and valid till must not be null!");
        }

        if (!validFrom.isBefore(validTill)) {
            throw new InvalidObjectException("Invalid validity range, valid from " + validFrom + " is not before valid till " + validTill + "!");
        }
    }
}
