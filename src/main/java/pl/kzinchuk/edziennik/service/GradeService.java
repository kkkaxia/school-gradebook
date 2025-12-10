package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateGradeRequest;
import pl.kzinchuk.edziennik.model.Grade;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    public Grade addGrade(CreateGradeRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono ucznia o ID: " + request.getStudentId()));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono przedmiotu o ID: " + request.getSubjectId()));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono nauczyciela o ID: " + request.getTeacherId()));

        Grade grade = Grade.builder()
                .value(request.getValue())
                .weight(request.getWeight())
                .comment(request.getComment())
                .student(student)
                .subject(subject)
                .teacher(teacher)
                .build();

        return gradeRepository.save(grade);
    }

    public List<Grade> getAllGrades() {
        return gradeRepository.findAll();
    }

    public List<Grade> getGradesForStudent(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> getGradesForStudentAndSubject(Long studentId, Long subjectId) {
        // To wymagałoby metody w repozytorium: findByStudentIdAndSubjectId
        // Ale możemy przefiltrować w Javie dla uproszczenia, lub dodać w GradeRepository:
        // List<Grade> findByStudentIdAndSubjectId(Long studentId, Long subjectId);

        // Użyjmy istniejącego findByStudentId i przefiltrujmy:
        return gradeRepository.findByStudentId(studentId).stream()
                .filter(g -> g.getSubject().getId().equals(subjectId))
                .toList();
    }

    public Grade updateGrade(Long id, CreateGradeRequest request) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ocena nie istnieje"));

        // Aktualizujemy dane
        grade.setValue(request.getValue());
        grade.setWeight(request.getWeight());
        grade.setComment(request.getComment());

        // --- NOWOŚĆ: Rejestrujemy moment edycji ---
        grade.setEditedAt(LocalDateTime.now());

        return gradeRepository.save(grade);
    }

    // USUWANIE OCENY
    public void deleteGrade(Long id) {
        gradeRepository.deleteById(id);
    }
}