package pl.kzinchuk.edziennik.dto;

import lombok.Data;
import pl.kzinchuk.edziennik.model.GradeValue;

@Data
public class CreateGradeRequest {
    private Long studentId;
    private Long subjectId;
    private Long teacherId;
    private GradeValue value;
    private Integer weight;
    private String comment;
}