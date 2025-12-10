package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateHomeworkRequest;
import pl.kzinchuk.edziennik.model.Homework;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.HomeworkRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HomeworkService {

    private final HomeworkRepository homeworkRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    // 1. CREATE
    public Homework addHomework(CreateHomeworkRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        Homework homework = Homework.builder()
                .description(request.getDescription())
                .deadline(request.getDeadline())
                .schoolClass(schoolClass)
                .subject(subject)
                .teacher(teacher)
                .build();

        return homeworkRepository.save(homework);
    }

    // 2. READ (Dla klasy)
    public List<Homework> getHomeworkForClass(Long classId) {
        return homeworkRepository.findBySchoolClassIdOrderByDeadlineAsc(classId);
    }

    // Dodać do HomeworkService:
    public List<Homework> getHomeworksByClassAndSubject(Long classId, Long subjectId) {
        // Zakładam, że masz metodę w repo lub filtrujesz:
        return homeworkRepository.findBySchoolClassIdOrderByDeadlineAsc(classId).stream()
                .filter(h -> h.getSubject().getId().equals(subjectId))
                .toList();
    }

    // 3. UPDATE
    public Homework updateHomework(Long id, CreateHomeworkRequest request) {
        Homework homework = homeworkRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Zadanie nie istnieje"));

        // Pobieramy (ewentualnie nowe) relacje
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        // Aktualizacja pól
        homework.setDescription(request.getDescription());
        homework.setDeadline(request.getDeadline());

        homework.setSchoolClass(schoolClass);
        homework.setSubject(subject);
        homework.setTeacher(teacher);

        // Ślad edycji
        homework.setEditedAt(LocalDateTime.now());

        return homeworkRepository.save(homework);
    }

    // 4. DELETE
    public void deleteHomework(Long id) {
        homeworkRepository.deleteById(id);
    }
}