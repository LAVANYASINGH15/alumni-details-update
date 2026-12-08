package edu.iiitb.alumni.dto;

public record AlumniSummaryResponse(Long id, String rollNumber, String firstName, String lastName,
                                    String email, String contactNumber) {
}
