package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pl.kzinchuk.edziennik.model.GradeValue;

public record GradeRequest(
        @NotNull(message = "Wybierz ucznia") Long studentId,
        @NotNull(message = "Wybierz przedmiot") Long subjectId,
        @NotNull(message = "Wybierz ocenę") GradeValue value,
        @NotNull(message = "Podaj wagę") @Min(value = 1, message = "Waga to liczba od 1 do 10")
        @Max(value = 10, message = "Waga to liczba od 1 do 10") Integer weight,
        @Size(max = 255, message = "Komentarz może mieć do 255 znaków") String comment) {
}
