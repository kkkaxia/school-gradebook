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

    public void logout() {
        authenticationContext.logout();
    }

    public Optional<User> getAuthenticatedUser() {
        return authenticationContext.getAuthenticatedUser(UserDetails.class)
                .map(userDetails -> userRepository.findByEmail(userDetails.getUsername()).orElse(null));
    }
}