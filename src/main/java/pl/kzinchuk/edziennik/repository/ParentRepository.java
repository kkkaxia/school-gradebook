package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.kzinchuk.edziennik.model.Parent;

import java.util.List;
import java.util.Optional;

public interface ParentRepository extends JpaRepository<Parent, Long> {

    @Override
    @EntityGraph(attributePaths = {"user", "children.user"})
    List<Parent> findAll();

    Optional<Parent> findByUserId(Long userId);

    boolean existsByIdAndUserId(Long parentId, Long userId);

    boolean existsByUserIdAndChildrenId(Long userId, Long studentId);

    boolean existsByUserIdAndChildrenSchoolClassId(Long userId, Long classId);
}
