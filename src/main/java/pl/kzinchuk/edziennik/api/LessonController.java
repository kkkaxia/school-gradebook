package pl.kzinchuk.edziennik.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pl.kzinchuk.edziennik.dto.LessonInfo;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.service.LessonService;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
class LessonController {

    private final LessonService lessons;

    @GetMapping("/class/{classId}")
    List<LessonInfo> ofClass(@PathVariable Long classId) {
        return lessons.ofClass(classId);
    }

    @GetMapping("/teacher/{teacherId}")
    List<LessonInfo> ofTeacher(@PathVariable Long teacherId) {
        return lessons.ofTeacher(teacherId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    LessonInfo add(@Valid @RequestBody LessonRequest request) {
        return lessons.add(request);
    }

    @PutMapping("/{id}")
    LessonInfo update(@PathVariable Long id, @Valid @RequestBody LessonRequest request) {
        return lessons.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        lessons.delete(id);
    }
}
