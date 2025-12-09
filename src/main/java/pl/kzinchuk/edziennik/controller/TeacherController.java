package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateTeacherRequest;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.service.TeacherService;
import pl.kzinchuk.edziennik.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final UserService userService;

    @GetMapping
    public List<Teacher> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    @PostMapping
    public User createTeacher(@RequestBody CreateTeacherRequest request) {
        String pass = request.getPassword() != null ? request.getPassword() : "temp123";

        // POPRAWKA: Przekazujemy subjectIds
        return userService.createUser(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                pass,
                User.Role.TEACHER,
                null, // classId
                request.getSubjectIds(), // subjectIds
                null, // supervisedClassId (w prostym REST API na razie pomijamy, można dodać do DTO)
                null  // childIds
        );
    }

    @PutMapping("/{id}")
    public Teacher updateTeacher(@PathVariable Long id, @RequestBody CreateTeacherRequest request) {
        return teacherService.updateTeacher(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
    }
}