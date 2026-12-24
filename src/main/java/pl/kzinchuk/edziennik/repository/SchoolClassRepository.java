package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.kzinchuk.edziennik.model.SchoolClass;

import java.util.List;
import java.util.Optional;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {

    @EntityGraph(attributePaths = "supervisor.user")
    List<SchoolClass> findAllByOrderByName();

    /** Classes in which the teacher has lessons, and the class the teacher supervises. */
    @Query("""
            select c from SchoolClass c left join fetch c.supervisor t left join fetch t.user u
            where u.id = :userId
               or exists (select l from Lesson l where l.schoolClass = c and l.teacher.user.id = :userId)
            order by c.name
            """)
    List<SchoolClass> findByTeacher(Long userId);

    Optional<SchoolClass> findByName(String name);

    Optional<SchoolClass> findBySupervisorId(Long teacherId);

    Optional<SchoolClass> findBySupervisorUserId(Long userId);

    boolean existsByIdAndSupervisorUserId(Long classId, Long userId);
}
