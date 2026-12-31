package com.inventory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SupplierRequest(
        @NotBlank(message = "Supplier name is required")
        @Size(max = 150, message = "Supplier name must not exceed 150 characters")
        String name,

        @Size(max = 150, message = "Contact person must not exceed 150 characters")
        String contactPerson,

        @Size(max = 255, message = "Email must not exceed 255 characters")
        @Pattern(
                regexp = "^\\s*$|^\\s*[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\s*$",
                message = "Email format is invalid"
        )
        String email,

        @Size(max = 20, message = "Phone number must not exceed 20 characters")
        String phone,

        @Size(max = 2000, message = "Address must not exceed 2000 characters")
        String address
) {
}
