package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateClassRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.service.SchoolClassService;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    @GetMapping
    public List<SchoolClass> getAllClasses() {
        return schoolClassService.getAllClasses();
    }

    @PostMapping
    public SchoolClass addClass(@RequestBody CreateClassRequest request) {
        return schoolClassService.addClass(request);
    }

    @PutMapping("/{id}")
    public SchoolClass updateClass(@PathVariable Long id, @RequestBody CreateClassRequest request) {
        return schoolClassService.updateClass(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteClass(@PathVariable Long id) {
        schoolClassService.deleteClass(id);
    }
}