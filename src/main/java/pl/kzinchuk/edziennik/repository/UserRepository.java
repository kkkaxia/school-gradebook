package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Data JPA sam wygeneruje zapytanie SQL na podstawie nazwy metody
    Optional<User> findByEmail(String email);
}