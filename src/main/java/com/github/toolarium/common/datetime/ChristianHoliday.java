/*
 * ChristianHoliday.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.datetime;

import java.time.LocalDate;
import java.time.Month;
import java.time.MonthDay;


/**
 * Defines the Christian holidays, either with a fixed date or relative to Easter Sunday. The constants are in
 * chronological order within a year.
 *
 * @author patrick
 */
public enum ChristianHoliday {
    /** Epiphany: January 6. */
    EPIPHANY(MonthDay.of(Month.JANUARY, 6)),

    /** Ash Wednesday: 46 days before Easter Sunday. */
    ASH_WEDNESDAY(-46),

    /** Palm Sunday: 7 days before Easter Sunday. */
    PALM_SUNDAY(-7),

    /** Maundy Thursday: 3 days before Easter Sunday. */
    MAUNDY_THURSDAY(-3),

    /** Good Friday: 2 days before Easter Sunday. */
    GOOD_FRIDAY(-2),

    /** Easter Sunday. */
    EASTER_SUNDAY(0),

    /** Easter Monday: 1 day after Easter Sunday. */
    EASTER_MONDAY(1),

    /** Ascension Day: 39 days after Easter Sunday. */
    ASCENSION_DAY(39),

    /** Whit Sunday: 49 days after Easter Sunday. */
    WHIT_SUNDAY(49),

    /** Whit Monday: 50 days after Easter Sunday. */
    WHIT_MONDAY(50),

    /** Corpus Christi: 60 days after Easter Sunday. */
    CORPUS_CHRISTI(60),

    /** Assumption: August 15. */
    ASSUMPTION(MonthDay.of(Month.AUGUST, 15)),

    /** All Saints: November 1. */
    ALL_SAINTS(MonthDay.of(Month.NOVEMBER, 1)),

    /** Immaculate Conception: December 8. */
    IMMACULATE_CONCEPTION(MonthDay.of(Month.DECEMBER, 8)),

    /** Christmas Eve: December 24. */
    CHRISTMAS_EVE(MonthDay.of(Month.DECEMBER, 24)),

    /** Christmas Day: December 25. */
    CHRISTMAS_DAY(MonthDay.of(Month.DECEMBER, 25)),

    /** Boxing Day: December 26. */
    BOXING_DAY(MonthDay.of(Month.DECEMBER, 26));

    private final MonthDay fixedDate;
    private final int easterOffset;


    /**
     * Constructor for a holiday with a fixed date.
     *
     * @param fixedDate the fixed date
     */
    ChristianHoliday(MonthDay fixedDate) {
        this.fixedDate = fixedDate;
        this.easterOffset = 0;
    }


    /**
     * Constructor for a holiday relative to Easter Sunday.
     *
     * @param easterOffset the offset in days to Easter Sunday
     */
    ChristianHoliday(int easterOffset) {
        this.fixedDate = null;
        this.easterOffset = easterOffset;
    }


    /**
     * Check if the holiday has a fixed date.
     *
     * @return true if it has a fixed date, false if it is relative to Easter Sunday
     */
    public boolean isFixedDate() {
        return fixedDate != null;
    }


    /**
     * Get the date of the holiday in the given year.
     *
     * @param year the year (Gregorian calendar, 1583 or later)
     * @return the date
     * @throws IllegalArgumentException in case the year is before 1583
     */
    public LocalDate getDate(int year) {
        ChristianHolidays.validateYear(year);
        if (fixedDate != null) {
            return fixedDate.atYear(year);
        }

        return ChristianHolidays.getInstance().getEasterSunday(year).plusDays(easterOffset);
    }
}
