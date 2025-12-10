package pl.kzinchuk.edziennik.security;

import com.vaadin.flow.spring.security.VaadinWebSecurity;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import pl.kzinchuk.edziennik.view.LoginView;

@EnableWebSecurity
@Configuration
public class SecurityConfig extends VaadinWebSecurity {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        // 1. Konfiguracja wyjątków (co ma być dostępne BEZ logowania)
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(new AntPathRequestMatcher("/images/*.png")).permitAll()

                // Swagger UI v3 (SpringDoc)
                .requestMatchers(new AntPathRequestMatcher("/swagger-ui/**")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/swagger-ui.html")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/v3/api-docs/**")).permitAll()

                // Opcjonalnie: H2 Console (jeśli używasz)
                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
        );

        // 2. Wyłączenie CSRF dla API (żeby Swagger mógł wysyłać requesty)
        http.csrf(csrf -> csrf.ignoringRequestMatchers(new AntPathRequestMatcher("/api/**")));

        // 3. Ważne: Super.configure na końcu – to tu Vaadin zapina swoje zabezpieczenia
        super.configure(http);

        // 4. Ustawiamy widok logowania
        setLoginView(http, LoginView.class);
    }

    // Metodę configure(WebSecurity web) usuwamy całkowicie - requestMatchers powyżej wystarczą.

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}