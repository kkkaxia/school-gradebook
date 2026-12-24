package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Homework;

import java.util.List;

public interface HomeworkRepository extends JpaRepository<Homework, Long> {

    @EntityGraph(attributePaths = {"schoolClass", "subject", "teacher.user"})
    List<Homework> findBySchoolClassIdOrderByDeadline(Long classId);

    boolean existsByTeacherId(Long teacherId);

    boolean existsBySubjectId(Long subjectId);
}
