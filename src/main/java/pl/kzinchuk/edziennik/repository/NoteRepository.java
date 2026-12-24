package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Note;

import java.util.List;

public interface NoteRepository extends JpaRepository<Note, Long> {

    @EntityGraph(attributePaths = {"student", "teacher.user"})
    List<Note> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    boolean existsByIdAndTeacherUserId(Long noteId, Long userId);

    boolean existsByTeacherId(Long teacherId);
}
