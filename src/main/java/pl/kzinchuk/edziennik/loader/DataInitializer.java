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
        // Sprawdzamy czy baza jest pusta
        if (userRepository.count() == 0) {
            System.out.println("--- INICJALIZACJA: Tworzenie konta ADMINA ---");

            User admin = User.builder()
                    .firstName("Admin")      // <--- TO DODAJEMY (wymagane przez bazę)
                    .lastName("Systemowy")   // <--- TO TEŻ
                    .email("admin@edziennik.pl")
                    .password(passwordEncoder.encode("admin")) // Hasło: admin
                    .role(User.Role.ADMIN)
                    .passwordChangeRequired(false) // Admin startowy nie musi zmieniać hasła
                    .build();

            userRepository.save(admin);

            System.out.println("--- GOTOWE: Email: admin@edziennik.pl | Hasło: admin ---");
        }
    }
}