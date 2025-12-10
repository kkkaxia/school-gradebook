package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Dodaj import
import pl.kzinchuk.edziennik.dto.CreateNoteRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.Note;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.NoteRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final LessonRepository lessonRepository;

    public Note addNote(CreateNoteRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono ucznia o ID: " + request.getStudentId()));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono nauczyciela o ID: " + request.getTeacherId()));

        Note.NoteBuilder noteBuilder = Note.builder()
                .content(request.getContent())
                .type(request.getType())
                .student(student)
                .teacher(teacher);

        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono lekcji o ID: " + request.getLessonId()));
            noteBuilder.lesson(lesson);
        }

        return noteRepository.save(noteBuilder.build());
    }

    // --- POPRAWIONA METODA ---
    @Transactional(readOnly = true)
    public List<Note> getNotesByStudent(Long studentId) {
        // Używamy metody z JOIN FETCH, żeby bezpiecznie wyświetlić dane w tabeli
        return noteRepository.findAllByStudentIdWithDetails(studentId);
    }

    public Note updateNote(Long id, CreateNoteRequest request) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Uwaga nie istnieje"));

        note.setContent(request.getContent());
        note.setType(request.getType());

        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono lekcji"));
            note.setLesson(lesson);
        }

        note.setEditedAt(LocalDateTime.now());
        return noteRepository.save(note);
    }

    public void deleteNote(Long id) {
        noteRepository.deleteById(id);
    }
}