package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.kzinchuk.edziennik.model.NoteType;

public record NoteRequest(
        @NotNull(message = "Wybierz ucznia") Long studentId,
        @NotBlank(message = "Wpisz treść uwagi") String content,
        @NotNull(message = "Wybierz typ uwagi") NoteType type,
        Long lessonId) {
}
