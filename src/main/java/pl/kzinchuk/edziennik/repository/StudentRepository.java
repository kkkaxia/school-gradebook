package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.kzinchuk.edziennik.model.Student;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "schoolClass"})
    List<Student> findAll();

    @EntityGraph(attributePaths = {"user", "schoolClass"})
    List<Student> findBySchoolClassIdIn(Collection<Long> classIds);

    @EntityGraph(attributePaths = {"user", "schoolClass"})
    Optional<Student> findByUserId(Long userId);

    @Query("select s.schoolClass.id from Student s where s.id = :studentId")
    Optional<Long> findClassId(Long studentId);

    boolean existsByIdAndUserId(Long studentId, Long userId);

    boolean existsByUserIdAndSchoolClassId(Long userId, Long classId);

    List<Student> findBySchoolClassId(Long classId);
}
