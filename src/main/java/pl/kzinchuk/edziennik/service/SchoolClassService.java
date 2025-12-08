package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateClassRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    public List<SchoolClass> getAllClasses() {
        return schoolClassRepository.findAll();
    }

    public SchoolClass addClass(CreateClassRequest request) {
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setName(request.getName());

        // Przypisanie wychowawcy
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
    public void deleteClass(Long id) {
        SchoolClass schoolClass = schoolClassRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        // Odpinamy uczniów
        List<Student> students = schoolClass.getStudents();
        if (students != null) {
            for (Student student : students) {
                student.setSchoolClass(null);
                studentRepository.save(student);
            }
        }

        schoolClassRepository.delete(schoolClass);
    }
}