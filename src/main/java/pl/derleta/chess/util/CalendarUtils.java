package pl.derleta.chess.util;

import pl.derleta.chess.domain.model.temp.TempCalendarEvent;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;


/**
 * A utility class that provides various helper methods for working with dates
 * and calendar-related operations. This class includes methods for finding
 * days of the week, generating lists of days in specific weeks, and calculating
 * complete weeks within a given month.
 * <p>
 * This class cannot be instantiated.
 */
public final class CalendarUtils {

    private CalendarUtils() {
    }

    /**
     * Retrieves a `Date` object corresponding to a specific year and a calendar event's month and week.
     *
     * @param year the year for which the date is to be retrieved
     * @param tempCalendarEvent an instance of `TempCalendarEvent` containing details about the month and week
     * @return a `Date` object representing the desired date based on the provided year and calendar event
     * @throws IllegalArgumentException if the month or week in the `TempCalendarEvent` is invalid
     */
    public static Date getDate(Integer year, TempCalendarEvent tempCalendarEvent) {
        int month = tempCalendarEvent.month();
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }
        Month mont = Month.of(month);
        LocalDate localDate = getDayOfWeek(year, mont, tempCalendarEvent.week());
        return Date.valueOf(localDate);
    }

    /**
     * Retrieves the first occurrence of a specific day of the week in a given week of a month and year.
     *
     * @param year  the year for which the day of the week is to be retrieved
     * @param month the month in the specified year for which the day of the week is to be retrieved
     * @param week  the week number in the specified month (1-indexed)
     * @return the `LocalDate` representing the first occurrence of the specified day of the week in the given week,
     * or null if no such day is found
     * @throws IllegalArgumentException if the week number is invalid or out of range for the given month
     */
    public static LocalDate getDayOfWeek(int year, Month month, int week) {
        var weekDays = getWeekOfMonth(year, month, week);
        return getDay(weekDays, DayOfWeek.MONDAY);
    }

    /**
     * Finds and returns a `LocalDate` from a given list of days that matches the specified day of the week.
     *
     * @param weekDays  a list of `LocalDate` objects representing the days to search
     * @param dayOfWeek the specific `DayOfWeek` to look for in the list
     * @return the `LocalDate`, which corresponds to the specified day of the week, or null if no match is found
     */
    public static LocalDate getDay(List<LocalDate> weekDays, DayOfWeek dayOfWeek) {
        for (LocalDate date : weekDays) {
            if (date.getDayOfWeek() == dayOfWeek) {
                return date;
            }
        }
        return null;
    }

    /**
     * Retrieves the dates that constitute a specific week of a given month and year.
     *
     * @param year  the year for which the week is to be retrieved
     * @param month the month in the specified year for which the week is to be retrieved
     * @param week  the week number in the specified month (1-indexed)
     * @return a list of dates representing the days in the specified week of the month
     * @throws IllegalArgumentException if the provided week number is invalid or out of range
     */
    public static List<LocalDate> getWeekOfMonth(int year, Month month, int week) {
        Map<Integer, LocalDate> fullWeeks = getFourWeeksOfMonth(year, month);
        List<LocalDate> days = new ArrayList<>(fullWeeks.values());
        int start = (week - 1) * 7;
        int end = start + 7;
        if (start < 0 || end > days.size()) {
            throw new IllegalArgumentException("Uncorrected week number");
        }
        return days.subList(start, end);
    }

    /**
     * Generates a mapping of the days of the month to their corresponding dates,
     * representing all the complete weeks (28 days) from the start of the month.
     *
     * @param year  the year for which the weeks of the month are to be calculated
     * @param month the month for which the weeks of the month are to be calculated
     * @return a map where the keys are the day numbers (1 to 28) and values are corresponding LocalDate objects
     */
    public static Map<Integer, LocalDate> getFourWeeksOfMonth(int year, Month month) {
        Map<Integer, LocalDate> result = new java.util.LinkedHashMap<>();
        int lengthOfMonth = month.length(java.time.Year.isLeap(year));
        for (int startDay = 1; startDay <= lengthOfMonth - 27; startDay++) {
            java.time.LocalDate start = java.time.LocalDate.of(year, month, startDay);
            java.time.LocalDate end = start.plusDays(27);
            if (end.getMonth() == month) {
                for (int i = 0; i < 28; i++) {
                    java.time.LocalDate current = start.plusDays(i);
                    result.put(current.getDayOfMonth(), current);
                }
                break;
            }
        }
        return result;
    }

}
