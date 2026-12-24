package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Grade;
import pl.kzinchuk.edziennik.model.GradeValue;

import java.time.LocalDateTime;

public record GradeInfo(Long id, Long studentId, Long subjectId, String subjectName, String teacherName,
                        GradeValue value, int weight, String comment,
                        LocalDateTime createdAt, LocalDateTime editedAt) {

    public static GradeInfo of(Grade grade) {
        return new GradeInfo(grade.getId(), grade.getStudent().getId(),
                grade.getSubject().getId(), grade.getSubject().getName(), TeacherInfo.nameOf(grade.getTeacher()),
                grade.getValue(), grade.getWeight(), grade.getComment(), grade.getCreatedAt(), grade.getEditedAt());
    }
}
