package pl.kzinchuk.edziennik.service;

import lombok.Getter;

/** A request that cannot be carried out, with a message for the user. */
@Getter
public class Problem extends RuntimeException {

    public enum Kind { NOT_FOUND, INVALID, CONFLICT }

    private final Kind kind;

    private Problem(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public static Problem notFound(String what) {
        return new Problem(Kind.NOT_FOUND, "Nie znaleziono: " + what);
    }

    public static Problem invalid(String message) {
        return new Problem(Kind.INVALID, message);
    }

    public static Problem conflict(String message) {
        return new Problem(Kind.CONFLICT, message);
    }
}
