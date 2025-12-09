package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateTeacherRequest;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;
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

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    // UPDATE
    public Teacher updateTeacher(Long id, CreateTeacherRequest request) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        // 1. Aktualizacja danych w USERZE
        User user = teacher.getUser();
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
        }

        // 2. Aktualizacja przedmiotów
        if (request.getSubjectIds() != null) {
            List<Subject> subjects = subjectRepository.findAllById(request.getSubjectIds());
            teacher.setSubjects(new HashSet<>(subjects));
        }

        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        if (teacher.getSupervisedClass() != null) {
            throw new RuntimeException("Nie można usunąć nauczyciela, który jest wychowawcą.");
        }

        if (gradeRepository.existsByTeacherId(id)) {
            throw new RuntimeException("Nauczyciel wystawił oceny. Najpierw je usuń.");
        }

        teacherRepository.delete(teacher);
    }
}