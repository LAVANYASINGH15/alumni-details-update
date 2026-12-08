package edu.iiitb.alumni.dto;

import java.util.List;

public record AlumniProfileResponse(Long id, String rollNumber, String firstName, String lastName,
                                    String email, String contactNumber,
                                    List<EducationResponse> education,
                                    List<AlumniOrganisationResponse> organisations) {
}
