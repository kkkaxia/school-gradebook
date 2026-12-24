package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Note;
import pl.kzinchuk.edziennik.model.NoteType;

import java.time.LocalDateTime;

public record NoteInfo(Long id, Long studentId, Long teacherId, String teacherName, NoteType type, String content,
                       LocalDateTime createdAt, LocalDateTime editedAt) {

    public static NoteInfo of(Note note) {
        return new NoteInfo(note.getId(), note.getStudent().getId(), note.getTeacher().getId(),
                TeacherInfo.nameOf(note.getTeacher()), note.getType(), note.getContent(),
                note.getCreatedAt(), note.getEditedAt());
    }
}
