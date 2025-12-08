package pl.kzinchuk.edziennik.dto;

import lombok.Data;
import pl.kzinchuk.edziennik.model.NoteType;

@Data
public class CreateNoteRequest {
    private Long studentId;
    private Long teacherId;
    private String content;
    private NoteType type;
    private Long lessonId;
}