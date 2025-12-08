package pl.kzinchuk.edziennik.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_user") // "user" to słowo kluczowe w SQL, więc używamy "app_user"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // Zahashowane hasło

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // --- TO JEST TWOJE WYMAGANIE ---
    // true = użytkownik musi zmienić hasło (blokada)
    // false = użytkownik zmienił hasło (dostęp pełny)
    @Column(nullable = false)
    private boolean passwordChangeRequired;

    public enum Role {
        ADMIN, TEACHER, STUDENT, PARENT
    }
}