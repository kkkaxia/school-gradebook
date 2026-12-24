package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Attendance;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByStudentIdAndSubjectIdAndDate(Long studentId, Long subjectId, LocalDate date);

    @EntityGraph(attributePaths = "subject")
    List<Attendance> findByStudentIdOrderByDateDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "subject"})
    List<Attendance> findByStudentSchoolClassIdAndSubjectIdAndDate(Long classId, Long subjectId, LocalDate date);

    boolean existsByTeacherId(Long teacherId);

    boolean existsBySubjectId(Long subjectId);
}
