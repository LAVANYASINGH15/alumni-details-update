package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ContactUpdateRequest(
        @NotBlank(message = "Contact number is required")
        @Pattern(regexp = "^\\+?[0-9]{10,13}$",
                message = "Enter 10 to 13 digits, optionally starting with +")
        String contactNumber) {
}
