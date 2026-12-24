package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Lesson;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    @Override
    @EntityGraph(attributePaths = {"schoolClass", "subject", "teacher.user"})
    List<Lesson> findAll();

    @EntityGraph(attributePaths = {"schoolClass", "subject", "teacher.user"})
    List<Lesson> findBySchoolClassId(Long classId);

    @EntityGraph(attributePaths = {"schoolClass", "subject", "teacher.user"})
    List<Lesson> findByTeacherId(Long teacherId);

    @EntityGraph(attributePaths = {"schoolClass", "subject"})
    List<Lesson> findByTeacherUserId(Long userId);

    List<Lesson> findByTeacherIdAndDayOfWeek(Long teacherId, DayOfWeek day);

    List<Lesson> findBySchoolClassIdAndDayOfWeek(Long classId, DayOfWeek day);

    boolean existsByTeacherUserIdAndSchoolClassIdAndSubjectId(Long userId, Long classId, Long subjectId);

    boolean existsByTeacherUserIdAndSchoolClassId(Long userId, Long classId);

    boolean existsBySchoolClassIdAndDayOfWeekAndStartTime(Long classId, DayOfWeek day, LocalTime start);

    boolean existsByTeacherId(Long teacherId);

    boolean existsBySubjectId(Long subjectId);
}
