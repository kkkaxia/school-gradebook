package pl.kzinchuk.edziennik.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Role {
    ADMIN("Administrator"),
    TEACHER("Nauczyciel"),
    STUDENT("Uczeń"),
    PARENT("Rodzic");

    private final String label;
}
