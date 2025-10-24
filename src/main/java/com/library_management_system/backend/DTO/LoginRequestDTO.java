package com.library_management_system.backend.DTO;
import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class LoginRequestDTO {
    private String email;
    private String password;
}
