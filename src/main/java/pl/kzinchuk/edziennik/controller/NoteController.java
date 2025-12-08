package pl.kzinchuk.edziennik.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import pl.kzinchuk.edziennik.dto.CreateNoteRequest;
import pl.kzinchuk.edziennik.model.Note;
import pl.kzinchuk.edziennik.service.NoteService;

import java.util.List;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    // POST: Dodaj uwagę
    @PostMapping
    public Note addNote(@RequestBody CreateNoteRequest request) {
        return noteService.addNote(request);
    }

    // GET: Pobierz uwagi ucznia
    @GetMapping("/student/{studentId}")
    public List<Note> getStudentNotes(@PathVariable Long studentId) {
        return noteService.getNotesByStudent(studentId);
    }

    @PutMapping("/{id}")
    public Note updateNote(@PathVariable Long id, @RequestBody CreateNoteRequest request) {
        return noteService.updateNote(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
    }
}