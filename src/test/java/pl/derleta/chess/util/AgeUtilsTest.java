package pl.derleta.chess.util;

import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AgeUtilsTest {

    @Test
    void calculateAge_returnsCorrectAge_forPastDate() {
        // Arrange
        LocalDate birth = LocalDate.of(2000, 6, 1);
        int expectedAge = LocalDate.now().getYear() - 2000;
        if (LocalDate.now().getDayOfYear() < birth.getDayOfYear()) {
            expectedAge--;
        }

        // Act
        int actualAge = AgeUtils.calculateAge(Date.valueOf(birth));

        // Assert
        assertEquals(expectedAge, actualAge);
    }

    @Test
    void calculateAge_returnsZero_whenBirthDateIsNull() {
        // Arrange

        // Act
        int age = AgeUtils.calculateAge(null);

        // Assert
        assertEquals(0, age);
    }

    @Test
    void calculateAge_returnsZero_forTodayBirthDate() {
        // Arrange
        LocalDate today = LocalDate.now();

        // Act
        int age = AgeUtils.calculateAge(Date.valueOf(today));

        // Assert
        assertEquals(0, age);
    }

    @Test
    void calculateAge_returnsZero_forFutureBirthDate() {
        // Arrange
        LocalDate future = LocalDate.now().plusYears(5);

        // Act 
        int age = AgeUtils.calculateAge(Date.valueOf(future));

        // Assert
        assertEquals(0, age);
    }
}