package pl.kzinchuk.edziennik.dto;

import lombok.Data;
import pl.kzinchuk.edziennik.model.User;

import java.time.LocalTime;
import java.util.List;

@Data
public class SchoolDataDto {
    private MetadataDto metadata;
    private List<SubjectDto> subjects;
    private List<UserDto> users;
    private List<TeacherDto> teachers;
    private List<ClassDto> classes;
    private List<StudentDto> students;
    private List<ParentDto> parents;
    private List<LessonDto> lessons;

    @Data
    public static class MetadataDto {
        private String version;
        private String exportDate;
        private String description;
    }

    @Data
    public static class SubjectDto {
        private Long tempId;
        private String name;
    }

    @Data
    public static class UserDto {
        private Long tempId;
        private String firstName;
        private String lastName;
        private String email;
        private User.Role role;
        private String password; // W eksporcie to może być hash, w imporcie hasło jawne
    }

    @Data
    public static class TeacherDto {
        private Long userTempId;
        private List<Long> subjectTempIds;
    }

    @Data
    public static class ClassDto {
        private String name;
        private Long supervisorUserTempId;
    }

    @Data
    public static class StudentDto {
        private Long userTempId;
        private String className;
    }

    @Data
    public static class ParentDto {
        private Long userTempId;
        private List<Long> childrenUserTempIds;
    }

    @Data
    public static class LessonDto {
        private String className;
        private String dayOfWeek;
        private String startTime; // np. "08:00"
        private String endTime;
        private Long subjectTempId;
        private Long teacherUserTempId;
        private String classroom;
    }
}