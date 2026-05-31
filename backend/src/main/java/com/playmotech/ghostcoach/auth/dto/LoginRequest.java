package com.playmotech.ghostcoach.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public interface EmailStep    { PasswordStep withEmail(String email); }
    public interface PasswordStep { BuildStep    withPassword(String password); }
    public interface BuildStep    { LoginRequest build(); }

    public static class Builder implements EmailStep, PasswordStep, BuildStep {

        private String email;
        private String password;

        private Builder() {}

        public static EmailStep request() { return new Builder(); }

        @Override public PasswordStep withEmail(String email)      { this.email = email; return this; }
        @Override public BuildStep    withPassword(String password) { this.password = password; return this; }

        @Override
        public LoginRequest build() {
            return new LoginRequest(email, password);
        }
    }
}
