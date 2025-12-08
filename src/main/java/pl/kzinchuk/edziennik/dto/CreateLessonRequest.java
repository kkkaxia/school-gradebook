package pl.kzinchuk.edziennik.dto;

import lombok.Data;

import java.time.DayOfWeek;
import java.time.LocalTime;

@Data
public class CreateLessonRequest {
    private Long classId;
    private Long subjectId;
    private Long teacherId;

    private DayOfWeek dayOfWeek; // Swagger podpowie: "MONDAY"
    private LocalTime startTime; // Swagger podpowie string: "08:00:00"
    private LocalTime endTime;
    private String classroom;
}