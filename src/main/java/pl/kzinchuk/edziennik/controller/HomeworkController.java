package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateHomeworkRequest;
import pl.kzinchuk.edziennik.model.Homework;
import pl.kzinchuk.edziennik.service.HomeworkService;

import java.util.List;

@RestController
@RequestMapping("/api/homework")
@RequiredArgsConstructor
public class HomeworkController {

    private final HomeworkService homeworkService;

    @PostMapping
    public Homework addHomework(@RequestBody CreateHomeworkRequest request) {
        return homeworkService.addHomework(request);
    }

    @GetMapping("/class/{classId}")
    public List<Homework> getClassHomework(@PathVariable Long classId) {
        return homeworkService.getHomeworkForClass(classId);
    }

    @PutMapping("/{id}")
    public Homework updateHomework(@PathVariable Long id, @RequestBody CreateHomeworkRequest request) {
        return homeworkService.updateHomework(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteHomework(@PathVariable Long id) {
        homeworkService.deleteHomework(id);
    }
}