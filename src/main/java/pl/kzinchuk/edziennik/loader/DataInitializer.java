package pl.kzinchuk.edziennik.loader;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.UserRepository;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Sprawdzamy, czy w bazie jest jakikolwiek użytkownik
        if (userRepository.count() == 0) {
            System.out.println("--- INICJALIZACJA DANYCH: Tworzenie konta ADMINA ---");

            User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin")) // Hasło: admin
                    .role(User.Role.ADMIN)
                    .passwordChangeRequired(false) // Admina startowego nie blokujemy
                    .build();

            userRepository.save(admin);

            System.out.println("--- GOTOWE: Login: admin | Hasło: admin ---");
        }
    }
}