package pl.kzinchuk.edziennik.security;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.HomeworkRepository;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.NoteRepository;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.function.Predicate;

/**
 * Who may see or change which data. The rules are used in {@code @PreAuthorize} on the services, so they work in the
 * same way for the screens and for the REST API.
 *
 * <p>A teacher works with pairs of a class and a subject taken from the timetable. The class teacher (supervisor)
 * can read everything about the class.
 */
@Component("access")
@RequiredArgsConstructor
public class Access {

    private final LessonRepository lessons;
    private final SchoolClassRepository classes;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final ParentRepository parents;
    private final GradeRepository grades;
    private final HomeworkRepository homework;
    private final NoteRepository notes;

    /** Timetable and homework of a class. */
    public boolean readClass(Long classId) {
        return allows(classId, user -> switch (user.role()) {
            case ADMIN -> true;
            case TEACHER -> knowsClass(user, classId);
            case STUDENT -> students.existsByUserIdAndSchoolClassId(user.id(), classId);
            case PARENT -> parents.existsByUserIdAndChildrenSchoolClassId(user.id(), classId);
        });
    }

    /** Grades and notes of a pupil. For a subject teacher the grade service leaves only the teacher's subjects. */
    public boolean readStudent(Long studentId) {
        return allows(studentId, user -> user.role() == Role.TEACHER
                ? students.findClassId(studentId).filter(classId -> knowsClass(user, classId)).isPresent()
                : isPersonal(user, studentId));
    }

    /** Everything about a pupil, in all subjects. */
    public boolean readWholeStudent(Long studentId) {
        return allows(studentId, user -> user.role() == Role.TEACHER
                ? students.findClassId(studentId).filter(classId -> supervises(user, classId)).isPresent()
                : isPersonal(user, studentId));
    }

    /** List of pupils in a class. */
    public boolean listStudents(Long classId) {
        return allows(classId, user -> user.role() == Role.ADMIN
                || user.role() == Role.TEACHER && knowsClass(user, classId));
    }

    /** Grades, homework and attendance in one subject of one class. */
    public boolean teaches(Long classId, Long subjectId) {
        return allows(classId, user -> user.role() == Role.TEACHER && teaches(user, classId, subjectId));
    }

    public boolean teachesStudent(Long studentId, Long subjectId) {
        return allows(studentId, user -> user.role() == Role.TEACHER
                && students.findClassId(studentId).filter(classId -> teaches(user, classId, subjectId)).isPresent());
    }

    public boolean writeNote(Long studentId) {
        return allows(studentId, user -> user.role() == Role.TEACHER) && readStudent(studentId);
    }

    public boolean editGrade(Long gradeId) {
        return allows(gradeId, user -> user.role() == Role.TEACHER) && grades.findById(gradeId)
                .filter(g -> teachesStudent(g.getStudent().getId(), g.getSubject().getId())).isPresent();
    }

    public boolean editHomework(Long homeworkId) {
        return allows(homeworkId, user -> user.role() == Role.TEACHER) && homework.findById(homeworkId)
                .filter(h -> teaches(h.getSchoolClass().getId(), h.getSubject().getId())).isPresent();
    }

    /** Only the author edits a note. */
    public boolean editNote(Long noteId) {
        return allows(noteId, user -> user.role() == Role.TEACHER
                && notes.existsByIdAndTeacherUserId(noteId, user.id()));
    }

    public boolean isTeacher(Long teacherId) {
        return allows(teacherId, user -> user.role() == Role.TEACHER
                && teachers.existsByIdAndUserId(teacherId, user.id()));
    }

    public boolean isParent(Long parentId) {
        return allows(parentId, user -> user.role() == Role.PARENT
                && parents.existsByIdAndUserId(parentId, user.id()));
    }

    /** Every rule goes through here: no user, a temporary password or a missing id always mean "no". */
    private boolean allows(Long id, Predicate<LoggedUser> rule) {
        return id != null && LoggedUser.current().filter(user -> !user.mustChangePassword()).filter(rule).isPresent();
    }

    private boolean isPersonal(LoggedUser user, Long studentId) {
        return switch (user.role()) {
            case ADMIN -> true;
            case TEACHER -> false;
            case STUDENT -> students.existsByIdAndUserId(studentId, user.id());
            case PARENT -> parents.existsByUserIdAndChildrenId(user.id(), studentId);
        };
    }

    private boolean teaches(LoggedUser user, Long classId, Long subjectId) {
        return subjectId != null
                && lessons.existsByTeacherUserIdAndSchoolClassIdAndSubjectId(user.id(), classId, subjectId);
    }

    private boolean supervises(LoggedUser user, Long classId) {
        return classes.existsByIdAndSupervisorUserId(classId, user.id());
    }

    private boolean knowsClass(LoggedUser user, Long classId) {
        return lessons.existsByTeacherUserIdAndSchoolClassId(user.id(), classId) || supervises(user, classId);
    }
}
