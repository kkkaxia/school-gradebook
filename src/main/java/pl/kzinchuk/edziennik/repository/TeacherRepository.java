package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Teacher;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    // Dodana metoda wyszukiwania po ID Usera
    Optional<Teacher> findByUserId(Long userId);

    boolean existsBySubjects_Id(Long subjectId);
}