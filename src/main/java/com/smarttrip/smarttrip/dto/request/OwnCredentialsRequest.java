package com.smarttrip.smarttrip.dto.request;
import jakarta.validation.constraints.*;
public record OwnCredentialsRequest(@NotBlank @Size(max=100) String username,
    @NotBlank @Size(max=128) String currentPassword,
    @Size(min=1,max=128) String newPassword) {}
