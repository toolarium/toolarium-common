/*
 * RemainingTimeCalculator.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;


/**
 * Estimates the end time and the remaining time of a task from its progress in percent (0 to 100). The estimate
 * is a linear extrapolation of the elapsed time since the start. Use one instance per task; the class is thread-safe.
 *
 * @author patrick
 */
public final class RemainingTimeCalculator {
    private static final double HUNDRED_PERCENT = 100.0;
    private final Clock clock;
    private Instant startTime;
    private Instant endTime;


    /**
     * Constructor with the system clock, the calculation starts now.
     */
    public RemainingTimeCalculator() {
        this(Clock.systemUTC(), (Instant) null);
    }


    /**
     * Constructor with the system clock and the given start time.
     *
     * @param startTime the start time or <code>null</code> to start now
     */
    public RemainingTimeCalculator(Instant startTime) {
        this(Clock.systemUTC(), startTime);
    }


    /**
     * Constructor with the system clock and the given start time.
     *
     * @param startTime the start time or <code>null</code> to start now
     */
    public RemainingTimeCalculator(Date startTime) {
        this(Clock.systemUTC(), toInstant(startTime));
    }


    /**
     * Constructor with the given clock, the calculation starts now.
     *
     * @param clock the clock
     * @throws IllegalArgumentException in case the clock is <code>null</code>
     */
    public RemainingTimeCalculator(Clock clock) {
        this(clock, (Instant) null);
    }


    /**
     * Constructor with the given clock and start time.
     *
     * @param clock the clock
     * @param startTime the start time or <code>null</code> to start now
     * @throws IllegalArgumentException in case the clock is <code>null</code>
     */
    public RemainingTimeCalculator(Clock clock, Instant startTime) {
        if (clock == null) {
            throw new IllegalArgumentException("Invalid clock, it must not be null!");
        }

        this.clock = clock;
        if (startTime == null) {
            this.startTime = clock.instant();
        } else {
            this.startTime = startTime;
        }

        this.endTime = null;
    }


    /**
     * Restart the calculation: the start time is set to now and a previous end is reset.
     */
    public synchronized void start() {
        startTime = clock.instant();
        endTime = null;
    }


    /**
     * Mark the task as finished: the end time is set to now.
     */
    public synchronized void end() {
        endTime = clock.instant();
    }


    /**
     * Get the start time.
     *
     * @return the start time
     */
    public synchronized Instant getStartTime() {
        return startTime;
    }


    /**
     * Calculate the end time.
     *
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated end time, the actual end time after {@link #end()}, or <code>null</code> if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the percentage is negative or not a number
     */
    public synchronized Instant calculateEndTime(double percentage) {
        return calculateEndTime(clock.instant(), percentage);
    }


    /**
     * Calculate the end time for a given timestamp.
     *
     * @param timestamp the timestamp to which the percentage corresponds
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated end time, the actual end time after {@link #end()}, or <code>null</code> if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the timestamp is <code>null</code> or the percentage is negative or not a number
     */
    public synchronized Instant calculateEndTime(Instant timestamp, double percentage) {
        validateTimestamp(timestamp);
        final double validPercentage = validatePercentage(percentage);
        if (endTime != null) {
            return endTime;
        }

        return estimateEndTime(timestamp, validPercentage);
    }


    /**
     * Calculate the end time for a given timestamp (compatible to jptools).
     *
     * @param timestamp the timestamp to which the percentage corresponds
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated end time, the actual end time after {@link #end()}, or <code>null</code> if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the timestamp is <code>null</code> or the percentage is negative or not a number
     */
    public synchronized Date calculateEndTime(Date timestamp, double percentage) {
        validateTimestamp(timestamp);
        final Instant result = calculateEndTime(timestamp.toInstant(), percentage);
        if (result == null) {
            return null;
        }

        return Date.from(result);
    }


    /**
     * Calculate the remaining time.
     *
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated remaining time, zero after {@link #end()}, or <code>null</code> if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the percentage is negative or not a number
     */
    public synchronized Duration calculateRemainingTime(double percentage) {
        return calculateRemainingTime(clock.instant(), percentage);
    }


    /**
     * Calculate the remaining time for a given timestamp.
     *
     * @param timestamp the timestamp to which the percentage corresponds
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated remaining time, zero after {@link #end()}, or <code>null</code> if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the timestamp is <code>null</code> or the percentage is negative or not a number
     */
    public synchronized Duration calculateRemainingTime(Instant timestamp, double percentage) {
        validateTimestamp(timestamp);
        final double validPercentage = validatePercentage(percentage);
        if (endTime != null) {
            return Duration.ZERO;
        }

        final Instant estimatedEndTime = estimateEndTime(timestamp, validPercentage);
        if (estimatedEndTime == null) {
            return null;
        }

        final Duration remaining = Duration.between(timestamp, estimatedEndTime);
        if (remaining.isNegative()) {
            return Duration.ZERO;
        }

        return remaining;
    }


    /**
     * Calculate the remaining time in milliseconds for a given timestamp (compatible to jptools).
     *
     * @param timestamp the timestamp to which the percentage corresponds
     * @param percentage the progress in percent, a value above 100 is treated as 100
     * @return the estimated remaining time in milliseconds, 0 after {@link #end()} or if it can not be estimated (0 percent)
     * @throws IllegalArgumentException in case the timestamp is <code>null</code> or the percentage is negative or not a number
     */
    public synchronized long calculateRemainingTime(Date timestamp, double percentage) {
        validateTimestamp(timestamp);
        final Duration result = calculateRemainingTime(timestamp.toInstant(), percentage);
        if (result == null) {
            return 0;
        }

        return result.toMillis();
    }


    /**
     * Estimate the end time by a linear extrapolation of the elapsed time.
     *
     * @param now the current time
     * @param percentage the valid percentage between 0 and 100
     * @return the estimated end time or <code>null</code> if it can not be estimated (0 percent)
     */
    private Instant estimateEndTime(Instant now, double percentage) {
        if (percentage <= 0.0) {
            return null;
        }

        long elapsedNanos = Duration.between(startTime, now).toNanos();
        if (elapsedNanos < 0) {
            // the clock went backwards or the start time is in the future
            elapsedNanos = 0;
        }

        final long totalNanos = Math.round(elapsedNanos / percentage * HUNDRED_PERCENT);
        return startTime.plusNanos(totalNanos);
    }


    /**
     * Validate the percentage.
     *
     * @param percentage the percentage
     * @return the percentage, a value above 100 is capped to 100
     * @throws IllegalArgumentException in case the percentage is negative or not a number
     */
    private double validatePercentage(double percentage) {
        if (Double.isNaN(percentage) || percentage < 0.0) {
            throw new IllegalArgumentException("Invalid percentage " + percentage + ", it must be between 0 and 100!");
        }

        if (percentage > HUNDRED_PERCENT) {
            return HUNDRED_PERCENT;
        }

        return percentage;
    }


    /**
     * Validate the timestamp.
     *
     * @param timestamp the timestamp
     * @throws IllegalArgumentException in case the timestamp is <code>null</code>
     */
    private void validateTimestamp(Object timestamp) {
        if (timestamp == null) {
            throw new IllegalArgumentException("Invalid timestamp, it must not be null!");
        }
    }


    /**
     * Convert a date to an instant.
     *
     * @param date the date or <code>null</code>
     * @return the instant or <code>null</code>
     */
    private static Instant toInstant(Date date) {
        if (date == null) {
            return null;
        }

        return date.toInstant();
    }
}
