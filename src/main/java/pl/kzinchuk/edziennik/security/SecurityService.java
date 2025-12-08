package pl.kzinchuk.edziennik.security;

import com.vaadin.flow.spring.security.AuthenticationContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SecurityService {

    private final AuthenticationContext authenticationContext;
    private final UserRepository userRepository;

    // Loguje wylogowanie
    public void logout() {
        authenticationContext.logout();
    }

    // Pobiera aktualnie zalogowanego użytkownika (pełną encję z bazy)
    public Optional<User> getAuthenticatedUser() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class)
                .map(userDetails -> userRepository.findByUsername(userDetails.getUsername()).orElse(null));
    }
}