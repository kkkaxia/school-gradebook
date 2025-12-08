package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateTeacherRequest;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final SchoolClassRepository schoolClassRepository;

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public Teacher addTeacher(CreateTeacherRequest request) {
        Teacher teacher = new Teacher();
        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());
        teacher.setEmail(request.getEmail());

        if (request.getSubjectIds() != null && !request.getSubjectIds().isEmpty()) {
            List<Subject> subjects = subjectRepository.findAllById(request.getSubjectIds());
            teacher.setSubjects(new HashSet<>(subjects));
        }

        return teacherRepository.save(teacher);
    }

    public Teacher updateTeacher(Long id, CreateTeacherRequest request) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());
        teacher.setEmail(request.getEmail());

        // Aktualizacja przedmiotów
        // To jest sprytne: po prostu ładujemy na nowo listę na podstawie przesłanych ID
        if (request.getSubjectIds() != null) {
            List<Subject> subjects = subjectRepository.findAllById(request.getSubjectIds());
            teacher.setSubjects(new HashSet<>(subjects)); // Nadpisujemy starą listę nową
        }

        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        // SPRAWDZENIE 1: Czy jest wychowawcą?
        if (teacher.getSupervisedClass() != null) {
            throw new RuntimeException("Nie można usunąć nauczyciela, który jest wychowawcą klasy " + teacher.getSupervisedClass().getName());
        }

        // SPRAWDZENIE 2: Czy wystawił oceny?
        if (gradeRepository.existsByTeacherId(id)) {
            throw new RuntimeException("Nie można usunąć nauczyciela, który ma wystawione oceny w systemie! Najpierw usuń oceny lub zmień ich autora.");
        }

        // Jeśli oba testy przeszły -> Usuwamy
        teacherRepository.delete(teacher);
    }
}