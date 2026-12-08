package edu.iiitb.alumni.service;

import edu.iiitb.alumni.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidationRulesTest {

    @Test
    void passingYearBeforeJoiningYearIsRejected() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> ValidationRules.checkEducationYears(2020, 2018, 2026));
        assertEquals("passingYear", ex.getField());
    }

    @Test
    void passingYearInTheFutureIsRejected() {
        assertThrows(BadRequestException.class,
                () -> ValidationRules.checkEducationYears(2020, 2030, 2026));
    }

    @Test
    void validYearsAreAccepted() {
        assertDoesNotThrow(() -> ValidationRules.checkEducationYears(2018, 2022, 2026));
    }

    @Test
    void leavingDateBeforeJoiningDateIsRejected() {
        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> ValidationRules.checkWorkDates(LocalDate.of(2022, 5, 1), LocalDate.of(2021, 1, 1)));
        assertEquals("leavingDate", ex.getField());
    }

    @Test
    void currentJobWithoutLeavingDateIsAccepted() {
        assertDoesNotThrow(() -> ValidationRules.checkWorkDates(LocalDate.of(2022, 5, 1), null));
    }
}
