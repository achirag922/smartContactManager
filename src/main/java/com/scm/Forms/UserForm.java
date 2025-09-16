package com.scm.Forms;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserForm {

    @NotBlank(message = "Name is required")
    @Size(min = 3, message = "Minimum 3 characters is required")
    private String name;

    @Email(message = "Invalid email address")
    private String email;
    @NotBlank(message = "password is required")
    @Size(min = 6, message = "Minimum 6 characters is required")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Size(min = 8, max = 12, message = "Invalid phone number")
    private String phoneNumber;

    @NotBlank(message = "About is required")
    private String about;
}
