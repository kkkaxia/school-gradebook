package pl.kzinchuk.edziennik.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateHomeworkRequest {
    private Long classId;
    private Long subjectId;
    private Long teacherId;

    private String description;
    private LocalDate deadline;
}