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
import pl.kzinchuk.edziennik.dto.HomeworkInfo;
import pl.kzinchuk.edziennik.dto.HomeworkRequest;
import pl.kzinchuk.edziennik.service.HomeworkService;

import java.util.List;

@RestController
@RequestMapping("/api/homework")
@RequiredArgsConstructor
class HomeworkController {

    private final HomeworkService homework;

    @GetMapping("/class/{classId}")
    List<HomeworkInfo> ofClass(@PathVariable Long classId) {
        return homework.ofClass(classId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    HomeworkInfo add(@Valid @RequestBody HomeworkRequest request) {
        return homework.add(request);
    }

    @PutMapping("/{id}")
    HomeworkInfo update(@PathVariable Long id, @Valid @RequestBody HomeworkRequest request) {
        return homework.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        homework.delete(id);
    }
}
