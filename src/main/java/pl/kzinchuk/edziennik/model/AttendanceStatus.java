package pl.kzinchuk.edziennik.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AttendanceStatus {
    PRESENT("Obecny"),
    ABSENT("Nieobecny"),
    EXCUSED("Usprawiedliwiony"),
    LATE("Spóźniony");

    private final String label;
}
