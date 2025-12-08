package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateGradeRequest;
import pl.kzinchuk.edziennik.model.Grade;
import pl.kzinchuk.edziennik.service.GradeService;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public Grade addGrade(@RequestBody CreateGradeRequest request) {
        return gradeService.addGrade(request);
    }

    @GetMapping
    public List<Grade> getAllGrades() {
        return gradeService.getAllGrades();
    }

    @GetMapping("/student/{studentId}")
    public List<Grade> getStudentGrades(@PathVariable Long studentId) {
        return gradeService.getGradesForStudent(studentId);
    }

    @PutMapping("/{id}")
    public Grade updateGrade(@PathVariable Long id, @RequestBody CreateGradeRequest request) {
        return gradeService.updateGrade(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteGrade(@PathVariable Long id) {
        gradeService.deleteGrade(id);
    }
}
