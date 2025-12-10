package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pl.kzinchuk.edziennik.model.Lesson;

import java.time.DayOfWeek; // <--- WAŻNY IMPORT
import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {

    // Pobierz plan dla klasy
    // Spring Data jest mądry - widzi pole 'dayOfWeek' typu Enum i sam wie, jak sortować (według kolejności dni tygodnia)
    List<Lesson> findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(Long classId);

    // Pobierz plan dla nauczyciela
    List<Lesson> findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(Long teacherId);

    // --- NOWE METODY DO WALIDACJI (POPRAWIONE TYPY) ---

    // Szukamy po Enumie, nie po Stringu!
    List<Lesson> findByTeacherIdAndDayOfWeek(Long teacherId, DayOfWeek dayOfWeek);

    List<Lesson> findBySchoolClassIdAndDayOfWeek(Long classId, DayOfWeek dayOfWeek);
}