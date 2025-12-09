package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    // Endpoint uniwersalny (np. dla Admina) - tworzy Usera bez specyficznych powiązań w tym momencie
    @PostMapping
    public User createUser(@RequestParam String firstName,
                           @RequestParam String lastName,
                           @RequestParam String email,
                           @RequestParam String password,
                           @RequestParam User.Role role) {

        // POPRAWKA: Przekazujemy nulle dla specyficznych pól
        return userService.createUser(
                firstName,
                lastName,
                email,
                password,
                role,
                null, null, null, null
        );
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}