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
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.service.ClassService;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
class ClassController {

    private final ClassService classes;

    @GetMapping
    List<ClassInfo> visible() {
        return classes.visible();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ClassInfo add(@Valid @RequestBody ClassRequest request) {
        return classes.add(request);
    }

    @PutMapping("/{id}")
    ClassInfo update(@PathVariable Long id, @Valid @RequestBody ClassRequest request) {
        return classes.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        classes.delete(id);
    }
}
