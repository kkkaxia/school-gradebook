package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Homework;

import java.util.List;

@Repository
public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    // Stara metoda (zostawiamy ją, ale nowa jest bezpieczniejsza dla widoków)
    List<Homework> findBySchoolClassIdOrderByDeadlineAsc(Long classId);

    // --- NOWA METODA (NAPRAWCZA) ---
    // Pobiera zadanie WRAZ z przedmiotem i nauczycielem (JOIN FETCH)
    // Zapobiega błędowi LazyInitializationException w tabeli.
    @Query("SELECT h FROM Homework h JOIN FETCH h.subject JOIN FETCH h.teacher WHERE h.schoolClass.id = :classId ORDER BY h.deadline ASC")
    List<Homework> findAllByClassIdWithDetails(@Param("classId") Long classId);
}