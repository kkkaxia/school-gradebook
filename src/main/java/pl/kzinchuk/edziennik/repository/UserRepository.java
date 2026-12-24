package pl.kzinchuk.edziennik.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.kzinchuk.edziennik.dto.AccountInfo;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    String ACCOUNT = """
            select new pl.kzinchuk.edziennik.dto.AccountInfo(
                u.id, coalesce(s.id, t.id, p.id), u.firstName, u.lastName, u.email, u.role)
            from User u
            left join Student s on s.user = u
            left join Teacher t on t.user = u
            left join Parent p on p.user = u
            """;

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    @Query(ACCOUNT)
    List<AccountInfo> findAccounts();

    @Query(ACCOUNT + "where u.id = :userId")
    AccountInfo findAccount(Long userId);
}
