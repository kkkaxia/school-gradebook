package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Student;

import java.util.List; // <--- Pamiętaj o imporcie

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    // Nowa metoda: znajdź wszystkich uczniów z konkretnej klasy
    List<Student> findBySchoolClassId(Long classId);

    // Metoda używana w UserService (już ją masz, ale dla porządku zostawiam)
    java.util.Optional<Student> findByUserId(Long userId);
}