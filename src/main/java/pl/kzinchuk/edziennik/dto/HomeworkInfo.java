package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Homework;

import java.time.LocalDate;

public record HomeworkInfo(Long id, Long classId, Long subjectId, String subjectName, String teacherName,
                           String description, LocalDate deadline) {

    public static HomeworkInfo of(Homework homework) {
        return new HomeworkInfo(homework.getId(), homework.getSchoolClass().getId(),
                homework.getSubject().getId(), homework.getSubject().getName(),
                TeacherInfo.nameOf(homework.getTeacher()), homework.getDescription(), homework.getDeadline());
    }
}
