package edu.iiitb.alumni.dto;

import java.time.LocalDate;

public record AlumniOrganisationResponse(Long id, Long organisationId, String organisationName,
                                         String position, LocalDate joiningDate, LocalDate leavingDate) {
}
