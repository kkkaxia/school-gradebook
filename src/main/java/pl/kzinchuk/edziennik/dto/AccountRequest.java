package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import pl.kzinchuk.edziennik.model.Role;

import java.util.Set;

/**
 * Data of a new or edited account. The class applies to pupils, subjects and the supervised class to teachers,
 * children to parents. A password given here is temporary: its owner has to change it.
 */
public record AccountRequest(
        @NotBlank(message = "Podaj imię") @Size(max = 100) String firstName,
        @NotBlank(message = "Podaj nazwisko") @Size(max = 100) String lastName,
        @NotBlank(message = "Podaj email") @Email(message = "Niepoprawny email") @Size(max = 254) String email,
        String password,
        Role role,
        Long classId,
        Set<Long> subjectIds,
        Long supervisedClassId,
        Set<Long> studentIds) {

    public AccountRequest {
        subjectIds = subjectIds == null ? Set.of() : Set.copyOf(subjectIds);
        studentIds = studentIds == null ? Set.of() : Set.copyOf(studentIds);
    }

    public AccountRequest withRole(Role role) {
        return new AccountRequest(firstName, lastName, email, password, role,
                classId, subjectIds, supervisedClassId, studentIds);
    }
}
