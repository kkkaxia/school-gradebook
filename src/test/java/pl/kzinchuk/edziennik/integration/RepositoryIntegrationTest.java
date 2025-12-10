package pl.kzinchuk.edziennik.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.repository.*;

import java.time.DayOfWeek;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RepositoryIntegrationTest {

    @Autowired StudentRepository studentRepository;
    @Autowired SchoolClassRepository classRepository;
    @Autowired NoteRepository noteRepository;
    @Autowired TeacherRepository teacherRepository;
    @Autowired UserRepository userRepository;
    @Autowired LessonRepository lessonRepository;

    @Test
    void shouldReturnClassIdOnly() {
        SchoolClass clazz = new SchoolClass();
        clazz.setName("1A");
        classRepository.save(clazz);

        Student student = new Student();
        student.setSchoolClass(clazz);
        // Student wymaga Usera z imieniem/nazwiskiem, ale w prostym teście repozytorium
        // hibernate może przepuścić brak tych pól jeśli nie ma "nullable=false" w encji Student,
        // ale dla bezpieczeństwa można by tu też stworzyć Usera.
        // W encji Student pola firstName/lastName nie mają adnotacji @Column(nullable=false), więc tu jest OK.
        studentRepository.save(student);

        Long classId = studentRepository.findClassIdByStudentId(student.getId());

        assertThat(classId).isEqualTo(clazz.getId());
    }

    @Test
    void shouldFetchNoteWithTeacherAndUser() {
        // POPRAWKA: Dodano firstName i lastName (wymagane przez bazę)
        User user = User.builder()
                .firstName("Jan")
                .lastName("Nauczyciel")
                .email("t@t.pl")
                .password("p")
                .role(User.Role.TEACHER)
                .passwordChangeRequired(false)
                .build();
        userRepository.save(user);

        Teacher teacher = Teacher.builder().user(user).build();
        teacherRepository.save(teacher);

        Student student = new Student();
        studentRepository.save(student);

        Note note = Note.builder().content("Test").teacher(teacher).student(student).build();
        noteRepository.save(note);

        // When
        List<Note> notes = noteRepository.findAllByStudentIdWithDetails(student.getId());

        // Then
        assertThat(notes).isNotEmpty();
        assertThat(notes.get(0).getTeacher().getUser().getEmail()).isEqualTo("t@t.pl");
    }

    @Test
    void shouldFindLessonsByDayEnum() {
        // Tu też musimy stworzyć Usera dla Teachera, bo Teacher ma relację 1:1 z Userem,
        // a User ma pola obowiązkowe.
        User user = User.builder()
                .firstName("Test")
                .lastName("Nauczyciel")
                .email("nauczyciel@test.pl")
                .password("pass")
                .role(User.Role.TEACHER)
                .passwordChangeRequired(false)
                .build();
        userRepository.save(user);

        Teacher t = new Teacher();
        t.setUser(user);
        teacherRepository.save(t);

        Lesson l1 = Lesson.builder().teacher(t).dayOfWeek(DayOfWeek.MONDAY).build();
        Lesson l2 = Lesson.builder().teacher(t).dayOfWeek(DayOfWeek.TUESDAY).build();
        lessonRepository.saveAll(List.of(l1, l2));

        List<Lesson> result = lessonRepository.findByTeacherIdAndDayOfWeek(t.getId(), DayOfWeek.MONDAY);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
    }
}