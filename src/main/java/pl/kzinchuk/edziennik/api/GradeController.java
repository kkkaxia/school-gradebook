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
import pl.kzinchuk.edziennik.dto.GradeChange;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.service.GradeService;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
class GradeController {

    private final GradeService grades;

    @GetMapping
    List<GradeInfo> all() {
        return grades.all();
    }

    @GetMapping("/student/{studentId}")
    List<GradeInfo> ofStudent(@PathVariable Long studentId) {
        return grades.ofStudent(studentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GradeInfo add(@Valid @RequestBody GradeRequest request) {
        return grades.add(request);
    }

    @PutMapping("/{id}")
    GradeInfo update(@PathVariable Long id, @Valid @RequestBody GradeChange request) {
        return grades.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        grades.delete(id);
    }
}
