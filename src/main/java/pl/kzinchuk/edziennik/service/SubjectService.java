package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateSubjectRequest;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final TeacherRepository teacherRepository;

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject addSubject(CreateSubjectRequest request) {
        Subject subject = new Subject();
        subject.setName(request.getName());

        return subjectRepository.save(subject);
    }

    public Subject updateSubject(Long id, CreateSubjectRequest request) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));

        subject.setName(request.getName());
        return subjectRepository.save(subject);
    }

    // USUWANIE (Z ZABEZPIECZENIEM)
    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new RuntimeException("Przedmiot nie istnieje");
        }

        // 1. Czy jakiś nauczyciel uczy tego przedmiotu?
        if (teacherRepository.existsBySubjects_Id(id)) {
            throw new RuntimeException("Nie można usunąć przedmiotu! Jest przypisany do nauczycieli.");
        }

        // 2. Czy są wystawione oceny z tego przedmiotu?
        if (gradeRepository.existsBySubjectId(id)) {
            throw new RuntimeException("Nie można usunąć przedmiotu! Są z niego wystawione oceny.");
        }

        // Jeśli czysto -> usuwamy
        subjectRepository.deleteById(id);
    }
}