package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;

import java.util.Comparator;
import java.util.List;

public record TeacherInfo(Long id, String firstName, String lastName, String email, List<SubjectInfo> subjects) {

    public static final Comparator<TeacherInfo> BY_NAME = Alphabet.byName(TeacherInfo::lastName, TeacherInfo::firstName);

    public static TeacherInfo of(Teacher teacher) {
        User user = teacher.getUser();
        return new TeacherInfo(teacher.getId(), user.getFirstName(), user.getLastName(), user.getEmail(),
                teacher.getSubjects().stream().map(SubjectInfo::of)
                        .sorted(SubjectInfo.BY_NAME).toList());
    }

    static String nameOf(Teacher teacher) {
        return teacher.getUser().getFirstName() + " " + teacher.getUser().getLastName();
    }

    public String fullName() {
        return firstName + " " + lastName;
    }
}
