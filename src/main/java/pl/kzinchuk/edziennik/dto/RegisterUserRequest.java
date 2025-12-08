package pl.kzinchuk.edziennik.dto;

import lombok.Data;

@Data
public class RegisterUserRequest {
    private String username;
    private String tempPassword; // Hasło tymczasowe
    private String role;         // "TEACHER", "STUDENT"
    // ID osoby, którą łączymy z kontem
    private Long teacherId;
    private Long studentId;
}