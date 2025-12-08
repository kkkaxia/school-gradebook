package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateParentRequest;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.service.ParentService;

import java.util.Set;

@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
public class ParentController {

    private final ParentService parentService;

    @GetMapping("/{parentId}/children")
    public Set<Student> getMyChildren(@PathVariable Long parentId) {

        return parentService.getChildrenForParent(parentId);
    }

    @PostMapping
    // Zmiana RequestBody na DTO
    public Parent addParent(@RequestBody CreateParentRequest request) {
        return parentService.addParent(request);
    }

    @PutMapping("/{id}")
    public Parent updateParent(@PathVariable Long id, @RequestBody CreateParentRequest request) {
        return parentService.updateParent(id, request);
    }
    @DeleteMapping("/{id}")
    public void deleteParent(@PathVariable Long id) {
        parentService.deleteParent(id);
    }
}