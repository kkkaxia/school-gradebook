package pl.kzinchuk.edziennik.setup;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.UserRepository;
import pl.kzinchuk.edziennik.security.Passwords;

/** Creates an administrator in a database that has none. The password has to be changed at the first login. */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
class FirstAdmin implements ApplicationRunner {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    @Value("${gradebook.admin-email}")
    private String email;

    @Value("${gradebook.admin-password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.ADMIN)) {
            return;
        }
        boolean drawn = password.isEmpty();
        String first = drawn ? Passwords.random() : BadSetting.password("ADMIN_PASSWORD", password);
        users.save(User.builder().firstName("Administrator").lastName("Szkoły").email(User.normalizeEmail(email))
                .password(encoder.encode(first)).role(Role.ADMIN).passwordChangeRequired(true).build());
        log.info("Created the administrator {}{}", email, drawn ? " with the temporary password " + first : "");
    }
}
