package pl.kzinchuk.edziennik.security;

import pl.kzinchuk.edziennik.service.Problem;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.stream.Collectors;

/** Rules for passwords and random temporary ones. */
public final class Passwords {

    public static final int MIN_LENGTH = 8;
    /** BCrypt ignores everything after 72 bytes. */
    private static final int MAX_BYTES = 72;
    /** Without characters that look alike, because the password is copied by hand. */
    private static final String ALPHABET = "abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int RANDOM_LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {
    }

    public static String check(String password) {
        if (password == null || password.length() < MIN_LENGTH) {
            throw Problem.invalid("Hasło musi mieć co najmniej " + MIN_LENGTH + " znaków");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw Problem.invalid("Hasło jest za długie");
        }
        return password;
    }

    public static String random() {
        return RANDOM.ints(RANDOM_LENGTH, 0, ALPHABET.length())
                .mapToObj(i -> String.valueOf(ALPHABET.charAt(i))).collect(Collectors.joining());
    }
}
