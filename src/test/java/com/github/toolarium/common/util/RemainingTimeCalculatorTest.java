/*
 * RemainingTimeCalculatorTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link RemainingTimeCalculator}.
 *
 * @author patrick
 */
public class RemainingTimeCalculatorTest {
    private static final Instant START = Instant.parse("2026-01-01T10:00:00Z");


    /**
     * Test the linear estimate.
     */
    @Test
    public void testEstimate() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock);
        assertEquals(START, calculator.getStartTime());

        clock.advance(Duration.ofMinutes(10));
        assertEquals(START.plus(Duration.ofMinutes(40)), calculator.calculateEndTime(25));
        assertEquals(Duration.ofMinutes(30), calculator.calculateRemainingTime(25));

        clock.advance(Duration.ofMinutes(10));
        assertEquals(START.plus(Duration.ofMinutes(25)), calculator.calculateEndTime(80));
        assertEquals(Duration.ofMinutes(5), calculator.calculateRemainingTime(80));
        assertEquals(Duration.ofMinutes(60), calculator.calculateRemainingTime(25));
    }


    /**
     * Test 0 percent can not be estimated, 100 percent and more is finished.
     */
    @Test
    public void testBoundaries() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock);
        clock.advance(Duration.ofMinutes(5));

        assertNull(calculator.calculateEndTime(0));
        assertNull(calculator.calculateRemainingTime(0));
        assertEquals(START.plus(Duration.ofMinutes(5)), calculator.calculateEndTime(100));
        assertEquals(Duration.ZERO, calculator.calculateRemainingTime(100));
        assertEquals(START.plus(Duration.ofMinutes(5)), calculator.calculateEndTime(150));
        assertEquals(Duration.ZERO, calculator.calculateRemainingTime(150));
    }


    /**
     * Test invalid percentages and an invalid clock.
     */
    @Test
    public void testInvalid() {
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(new TestClock(START));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> calculator.calculateEndTime(-1));
        assertEquals("Invalid percentage -1.0, it must be between 0 and 100!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateRemainingTime(-0.1));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateEndTime(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateRemainingTime(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new RemainingTimeCalculator((Clock) null));
        assertThrows(IllegalArgumentException.class, () -> new RemainingTimeCalculator(null, START));
    }


    /**
     * Test end and restart.
     */
    @Test
    public void testEndAndStart() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock);
        clock.advance(Duration.ofMinutes(7));
        calculator.end();
        clock.advance(Duration.ofMinutes(3));

        assertEquals(START.plus(Duration.ofMinutes(7)), calculator.calculateEndTime(10));
        assertEquals(Duration.ZERO, calculator.calculateRemainingTime(10));
        assertEquals(START.plus(Duration.ofMinutes(7)), calculator.calculateEndTime(0));

        calculator.start();
        assertEquals(START.plus(Duration.ofMinutes(10)), calculator.getStartTime());
        clock.advance(Duration.ofMinutes(1));
        assertEquals(Duration.ofMinutes(1), calculator.calculateRemainingTime(50));
    }


    /**
     * Test that a clock going backwards does not give a negative remaining time.
     */
    @Test
    public void testClockBackwards() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock);
        clock.advance(Duration.ofMinutes(-5));
        assertEquals(START, calculator.calculateEndTime(50));
        assertEquals(Duration.ofMinutes(5), calculator.calculateRemainingTime(50));
    }


    /**
     * Test the constructors with a given start time.
     */
    @Test
    public void testStartTime() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock, START.minus(Duration.ofMinutes(20)));
        assertEquals(START.minus(Duration.ofMinutes(20)), calculator.getStartTime());
        assertEquals(Duration.ofMinutes(20), calculator.calculateRemainingTime(50));
        assertEquals(START, new RemainingTimeCalculator(clock, null).getStartTime());

        Instant start = Instant.now().minusSeconds(60);
        assertEquals(start, new RemainingTimeCalculator(start).getStartTime());
        assertEquals(start.toEpochMilli(), new RemainingTimeCalculator(Date.from(start)).getStartTime().toEpochMilli());
        assertNotNull(new RemainingTimeCalculator((Instant) null).getStartTime());
        assertNotNull(new RemainingTimeCalculator((Date) null).getStartTime());
    }


    /**
     * Test the overloads with an explicit Instant timestamp.
     */
    @Test
    public void testInstantTimestamp() {
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(new TestClock(START));
        Instant timestamp = START.plus(Duration.ofMinutes(10));
        assertEquals(START.plus(Duration.ofMinutes(40)), calculator.calculateEndTime(timestamp, 25));
        assertEquals(Duration.ofMinutes(30), calculator.calculateRemainingTime(timestamp, 25));
        assertNull(calculator.calculateEndTime(timestamp, 0));
        assertNull(calculator.calculateRemainingTime(timestamp, 0));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateEndTime((Instant) null, 25));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateRemainingTime((Instant) null, 25));
    }


    /**
     * Test the jptools compatible overloads with a Date timestamp.
     */
    @Test
    public void testDateTimestamp() {
        TestClock clock = new TestClock(START);
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(clock);
        Date timestamp = Date.from(START.plus(Duration.ofMinutes(10)));
        assertEquals(Date.from(START.plus(Duration.ofMinutes(40))), calculator.calculateEndTime(timestamp, 25));
        assertEquals(Duration.ofMinutes(30).toMillis(), calculator.calculateRemainingTime(timestamp, 25));

        // can not be estimated: null end time and 0 remaining milliseconds as in jptools
        assertNull(calculator.calculateEndTime(timestamp, 0));
        assertEquals(0L, calculator.calculateRemainingTime(timestamp, 0));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateEndTime((Date) null, 25));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateRemainingTime((Date) null, 25));
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateRemainingTime(timestamp, -1));

        clock.advance(Duration.ofMinutes(15));
        calculator.end();
        assertEquals(Date.from(START.plus(Duration.ofMinutes(15))), calculator.calculateEndTime(timestamp, 25));
        assertEquals(0L, calculator.calculateRemainingTime(timestamp, 25));
    }


    /**
     * Test that the date classes of java.sql are supported, the nanoseconds of a timestamp are kept.
     */
    @Test
    public void testSqlDates() {
        RemainingTimeCalculator calculator = new RemainingTimeCalculator(new java.sql.Date(START.toEpochMilli()));
        assertEquals(START, calculator.getStartTime());
        assertEquals(START, new RemainingTimeCalculator(new java.sql.Time(START.toEpochMilli())).getStartTime());

        java.sql.Date timestamp = new java.sql.Date(START.plus(Duration.ofMinutes(10)).toEpochMilli());
        assertEquals(Date.from(START.plus(Duration.ofMinutes(40))), calculator.calculateEndTime(timestamp, 25));
        assertEquals(Duration.ofMinutes(30).toMillis(), calculator.calculateRemainingTime(timestamp, 25));

        Instant startWithNanos = START.plusNanos(123456789);
        assertEquals(startWithNanos, new RemainingTimeCalculator(java.sql.Timestamp.from(startWithNanos)).getStartTime());
    }


    /**
     * Test the default constructor with the system clock.
     */
    @Test
    public void testSystemClock() {
        Instant before = Instant.now();
        RemainingTimeCalculator calculator = new RemainingTimeCalculator();
        assertFalse(calculator.getStartTime().isBefore(before.minusSeconds(1)));
        assertNotNull(calculator.calculateRemainingTime(50));
        assertFalse(new RemainingTimeCalculator((Date) null).getStartTime().isBefore(before.minusSeconds(1)));
    }


    /**
     * A clock which can be advanced manually.
     */
    private static final class TestClock extends Clock {
        private Instant instant;


        /**
         * Constructor
         *
         * @param instant the initial instant
         */
        TestClock(Instant instant) {
            this.instant = instant;
        }


        /**
         * Advance the clock.
         *
         * @param duration the duration to advance, negative to go backwards
         */
        void advance(Duration duration) {
            instant = instant.plus(duration);
        }


        /**
         * @see java.time.Clock#getZone()
         */
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }


        /**
         * @see java.time.Clock#withZone(java.time.ZoneId)
         */
        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }


        /**
         * @see java.time.Clock#instant()
         */
        @Override
        public Instant instant() {
            return instant;
        }
    }
}
