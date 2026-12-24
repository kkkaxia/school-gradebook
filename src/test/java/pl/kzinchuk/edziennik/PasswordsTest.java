package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.kzinchuk.edziennik.security.Passwords;
import pl.kzinchuk.edziennik.service.Problem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordsTest {

    @ParameterizedTest
    @ValueSource(strings = {"", "1234567"})
    void shortPasswordsAreRefused(String password) {
        assertThatThrownBy(() -> Passwords.check(password)).isInstanceOf(Problem.class);
    }

    /** 40 Polish letters take 80 bytes, and BCrypt would silently ignore the last 8. */
    @Test
    void lengthIsCountedInBytes() {
        assertThat(Passwords.check("a".repeat(72))).hasSize(72);
        assertThatThrownBy(() -> Passwords.check("ż".repeat(40))).isInstanceOf(Problem.class);
    }

    @Test
    void randomPasswordsPassTheirOwnRules() {
        String password = Passwords.random();
        assertThat(Passwords.check(password)).isNotEqualTo(Passwords.random());
    }
}
