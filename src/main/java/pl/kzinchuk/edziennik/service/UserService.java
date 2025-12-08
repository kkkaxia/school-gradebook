package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder; // Wstrzyknięte z SecurityConfig

    // --- CREATE ---

    // 1. ADMIN TWORZY UŻYTKOWNIKA
    public User createUser(String username, String tempPassword, User.Role role) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("Użytkownik o takim loginie już istnieje");
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(tempPassword))
                .role(role)
                .passwordChangeRequired(true) // Wymuszamy zmianę przy pierwszym logowaniu
                .build();
        return userRepository.save(user);
    }

    // --- READ ---

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Użytkownik nie istnieje"));
    }

    // --- UPDATE ---

    // 2. UŻYTKOWNIK ZMIENIA SWOJE HASŁO (Logika zmiany przy pierwszym logowaniu)
    public void changePassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Użytkownik nie istnieje"));

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeRequired(false); // Zdejmujemy blokadę
        userRepository.save(user);
    }

    // 3. ADMIN EDYTUJE DANE (np. zmiana roli lub loginu)
    public User updateUser(Long id, String newUsername, User.Role newRole) {
        User user = getUserById(id);

        // Jeśli zmieniamy login, sprawdzamy czy nowy nie jest zajęty (chyba że to ten sam)
        if (!user.getUsername().equals(newUsername) && userRepository.findByUsername(newUsername).isPresent()) {
            throw new RuntimeException("Login jest już zajęty");
        }

        user.setUsername(newUsername);
        user.setRole(newRole);
        return userRepository.save(user);
    }

    // 4. ADMIN RESETUJE HASŁO (np. uczeń zapomniał)
    // Ustawia nowe hasło tymczasowe i ZNOWU wymusza zmianę
    public void adminResetPassword(Long id, String tempPassword) {
        User user = getUserById(id);
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setPasswordChangeRequired(true); // Ponowne wymuszenie zmiany
        userRepository.save(user);
    }

    // --- DELETE ---

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Użytkownik nie istnieje");
        }
        userRepository.deleteById(id);
    }
}