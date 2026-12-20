package com.smartERP.Backend.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class CompanyDTO {

    public record CompanyRequest(
            @NotBlank(message = "Company name is required!.") @Size(max = 150) String name,

            @Size(max = 20) String gstNumber,

            @NotBlank(message = "Financial Year is required!") @Size(max = 25) String financialYear,

            @NotBlank(message = "Address is required!") @Size(max = 255) String address,

            @NotBlank(message = "State is required!") @Size(max = 80) String state,

            @NotBlank(message = "Contact Information is required!") @Size(max = 120) String contactInfo) {
    }

    public record CompanyResponse(
            long id,
            long ownerId,
            String name,
            String gstNumber,
            String financialYear,
            String address,
            String state,
            String contactInfo,
            boolean selected,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
    }
}
