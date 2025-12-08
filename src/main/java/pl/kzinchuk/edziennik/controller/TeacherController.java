package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateTeacherRequest;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.service.TeacherService;

import java.util.List;

@RestController
@RequestMapping("/api/teachers") // Ustaliliśmy prefiks /api dla porządku
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;

    // Metoda GET: Zwraca listę wszystkich nauczycieli
    @GetMapping
    public List<Teacher> getAllTeachers() {
        return teacherService.getAllTeachers();
    }

    // Metoda POST: Dodaje nauczyciela korzystając z "pudełka" (DTO)
    // Dzięki temu możesz od razu podać listę ID przedmiotów
    @PostMapping
    public Teacher addTeacher(@RequestBody CreateTeacherRequest request) {
        return teacherService.addTeacher(request);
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