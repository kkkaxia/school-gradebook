package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateStudentRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    private final SchoolClassRepository schoolClassRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student addStudent(CreateStudentRequest request) {
        Student student = new Student();
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());

        if (request.getClassId() != null) {
            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono klasy"));
            student.setSchoolClass(schoolClass);
        }

        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, CreateStudentRequest request) {
        // 1. Szukamy studenta, którego chcemy zmienić
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono studenta o ID: " + id));

        // 2. Aktualizujemy proste pola
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());

        // 3. Aktualizujemy Klasę (jeśli podano nowe ID)
        if (request.getClassId() != null) {
            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono klasy ID: " + request.getClassId()));
            student.setSchoolClass(schoolClass);
        } else {
            // Opcjonalnie: Jeśli w requeście classId jest null, to wypisujemy ucznia z klasy?
            // student.setSchoolClass(null);
        }

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }
}


// Tu w przyszłości dodasz logikę, np. "Czy PESEL jest poprawny?"
// Na razie tylko zapisujemy: