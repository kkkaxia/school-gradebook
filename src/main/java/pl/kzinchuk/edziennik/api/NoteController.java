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
import pl.kzinchuk.edziennik.dto.NoteInfo;
import pl.kzinchuk.edziennik.dto.NoteRequest;
import pl.kzinchuk.edziennik.service.NoteService;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
class NoteController {

    private final NoteService notes;

    @GetMapping("/student/{studentId}")
    List<NoteInfo> ofStudent(@PathVariable Long studentId) {
        return notes.ofStudent(studentId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoteInfo add(@Valid @RequestBody NoteRequest request) {
        return notes.add(request);
    }

    @PutMapping("/{id}")
    NoteInfo update(@PathVariable Long id, @Valid @RequestBody NoteRequest request) {
        return notes.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        notes.delete(id);
    }
}
