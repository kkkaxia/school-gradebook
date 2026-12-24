package pl.kzinchuk.edziennik.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record LessonRequest(
        @NotNull(message = "Wybierz dzień") DayOfWeek dayOfWeek,
        @NotNull(message = "Podaj godzinę rozpoczęcia") LocalTime startTime,
        @NotNull(message = "Podaj godzinę zakończenia") LocalTime endTime,
        @Size(max = 20) String classroom,
        @NotNull(message = "Wybierz klasę") Long classId,
        Long subjectId,
        @NotNull(message = "Wybierz nauczyciela") Long teacherId) {
}
