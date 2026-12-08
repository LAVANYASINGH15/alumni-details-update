package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** leavingDate = null means the alumnus is currently working at the organisation. */
public record AlumniOrganisationRequest(
        @NotNull(message = "Select an organisation")
        Long organisationId,

        @NotBlank(message = "Position is required")
        @Size(max = 100, message = "Position must be at most 100 characters")
        String position,

        @NotNull(message = "Joining date is required")
        @PastOrPresent(message = "Joining date cannot be in the future")
        LocalDate joiningDate,

        @PastOrPresent(message = "Leaving date cannot be in the future")
        LocalDate leavingDate) {
}
