package edu.iiitb.alumni.service;

import edu.iiitb.alumni.exception.BadRequestException;

import java.time.LocalDate;
import java.time.Year;

/** Cross-field business rules that bean validation annotations cannot express. */
public final class ValidationRules {

    private ValidationRules() {
    }

    public static void checkEducationYears(int joiningYear, int passingYear) {
        checkEducationYears(joiningYear, passingYear, Year.now().getValue());
    }

    static void checkEducationYears(int joiningYear, int passingYear, int currentYear) {
        if (passingYear < joiningYear) {
            throw new BadRequestException("passingYear", "Passing year cannot be before the joining year");
        }
        if (passingYear > currentYear) {
            throw new BadRequestException("passingYear", "Passing year cannot be in the future");
        }
    }

    public static void checkWorkDates(LocalDate joiningDate, LocalDate leavingDate) {
        if (leavingDate != null && leavingDate.isBefore(joiningDate)) {
            throw new BadRequestException("leavingDate", "Leaving date cannot be before the joining date");
        }
    }
}
