package edu.iiitb.alumni.dto;

public record EducationResponse(Long id, String degree, String collegeName,
                                Integer joiningYear, Integer passingYear, String address) {
}
