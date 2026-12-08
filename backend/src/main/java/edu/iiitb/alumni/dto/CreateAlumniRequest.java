package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Admin registers an alumnus (creates student + alumni + login account in one step). */
public record CreateAlumniRequest(
        @NotBlank(message = "Roll number is required")
        @Size(max = 50, message = "Roll number must be at most 50 characters")
        String rollNumber,

        @NotBlank(message = "First name is required")
        @Size(max = 100, message = "First name must be at most 100 characters")
        String firstName,

        @Size(max = 100, message = "Last name must be at most 100 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        @Pattern(regexp = "^(\\+?[0-9]{10,13})?$",
                message = "Enter 10 to 13 digits, optionally starting with +")
        String contactNumber) {
}
