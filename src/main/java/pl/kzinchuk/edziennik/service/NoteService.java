package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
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
    private final LessonRepository lessonRepository; // <--- WAŻNE: Dodajemy repozytorium lekcji

    // 1. CREATE: Dodawanie uwagi
    public Note addNote(CreateNoteRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono ucznia o ID: " + request.getStudentId()));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nie znaleziono nauczyciela o ID: " + request.getTeacherId()));

        // Budujemy obiekt uwagi
        Note.NoteBuilder noteBuilder = Note.builder()
                .content(request.getContent())
                .type(request.getType())
                .student(student)
                .teacher(teacher);

        // LOGIKA LEKCJI: Jeśli w żądaniu podano ID lekcji, przypisujemy ją
        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono lekcji o ID: " + request.getLessonId()));
            noteBuilder.lesson(lesson);
        }

        return noteRepository.save(noteBuilder.build());
    }

    // 2. READ: Pobieranie uwag dla ucznia
    public List<Note> getNotesByStudent(Long studentId) {
        return noteRepository.findByStudentId(studentId);
    }

    // 3. UPDATE: Edycja uwagi (treść, typ, powiązanie z lekcją + data edycji)
    public Note updateNote(Long id, CreateNoteRequest request) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Uwaga nie istnieje"));

        // Aktualizujemy proste pola
        note.setContent(request.getContent());
        note.setType(request.getType());

        // Aktualizujemy powiązanie z lekcją (jeśli podano nowe, lub zmieniono zdanie)
        if (request.getLessonId() != null) {
            Lesson lesson = lessonRepository.findById(request.getLessonId())
                    .orElseThrow(() -> new RuntimeException("Nie znaleziono lekcji o ID: " + request.getLessonId()));
            note.setLesson(lesson);
        } else {
            // Opcjonalnie: Jeśli przysłano null, można odpiąć uwagę od lekcji
            // note.setLesson(null);
        }

        // WAŻNE: Ustawiamy datę edycji
        note.setEditedAt(LocalDateTime.now());

        return noteRepository.save(note);
    }

    // 4. DELETE: Usuwanie uwagi
    public void deleteNote(Long id) {
        noteRepository.deleteById(id);
    }
}