package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Teacher;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "subjects"})
    List<Teacher> findAll();

    @EntityGraph(attributePaths = {"user", "subjects"})
    Optional<Teacher> findByUserId(Long userId);

    boolean existsByIdAndUserId(Long teacherId, Long userId);

    boolean existsBySubjectsId(Long subjectId);
}
