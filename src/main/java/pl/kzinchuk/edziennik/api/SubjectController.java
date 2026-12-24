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
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.dto.SubjectRequest;
import pl.kzinchuk.edziennik.service.SubjectService;

import java.util.List;

@RestController
@RequestMapping("/api/subjects")
@RequiredArgsConstructor
class SubjectController {

    private final SubjectService subjects;

    @GetMapping
    List<SubjectInfo> all() {
        return subjects.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SubjectInfo add(@Valid @RequestBody SubjectRequest request) {
        return subjects.add(request);
    }

    @PutMapping("/{id}")
    SubjectInfo update(@PathVariable Long id, @Valid @RequestBody SubjectRequest request) {
        return subjects.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        subjects.delete(id);
    }
}
