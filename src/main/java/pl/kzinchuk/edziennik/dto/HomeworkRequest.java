package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record HomeworkRequest(
        @NotNull(message = "Wybierz klasę") Long classId,
        @NotNull(message = "Wybierz przedmiot") Long subjectId,
        @NotBlank(message = "Wpisz treść zadania") String description,
        @NotNull(message = "Podaj termin") LocalDate deadline) {
}
