package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Homework;

import java.util.List;

@Repository
public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    // Pokaż zadania dla klasy X, posortowane od najpilniejszych (termin oddania)
    List<Homework> findBySchoolClassIdOrderByDeadlineAsc(Long classId);
}