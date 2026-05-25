package com.smarthire.dto.request;

import com.smarthire.entity.JobApplication;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

public class AuthRequest {

    @Data
    public static class Register {
        @NotBlank private String username;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6) private String password;
        private String fullName;
    }

    @Data
    public static class Login {
        @NotBlank private String username;
        @NotBlank private String password;
    }
}
