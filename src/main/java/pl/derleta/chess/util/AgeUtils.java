package pl.derleta.chess.util;

import java.sql.Date;
import java.time.LocalDate;
import java.time.Period;

/**
 * Utility class for operations related to age calculations.
 *
 * This class provides static methods to calculate and work with
 * age-related operations. It is not meant to be instantiated.
 */
public final class AgeUtils {

    private AgeUtils() {}

    /**
     * Calculates the age in years based on the given birth date.
     *
     * @param birthDate the date of birth; must not be null
     * @return the calculated age in years, or 0 if the birthDate is null or if the calculated age is negative
     */
    public static int calculateAge(Date birthDate) {
        if (birthDate == null) return 0;
        LocalDate birth = birthDate.toLocalDate();
        LocalDate now = LocalDate.now();
        int years = Period.between(birth, now).getYears();
        return Math.max(years, 0);
    }

}
