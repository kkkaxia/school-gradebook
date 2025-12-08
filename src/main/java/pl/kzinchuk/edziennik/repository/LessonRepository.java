package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Lesson;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    // Pobierz plan dla klasy X, posortowany chronologicznie
    // Spring Data jest mądry: OrderByDayOfWeekAsc... zadziała, ale prościej posortować w Javie lub bazie
    List<Lesson> findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(Long classId);

    // Opcjonalnie: Plan dla nauczyciela
    List<Lesson> findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(Long teacherId);
}