package pl.kzinchuk.edziennik.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class CreateLessonRequest {
    private String dayOfWeek;   // "MONDAY", "TUESDAY"
    private LocalTime startTime;
    private LocalTime endTime;
    private String classroom;

    private Long classId;
    private Long subjectId;
    private Long teacherId;
}