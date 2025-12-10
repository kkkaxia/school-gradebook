package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateLessonRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.service.LessonService;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @PostMapping
    public Lesson addLesson(@RequestBody CreateLessonRequest request) {
        return lessonService.addLesson(request);
    }

    @GetMapping("/class/{classId}")
    public List<Lesson> getClassTimetable(@PathVariable Long classId) {
        return lessonService.getTimetableForClass(classId);
    }

    @GetMapping("/teacher/{teacherId}")
    public List<Lesson> getTeacherTimetable(@PathVariable Long teacherId) {
        return lessonService.getTimetableForTeacher(teacherId);
    }

    // --- PRZYWRÓCONA METODA EDYCJI ---
    @PutMapping("/{id}")
    public Lesson updateLesson(@PathVariable Long id, @RequestBody CreateLessonRequest request) {
        return lessonService.updateLesson(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
    }
}