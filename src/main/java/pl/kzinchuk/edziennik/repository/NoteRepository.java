package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Note;

import java.util.List;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    // Zwykła metoda (może powodować problemy z Lazy Loading w widoku)
    List<Note> findByStudentId(Long studentId);

    // NOWA METODA: Pobiera uwagę WRAZ z nauczycielem i jego danymi osobowymi (User)
    // Dzięki temu w tabeli możemy bezpiecznie wyświetlić "Wystawił: Jan Kowalski"
    @Query("SELECT n FROM Note n JOIN FETCH n.teacher t JOIN FETCH t.user WHERE n.student.id = :studentId")
    List<Note> findAllByStudentIdWithDetails(@Param("studentId") Long studentId);
}