package pl.kzinchuk.edziennik.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import pl.kzinchuk.edziennik.model.Role;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

/**
 * The structure of a school in one JSON file. The tempId values join records inside the file and are not used as
 * database ids. Field names are the same as in version 1.0.0, so its exports can still be read.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SchoolFile(
        Metadata metadata,
        List<SubjectRow> subjects,
        List<UserRow> users,
        List<TeacherRow> teachers,
        List<ClassRow> classes,
        List<StudentRow> students,
        List<ParentRow> parents,
        List<LessonRow> lessons) {

    public SchoolFile {
        subjects = subjects == null ? List.of() : subjects;
        users = users == null ? List.of() : users;
        teachers = teachers == null ? List.of() : teachers;
        classes = classes == null ? List.of() : classes;
        students = students == null ? List.of() : students;
        parents = parents == null ? List.of() : parents;
        lessons = lessons == null ? List.of() : lessons;
    }

    public record Metadata(String version, String exportDate, String description) {
    }

    public record SubjectRow(Long tempId, String name) {
    }

    /** The password is read from files written by hand. It is never exported. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record UserRow(Long tempId, String firstName, String lastName, String email, Role role, String password) {
    }

    public record TeacherRow(Long userTempId, List<Long> subjectTempIds) {
    }

    public record ClassRow(String name, Long supervisorUserTempId) {
    }

    public record StudentRow(Long userTempId, String className) {
    }

    public record ParentRow(Long userTempId, List<Long> childrenUserTempIds) {
    }

    public record LessonRow(String className, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime,
                            Long subjectTempId, Long teacherUserTempId, String classroom) {
    }
}
