package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateStudentRequest;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.service.StudentService;
import pl.kzinchuk.edziennik.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final UserService userService;

    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    @PostMapping
    public User createStudent(@RequestBody CreateStudentRequest request) {
        String pass = request.getPassword() != null ? request.getPassword() : "temp123";

        // POPRAWKA: Przekazujemy classId, a resztę (przedmioty, wychowawstwo, dzieci) jako null
        return userService.createUser(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                pass,
                User.Role.STUDENT,
                request.getClassId(), // classId
                null, // subjectIds
                null, // supervisedClassId
                null  // childIds
        );
    }

    @PutMapping("/{id}")
    public Student updateStudent(@PathVariable Long id, @RequestBody CreateStudentRequest request) {
        return studentService.updateStudent(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        // Usuwamy po ID Studenta -> w nowym UserService logika jest oparta o UserID,
        // ale StudentService.deleteStudent radzi sobie usuwając encję Studenta (co kaskadowo usuwa Usera).
        studentService.deleteStudent(id);
    }
}