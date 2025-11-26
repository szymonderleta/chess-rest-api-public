package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;
import pl.derleta.chess.domain.model.temp.TempCalendarEvent;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class CalendarUtilsTest {

    @Test
    void getDate_validJanuaryFirstWeek_returnsCorrectDate() {
        // Arrange
        int year = 2025;
        TempCalendarEvent event = new TempCalendarEvent(
                1, // id
                1, // tournamentId
                1, // phaseId
                1, // round
                1, // month (January)
                1, // week
                1  // dayOfWeek (np. Monday)
        );

        // Act
        Date result = CalendarUtils.getDate(year, event);

        // Assert
        assertEquals(Date.valueOf(LocalDate.of(2025, 1, 6)), result);
    }

    @Test
    void getDate_validFebruaryLeapYearSecondWeek_returnsCorrectDate() {
        // Arrange
        int year = 2024;
        TempCalendarEvent event = new TempCalendarEvent(
                2, // id
                1, // tournamentId
                1, // phaseId
                1, // round
                2, // month (January)
                2, // week
                1  // dayOfWeek (np. Monday)
        );
        // Act
        Date result = CalendarUtils.getDate(year, event);

        // Assert
        assertEquals(Date.valueOf(LocalDate.of(2024, 2, 12)), result);
    }

    @Test
    void getDate_invalidWeek_throwsException() {
        // Arrange
        int year = 2025;
        TempCalendarEvent event = new TempCalendarEvent(
                1, // id
                1, // tournamentId
                1, // phaseId
                1, // round
                1, // month (January)
                5, // week
                1  // dayOfWeek (np. Monday)
        );
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> CalendarUtils.getDate(year, event));
    }

    @Test
    @SuppressWarnings("ConstantConditions")
    void getDate_nullEvent_throwsException() {
        // Arrange
        int year = 2025;

        // Act & Assert
        assertThrows(NullPointerException.class, () -> CalendarUtils.getDate(year, null));
    }

    @Test
    void getDate_invalidMonthBelowRange_throwsException() {
        int year = 2025;
        TempCalendarEvent event = new TempCalendarEvent(
                1, // id
                1, // tournamentId
                1, // phaseId
                1, // round
                0, // month (invalid, below range)
                1, // week
                1  // dayOfWeek
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CalendarUtils.getDate(year, event));
        assertEquals("Month must be between 1 and 12", ex.getMessage());
    }

    @Test
    void getDate_invalidMonthAboveRange_throwsException() {
        int year = 2025;
        TempCalendarEvent event = new TempCalendarEvent(
                1, // id
                1, // tournamentId
                1, // phaseId
                1, // round
                13, // month (invalid, above range)
                1,  // week
                1   // dayOfWeek
        );

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CalendarUtils.getDate(year, event));
        assertEquals("Month must be between 1 and 12", ex.getMessage());
    }

    @Test
    void getDayOfWeek_firstWeekJanuary2025_returnsFirstMonday() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 1;

        // Act
        LocalDate result = CalendarUtils.getDayOfWeek(year, month, week);

        // Assert
        assertEquals(LocalDate.of(2025, 1, 6), result);
    }

    @Test
    void getDayOfWeek_fourthWeekJanuary2025_returnsFourthMonday() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 4;

        // Act
        LocalDate result = CalendarUtils.getDayOfWeek(year, month, week);

        // Assert
        assertEquals(LocalDate.of(2025, 1, 27), result);
    }

    @Test
    void getDayOfWeek_februaryLeapYear_returnsCorrectMonday() {
        // Arrange
        int year = 2024;
        Month month = Month.FEBRUARY;
        int week = 2;

        // Act
        LocalDate result = CalendarUtils.getDayOfWeek(year, month, week);

        // Assert
        assertEquals(LocalDate.of(2024, 2, 12), result);
    }

    @Test
    void getDayOfWeek_invalidWeek_throwsException() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 5;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> CalendarUtils.getDayOfWeek(year, month, week));
    }

    @Test
    void getDayOfWeek_weekWithoutMonday_returnsNull() {
        // Arrange

        // Act
        LocalDate result = CalendarUtils.getDay(
                java.util.Arrays.asList(
                        LocalDate.of(2025, 1, 1), // Wednesday
                        LocalDate.of(2025, 1, 2), // Thursday
                        LocalDate.of(2025, 1, 3), // Friday
                        LocalDate.of(2025, 1, 4), // Saturday
                        LocalDate.of(2025, 1, 5), // Sunday
                        LocalDate.of(2025, 1, 7), // Tuesday
                        LocalDate.of(2025, 1, 8)  // Wednesday
                ),
                java.time.DayOfWeek.MONDAY
        );

        // Assert
        assertNull(result);
    }

    @Test
    void getFourWeeksOfMonth_februaryNonLeapYear_returns28Days() {
        // Arrange
        int year = 2023;
        Month month = Month.FEBRUARY;

        // Act
        Map<Integer, LocalDate> result = CalendarUtils.getFourWeeksOfMonth(year, month);

        // Assert
        assertEquals(28, result.size());
        assertEquals(LocalDate.of(2023, 2, 1), result.get(1));
        assertEquals(LocalDate.of(2023, 2, 28), result.get(28));
    }

    @Test
    void getFourWeeksOfMonth_februaryLeapYear_returns28Days() {
        // Arrange
        int year = 2024;
        Month month = Month.FEBRUARY;

        // Act
        Map<Integer, LocalDate> result = CalendarUtils.getFourWeeksOfMonth(year, month);

        // Assert
        assertEquals(28, result.size());
        assertEquals(LocalDate.of(2024, 2, 1), result.get(1));
        assertEquals(LocalDate.of(2024, 2, 28), result.get(28));
        assertNull(result.get(29));
    }

    @Test
    void getFourWeeksOfMonth_monthWith31Days_returns28Days() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;

        // Act
        Map<Integer, LocalDate> result = CalendarUtils.getFourWeeksOfMonth(year, month);

        // Assert
        assertEquals(28, result.size());
        assertEquals(LocalDate.of(2025, 1, 1), result.get(1));
        assertEquals(LocalDate.of(2025, 1, 28), result.get(28));
        assertNull(result.get(29));
    }

    @Test
    void getWeekOfMonth_firstWeek_returnsFirst7Days() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 1;

        // Act
        List<LocalDate> result = CalendarUtils.getWeekOfMonth(year, month, week);

        // Assert
        assertEquals(7, result.size());
        assertEquals(LocalDate.of(2025, 1, 1), result.get(0));
        assertEquals(LocalDate.of(2025, 1, 7), result.get(6));
    }

    @Test
    void getWeekOfMonth_fourthWeek_returnsLast7Days() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 4;

        // Act
        List<LocalDate> result = CalendarUtils.getWeekOfMonth(year, month, week);

        // Assert
        assertEquals(7, result.size());
        assertEquals(LocalDate.of(2025, 1, 22), result.get(0));
        assertEquals(LocalDate.of(2025, 1, 28), result.get(6));
    }

    @Test
    void getWeekOfMonth_invalidWeek_throwsException() {
        // Arrange
        int year = 2025;
        Month month = Month.JANUARY;
        int week = 5;

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> CalendarUtils.getWeekOfMonth(year, month, week));
    }

    @Test
    void getDay_weekContainsDayOfWeek_returnsCorrectDate() {
        // Arrange
        List<LocalDate> week = Arrays.asList(
                LocalDate.of(2025, 1, 1), // Wednesday
                LocalDate.of(2025, 1, 2), // Thursday
                LocalDate.of(2025, 1, 3), // Friday
                LocalDate.of(2025, 1, 4), // Saturday
                LocalDate.of(2025, 1, 5), // Sunday
                LocalDate.of(2025, 1, 6), // Monday
                LocalDate.of(2025, 1, 7)  // Tuesday
        );

        // Act
        LocalDate result = CalendarUtils.getDay(week, DayOfWeek.FRIDAY);

        // Assert
        assertEquals(LocalDate.of(2025, 1, 3), result);
    }

    @Test
    void getDay_weekDoesNotContainDayOfWeek_returnsNull() {
        // Arrange
        List<LocalDate> weekWithoutSunday = Arrays.asList(
                LocalDate.of(2025, 1, 1), // Wednesday
                LocalDate.of(2025, 1, 2), // Thursday
                LocalDate.of(2025, 1, 3), // Friday
                LocalDate.of(2025, 1, 4), // Saturday
                LocalDate.of(2025, 1, 6), // Monday
                LocalDate.of(2025, 1, 7), // Tuesday
                LocalDate.of(2025, 1, 8)  // Wednesday
        );

        // Act
        LocalDate result2 = CalendarUtils.getDay(weekWithoutSunday, DayOfWeek.SUNDAY);

        // Assert
        assertNull(result2);
    }

}
