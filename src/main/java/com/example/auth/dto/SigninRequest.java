
package com.example.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Step 2 + Step 4: request body and its validation rules. */
public record SigninRequest(

                @NotBlank(message = "username is required") @Size(min = 3, max = 50, message = "username must be 3-50 characters") @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "username may contain only letters, digits and _") String username,

                @NotBlank(message = "password is required") @Size(min = 6, max = 64, message = "password must be 6-64 characters") String password) {
}
