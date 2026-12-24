package pl.kzinchuk.edziennik.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.UserRepository;

@Service
@RequiredArgsConstructor
class UserLoader implements UserDetailsService {

    private final UserRepository users;

    @Override
    public LoggedUser loadUserByUsername(String email) {
        return users.findByEmail(User.normalizeEmail(email)).map(LoggedUser::of)
                .orElseThrow(() -> new UsernameNotFoundException("Nieznany użytkownik"));
    }
}
