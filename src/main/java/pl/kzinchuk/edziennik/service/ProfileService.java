package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.dto.TeacherInfo;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.repository.UserRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;
import pl.kzinchuk.edziennik.security.Passwords;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** What the logged-in person is in the school: a pupil, a parent of somebody, a teacher of some classes. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final StudentRepository students;
    private final ParentRepository parents;
    private final TeacherRepository teachers;
    private final LessonRepository lessons;
    private final SchoolClassRepository classes;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    @PreAuthorize("hasRole('STUDENT')")
    public StudentInfo student() {
        return students.findByUserId(LoggedUser.require().id()).map(StudentInfo::of).orElseThrow();
    }

    @PreAuthorize("hasRole('PARENT')")
    public List<StudentInfo> children() {
        return StudentService.infos(parents.findByUserId(LoggedUser.require().id()).orElseThrow().getChildren());
    }

    @PreAuthorize("hasRole('TEACHER')")
    public TeacherInfo teacher() {
        return teachers.findByUserId(LoggedUser.require().id()).map(TeacherInfo::of).orElseThrow();
    }

    /** Pairs of a class and a subject from the teacher's timetable. */
    @PreAuthorize("hasRole('TEACHER')")
    public List<Teaching> teachings() {
        return lessons.findByTeacherUserId(LoggedUser.require().id()).stream()
                .filter(l -> l.getSubject() != null)
                .map(l -> new Teaching(ClassInfo.of(l.getSchoolClass()), SubjectInfo.of(l.getSubject())))
                .distinct()
                .sorted(Comparator.comparing((Teaching t) -> t.schoolClass().name())
                        .thenComparing(Teaching::subject, SubjectInfo.BY_NAME))
                .toList();
    }

    @PreAuthorize("hasRole('TEACHER')")
    public Optional<ClassInfo> supervisedClass() {
        return classes.findBySupervisorUserId(LoggedUser.require().id()).map(ClassInfo::of);
    }

    /** The only method open to a user with a temporary password. */
    @Transactional
    @PreAuthorize("isAuthenticated()")
    public void changePassword(String currentPassword, String newPassword) {
        User user = users.findById(LoggedUser.require().id()).orElseThrow();
        if (!encoder.matches(currentPassword, user.getPassword())) {
            throw Problem.invalid("Obecne hasło jest niepoprawne");
        }
        if (currentPassword.equals(newPassword)) {
            throw Problem.invalid("Nowe hasło musi być inne niż obecne");
        }
        user.setPassword(encoder.encode(Passwords.check(newPassword)));
        user.setPasswordChangeRequired(false);
    }
}
