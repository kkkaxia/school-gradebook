package pl.kzinchuk.edziennik.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * The person behind the current request. A user with a temporary password has no role yet, so every service method
 * refuses, on the screens and in the REST API, until the password is changed.
 */
public record LoggedUser(Long id, String email, String fullName, String password, Role role, boolean mustChangePassword)
        implements UserDetails {

    static LoggedUser of(User user) {
        return new LoggedUser(user.getId(), user.getEmail(), user.getFirstName() + " " + user.getLastName(),
                user.getPassword(), user.getRole(), user.isPasswordChangeRequired());
    }

    public static Optional<LoggedUser> current() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getPrincipal() instanceof LoggedUser user
                ? Optional.of(user) : Optional.empty();
    }

    /** For code that runs only after a role check. */
    public static LoggedUser require() {
        return current().orElseThrow(() -> new AccessDeniedException("Nikt nie jest zalogowany"));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return mustChangePassword ? List.of() : List.of(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    /** The password hash stays out of logs. */
    @Override
    public String toString() {
        return email;
    }
}
