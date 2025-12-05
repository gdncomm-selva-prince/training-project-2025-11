package com.blibli.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterDTO {

    @Email
    @NotBlank
    private String email;
    @Size(min = 8,message = "Password must be at least 8 characters")
    @NotBlank
    private String password;
    @NotBlank
    private String firstname;
    private String lastname;
}
