/*
 * ChristianHolidays.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.datetime;

import java.time.LocalDate;
import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;


/**
 * Calculates the Christian holidays of a year, see {@link ChristianHoliday}. Easter Sunday is calculated with the
 * Meeus/Jones/Butcher algorithm, which is valid for the Gregorian calendar (1583 or later).
 *
 * @author patrick
 */
public final class ChristianHolidays {

    /** The first supported year: the first full year of the Gregorian calendar. */
    public static final int MIN_YEAR = 1583;


    /**
     * Private class, the only instance of the singleton which will be created by accessing the holder class.
     */
    private static final class HOLDER {
        static final ChristianHolidays INSTANCE = new ChristianHolidays();
    }


    /**
     * Constructor
     */
    private ChristianHolidays() {
        // NOP
    }


    /**
     * Get the instance.
     *
     * @return the instance
     */
    public static ChristianHolidays getInstance() {
        return HOLDER.INSTANCE;
    }


    /**
     * Get the date of Easter Sunday (Meeus/Jones/Butcher algorithm).
     *
     * @param year the year (Gregorian calendar, 1583 or later)
     * @return the date of Easter Sunday
     * @throws IllegalArgumentException in case the year is before 1583
     */
    public LocalDate getEasterSunday(int year) {
        validateYear(year);

        final int a = year % 19;
        final int b = year / 100;
        final int c = year % 100;
        final int d = b / 4;
        final int e = b % 4;
        final int f = (b + 8) / 25;
        final int g = (b - f + 1) / 3;
        final int h = (19 * a + b - d - g + 15) % 30;
        final int i = c / 4;
        final int k = c % 4;
        final int l = (32 + 2 * e + 2 * i - h - k) % 7;
        final int m = (a + 11 * h + 22 * l) / 451;

        // Easter Sunday is between March 22 and April 25
        final int month = (h + l - 7 * m + 114) / 31;
        final int day = ((h + l - 7 * m + 114) % 31) + 1;
        return LocalDate.of(year, month, day);
    }


    /**
     * Get all Christian holidays of a year in chronological order.
     *
     * @param year the year (Gregorian calendar, 1583 or later)
     * @return the holidays sorted by date, unmodifiable
     * @throws IllegalArgumentException in case the year is before 1583
     */
    public SortedMap<LocalDate, ChristianHoliday> getHolidays(int year) {
        validateYear(year);

        final SortedMap<LocalDate, ChristianHoliday> holidays = new TreeMap<>();
        for (ChristianHoliday holiday : ChristianHoliday.values()) {
            holidays.put(holiday.getDate(year), holiday);
        }

        return Collections.unmodifiableSortedMap(holidays);
    }


    /**
     * Validate the year.
     *
     * @param year the year
     * @throws IllegalArgumentException in case the year is before 1583
     */
    static void validateYear(int year) {
        if (year < MIN_YEAR) {
            throw new IllegalArgumentException("Invalid year " + year + ", it must be " + MIN_YEAR + " or later (Gregorian calendar)!");
        }
    }
}
