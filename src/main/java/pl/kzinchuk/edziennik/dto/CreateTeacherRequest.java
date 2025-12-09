package pl.kzinchuk.edziennik.dto;

import lombok.Data;

import java.util.Set;

@Data
public class CreateTeacherRequest {
    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private Set<Long> subjectIds;
}