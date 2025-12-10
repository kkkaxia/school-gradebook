package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.dto.CreateClassRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.*; // Import wszystkich repozytoriów

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    // Dodatkowe repozytoria do czyszczenia relacji
    private final LessonRepository lessonRepository;
    private final HomeworkRepository homeworkRepository;

    public List<SchoolClass> getAllClasses() {
        return schoolClassRepository.findAll();
    }

    public SchoolClass addClass(CreateClassRequest request) {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName(request.getName());

        if (request.getSupervisorId() != null) {
            Teacher supervisor = teacherRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono nauczyciela ID: " + request.getSupervisorId()));
            schoolClass.setSupervisor(supervisor);
        }

        return schoolClassRepository.save(schoolClass);
    }

    public SchoolClass updateClass(Long id, CreateClassRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono klasy o ID: " + id));

        schoolClass.setName(request.getName());

        if (request.getSupervisorId() != null) {
            Teacher supervisor = teacherRepository.findById(request.getSupervisorId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono nauczyciela ID: " + request.getSupervisorId()));
            schoolClass.setSupervisor(supervisor);
        }

        return schoolClassRepository.save(schoolClass);
    }

    // --- POPRAWIONE USUWANIE ---
    @Transactional
    public void deleteClass(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        // 1. Usuń wszystkie lekcje tej klasy (plan zajęć)
        // Musisz dodać metodę findBySchoolClassId w LessonRepository lub użyć streamu i deleteAll
        // Zakładam, że w LessonRepository masz metodę: List<Lesson> findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(Long classId);
        // Użyjmy jej:
        var lessons = lessonRepository.findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(id);
        lessonRepository.deleteAll(lessons);

        // 2. Usuń wszystkie zadania domowe tej klasy
        // Zakładam, że w HomeworkRepository masz metodę: List<Homework> findBySchoolClassIdOrderByDeadlineAsc(Long classId);
        var homeworks = homeworkRepository.findBySchoolClassIdOrderByDeadlineAsc(id);
        homeworkRepository.deleteAll(homeworks);

        // 3. Wypisz uczniów z klasy (ale nie usuwaj ich kont!)
        List<Student> students = schoolClass.getStudents();
        if (students != null) {
            for (Student student : students) {
                student.setSchoolClass(null);
                studentRepository.save(student);
            }
        }

        // 4. Usuń samą klasę
        schoolClassRepository.delete(schoolClass);
    }
}