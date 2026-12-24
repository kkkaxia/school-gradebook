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
import pl.kzinchuk.edziennik.dto.AccountInfo;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.TeacherInfo;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.service.AccountService;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
class TeacherController {

    private final AccountService accounts;

    @GetMapping
    List<TeacherInfo> all() {
        return accounts.teachers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    AccountInfo add(@Valid @RequestBody AccountRequest request) {
        return accounts.create(request.withRole(Role.TEACHER));
    }

    @PutMapping("/{id}")
    AccountInfo update(@PathVariable Long id, @Valid @RequestBody AccountRequest request) {
        return accounts.update(accounts.userId(Role.TEACHER, id), request.withRole(Role.TEACHER));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        accounts.delete(accounts.userId(Role.TEACHER, id));
    }
}
