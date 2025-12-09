package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Student;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // Znajdź studenta po kluczu obcym do tabeli User
    Optional<Student> findByUserId(Long userId);
}