package pl.kzinchuk.edziennik.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum NoteType {
    POSITIVE("Pozytywna"),
    NEGATIVE("Negatywna"),
    NEUTRAL("Neutralna");

    private final String label;
}
