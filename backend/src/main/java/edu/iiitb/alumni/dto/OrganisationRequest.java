package edu.iiitb.alumni.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganisationRequest(
        @NotBlank(message = "Organisation name is required")
        @Size(max = 150, message = "Name must be at most 150 characters")
        String name,

        @Size(max = 255, message = "Address must be at most 255 characters")
        String address) {
}
