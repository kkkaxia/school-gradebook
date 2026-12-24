package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.NoteInfo;
import pl.kzinchuk.edziennik.dto.NoteRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.Note;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.NoteRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NoteService {

    private final NoteRepository notes;
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final LessonRepository lessons;

    @PreAuthorize("@access.readStudent(#studentId)")
    public List<NoteInfo> ofStudent(Long studentId) {
        return notes.findByStudentIdOrderByCreatedAtDesc(studentId).stream().map(NoteInfo::of).toList();
    }

    @Transactional
    @PreAuthorize("@access.writeNote(#request.studentId())")
    public NoteInfo add(@Valid NoteRequest request) {
        Student student = students.findById(request.studentId()).orElseThrow();
        return NoteInfo.of(notes.save(Note.builder()
                .content(request.content())
                .type(request.type())
                .createdAt(LocalDateTime.now())
                .student(student)
                .teacher(teachers.findByUserId(LoggedUser.require().id()).orElseThrow())
                .lesson(lesson(request.lessonId(), student))
                .build()));
    }

    /** The pupil of an existing note does not change, a different one in the request is an error. */
    @Transactional
    @PreAuthorize("@access.editNote(#noteId)")
    public NoteInfo update(Long noteId, @Valid NoteRequest request) {
        Note note = notes.findById(noteId).orElseThrow();
        if (!note.getStudent().getId().equals(request.studentId())) {
            throw Problem.invalid("Uwagi nie można przenieść na innego ucznia");
        }
        note.setContent(request.content());
        note.setType(request.type());
        note.setLesson(lesson(request.lessonId(), note.getStudent()));
        note.setEditedAt(LocalDateTime.now());
        return NoteInfo.of(note);
    }

    @Transactional
    @PreAuthorize("@access.editNote(#noteId)")
    public void delete(Long noteId) {
        notes.deleteById(noteId);
    }

    private Lesson lesson(Long lessonId, Student student) {
        if (lessonId == null) {
            return null;
        }
        return lessons.findById(lessonId)
                .filter(l -> student.getSchoolClass() != null
                        && l.getSchoolClass().getId().equals(student.getSchoolClass().getId()))
                .orElseThrow(() -> Problem.invalid("To nie jest lekcja klasy tego ucznia"));
    }
}
