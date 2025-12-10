package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.dto.CreateStudentRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.User;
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

    // Metoda potrzebna do widoku Nauczyciela (lista uczniów w klasie)
    public List<Student> getStudentsByClassId(Long classId) {
        return studentRepository.findBySchoolClassId(classId);
    }

    // Bezpieczne pobranie ID klasy (naprawia błąd LazyInit w dashboardzie ucznia)
    @Transactional(readOnly = true)
    public Long getStudentClassId(Long studentId) {
        // Korzystamy z dedykowanego zapytania w repozytorium (upewnij się, że masz je w StudentRepository!)
        return studentRepository.findClassIdByStudentId(studentId);
    }

    // Metoda pomocnicza do pobierania ucznia z załadowaną klasą
    @Transactional(readOnly = true)
    public Student getStudentWithClass(Long studentId) {
        Student s = studentRepository.findById(studentId).orElseThrow();
        if (s.getSchoolClass() != null) {
            s.getSchoolClass().getName(); // "Dotykamy" klasy w transakcji, żeby się załadowała
        }
        return s;
    }

    // --- USUNIĘTO BŁĘDNĄ METODĘ addStudent ---
    // Tworzenie studentów odbywa się tylko przez UserService.createUser

    // UPDATE: Aktualizujemy Usera (imię/nazwisko) i Studenta (klasa)
    public Student updateStudent(Long id, CreateStudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nie znaleziono studenta o ID: " + id));

        // 1. Aktualizacja danych osobowych w USERZE (Poprawne podejście)
        User user = student.getUser();
        if (user != null) {
            user.setFirstName(request.getFirstName());
            user.setLastName(request.getLastName());
            user.setEmail(request.getEmail());
        }

        // 2. Aktualizacja Klasy
        if (request.getClassId() != null) {
            SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono klasy ID: " + request.getClassId()));
            student.setSchoolClass(schoolClass);
        } else {
            student.setSchoolClass(null);
        }

        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id).orElseThrow();
    }
}