package com.smarttrip.smarttrip.dto.request;
import jakarta.validation.constraints.*;
public record ResetCredentialsRequest(@NotBlank @Size(max=100) String username,
    @Size(min=1,max=128) String newPassword) {}
