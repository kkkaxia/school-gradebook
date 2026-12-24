package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Grade;

import java.util.List;

public interface GradeRepository extends JpaRepository<Grade, Long> {

    @Override
    @EntityGraph(attributePaths = {"student", "subject", "teacher.user"})
    List<Grade> findAll();

    @EntityGraph(attributePaths = {"student", "subject", "teacher.user"})
    List<Grade> findByStudentIdOrderByCreatedAt(Long studentId);

    @EntityGraph(attributePaths = {"student", "subject", "teacher.user"})
    List<Grade> findByStudentSchoolClassIdAndSubjectIdOrderByCreatedAt(Long classId, Long subjectId);

    boolean existsByTeacherId(Long teacherId);

    boolean existsBySubjectId(Long subjectId);
}
