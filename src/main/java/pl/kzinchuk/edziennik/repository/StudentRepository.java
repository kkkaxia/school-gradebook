package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Student;

import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Znajdź uczniów z danej klasy
    List<Student> findBySchoolClassId(Long classId);

    // Znajdź profil ucznia po ID użytkownika
    java.util.Optional<Student> findByUserId(Long userId);

    // --- NOWA METODA (PANCERNA) ---
    // Pobiera tylko ID klasy dla danego ucznia.
    // Nie ładuje obiektów, więc nie ma ryzyka LazyInitializationException.
    @Query("SELECT s.schoolClass.id FROM Student s WHERE s.id = :studentId")
    Long findClassIdByStudentId(@Param("studentId") Long studentId);
}