package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Parent;
import java.util.Optional;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    // Dodana metoda wyszukiwania po ID Usera
    Optional<Parent> findByUserId(Long userId);
}