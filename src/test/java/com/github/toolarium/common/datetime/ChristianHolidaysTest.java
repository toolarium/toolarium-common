/*
 * ChristianHolidaysTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.datetime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.SortedMap;
import org.junit.jupiter.api.Test;


/**
 * Test the {@link ChristianHolidays} and {@link ChristianHoliday}.
 *
 * @author patrick
 */
public class ChristianHolidaysTest {

    /**
     * Test that getInstance always returns the same singleton.
     */
    @Test
    public void testSingleton() {
        assertSame(ChristianHolidays.getInstance(), ChristianHolidays.getInstance());
    }


    /**
     * Test Easter Sunday with known dates, including the earliest and latest possible dates.
     */
    @Test
    public void testEasterSunday() {
        assertEquals(LocalDate.of(1583, 4, 10), ChristianHolidays.getInstance().getEasterSunday(1583));
        assertEquals(LocalDate.of(1818, 3, 22), ChristianHolidays.getInstance().getEasterSunday(1818));
        assertEquals(LocalDate.of(1943, 4, 25), ChristianHolidays.getInstance().getEasterSunday(1943));
        assertEquals(LocalDate.of(2000, 4, 23), ChristianHolidays.getInstance().getEasterSunday(2000));
        assertEquals(LocalDate.of(2024, 3, 31), ChristianHolidays.getInstance().getEasterSunday(2024));
        assertEquals(LocalDate.of(2025, 4, 20), ChristianHolidays.getInstance().getEasterSunday(2025));
        assertEquals(LocalDate.of(2026, 4, 5), ChristianHolidays.getInstance().getEasterSunday(2026));
        assertEquals(LocalDate.of(2038, 4, 25), ChristianHolidays.getInstance().getEasterSunday(2038));
        assertEquals(LocalDate.of(2285, 3, 22), ChristianHolidays.getInstance().getEasterSunday(2285));
    }


    /**
     * Test that Easter Sunday is always a Sunday between March 22 and April 25.
     */
    @Test
    public void testEasterSundayRange() {
        for (int year = ChristianHolidays.MIN_YEAR; year <= 3000; year++) {
            LocalDate easter = ChristianHolidays.getInstance().getEasterSunday(year);
            assertEquals(DayOfWeek.SUNDAY, easter.getDayOfWeek(), "Year " + year);
            assertFalse(easter.isBefore(LocalDate.of(year, 3, 22)), "Year " + year);
            assertFalse(easter.isAfter(LocalDate.of(year, 4, 25)), "Year " + year);
        }
    }


    /**
     * Test all holidays of 2026.
     */
    @Test
    public void testHolidays2026() {
        SortedMap<LocalDate, ChristianHoliday> holidays = ChristianHolidays.getInstance().getHolidays(2026);
        assertEquals(17, holidays.size());
        assertEquals(ChristianHoliday.EPIPHANY, holidays.get(LocalDate.of(2026, 1, 6)));
        assertEquals(ChristianHoliday.ASH_WEDNESDAY, holidays.get(LocalDate.of(2026, 2, 18)));
        assertEquals(ChristianHoliday.PALM_SUNDAY, holidays.get(LocalDate.of(2026, 3, 29)));
        assertEquals(ChristianHoliday.MAUNDY_THURSDAY, holidays.get(LocalDate.of(2026, 4, 2)));
        assertEquals(ChristianHoliday.GOOD_FRIDAY, holidays.get(LocalDate.of(2026, 4, 3)));
        assertEquals(ChristianHoliday.EASTER_SUNDAY, holidays.get(LocalDate.of(2026, 4, 5)));
        assertEquals(ChristianHoliday.EASTER_MONDAY, holidays.get(LocalDate.of(2026, 4, 6)));
        assertEquals(ChristianHoliday.ASCENSION_DAY, holidays.get(LocalDate.of(2026, 5, 14)));
        assertEquals(ChristianHoliday.WHIT_SUNDAY, holidays.get(LocalDate.of(2026, 5, 24)));
        assertEquals(ChristianHoliday.WHIT_MONDAY, holidays.get(LocalDate.of(2026, 5, 25)));
        assertEquals(ChristianHoliday.CORPUS_CHRISTI, holidays.get(LocalDate.of(2026, 6, 4)));
        assertEquals(ChristianHoliday.ASSUMPTION, holidays.get(LocalDate.of(2026, 8, 15)));
        assertEquals(ChristianHoliday.ALL_SAINTS, holidays.get(LocalDate.of(2026, 11, 1)));
        assertEquals(ChristianHoliday.IMMACULATE_CONCEPTION, holidays.get(LocalDate.of(2026, 12, 8)));
        assertEquals(ChristianHoliday.CHRISTMAS_EVE, holidays.get(LocalDate.of(2026, 12, 24)));
        assertEquals(ChristianHoliday.CHRISTMAS_DAY, holidays.get(LocalDate.of(2026, 12, 25)));
        assertEquals(ChristianHoliday.BOXING_DAY, holidays.get(LocalDate.of(2026, 12, 26)));

        // chronological order equals the enum order
        assertEquals(Arrays.asList(ChristianHoliday.values()), new ArrayList<>(holidays.values()));
        assertThrows(UnsupportedOperationException.class, () -> holidays.clear());
    }


    /**
     * Test that no two holidays fall on the same day and the order is always chronological.
     */
    @Test
    public void testNoCollision() {
        for (int year = ChristianHolidays.MIN_YEAR; year <= 3000; year++) {
            SortedMap<LocalDate, ChristianHoliday> holidays = ChristianHolidays.getInstance().getHolidays(year);
            assertEquals(ChristianHoliday.values().length, holidays.size(), "Year " + year);
            assertEquals(Arrays.asList(ChristianHoliday.values()), new ArrayList<>(holidays.values()), "Year " + year);
        }
    }


    /**
     * Test the holiday weekdays and fixed dates.
     */
    @Test
    public void testHoliday() {
        assertEquals(DayOfWeek.WEDNESDAY, ChristianHoliday.ASH_WEDNESDAY.getDate(2025).getDayOfWeek());
        assertEquals(DayOfWeek.THURSDAY, ChristianHoliday.MAUNDY_THURSDAY.getDate(2025).getDayOfWeek());
        assertEquals(DayOfWeek.FRIDAY, ChristianHoliday.GOOD_FRIDAY.getDate(2025).getDayOfWeek());
        assertEquals(DayOfWeek.THURSDAY, ChristianHoliday.ASCENSION_DAY.getDate(2025).getDayOfWeek());
        assertEquals(DayOfWeek.THURSDAY, ChristianHoliday.CORPUS_CHRISTI.getDate(2025).getDayOfWeek());
        assertEquals(LocalDate.of(2025, Month.DECEMBER, 24), ChristianHoliday.CHRISTMAS_EVE.getDate(2025));
        assertTrue(ChristianHoliday.CHRISTMAS_EVE.isFixedDate());
        assertFalse(ChristianHoliday.EASTER_SUNDAY.isFixedDate());
    }


    /**
     * Test invalid years before the Gregorian calendar.
     */
    @Test
    public void testInvalidYear() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> ChristianHolidays.getInstance().getEasterSunday(1582));
        assertEquals("Invalid year 1582, it must be 1583 or later (Gregorian calendar)!", e.getMessage());
        assertThrows(IllegalArgumentException.class, () -> ChristianHolidays.getInstance().getHolidays(1582));
        assertThrows(IllegalArgumentException.class, () -> ChristianHoliday.EPIPHANY.getDate(1582));
        assertThrows(IllegalArgumentException.class, () -> ChristianHoliday.EASTER_SUNDAY.getDate(-1));
    }
}
