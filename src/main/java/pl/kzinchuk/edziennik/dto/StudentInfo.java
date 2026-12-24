package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.User;

import java.util.Comparator;

public record StudentInfo(Long id, String firstName, String lastName, String email, Long classId, String className) {

    public static final Comparator<StudentInfo> BY_NAME = Alphabet.byName(StudentInfo::lastName, StudentInfo::firstName);

    public static StudentInfo of(Student student) {
        User user = student.getUser();
        SchoolClass schoolClass = student.getSchoolClass();
        return new StudentInfo(student.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                schoolClass == null ? null : schoolClass.getId(),
                schoolClass == null ? null : schoolClass.getName());
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}
