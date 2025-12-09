package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateParentRequest;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.service.ParentService;
import pl.kzinchuk.edziennik.service.UserService;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/parents")
@RequiredArgsConstructor
public class ParentController {

    private final ParentService parentService;
    private final UserService userService;

    @GetMapping("/{parentId}/children")
    public Set<Student> getChildren(@PathVariable Long parentId) {
        return parentService.getChildrenForParent(parentId);
    }

    @PostMapping
    public User createParent(@RequestBody CreateParentRequest request) {
        String pass = request.getPassword() != null ? request.getPassword() : "temp123";

        // POPRAWKA: Przekazujemy studentIds jako childIds
        return userService.createUser(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                pass,
                User.Role.PARENT,
                null, // classId
                null, // subjectIds
                null, // supervisedClassId
                request.getStudentIds() // childIds
        );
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