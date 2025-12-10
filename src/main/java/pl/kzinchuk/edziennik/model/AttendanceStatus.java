package pl.kzinchuk.edziennik.model;

public enum AttendanceStatus {
    PRESENT("Obecny"),
    ABSENT("Nieobecny"),
    EXCUSED("Usprawiedliwiony"),
    LATE("Spóźniony");

    private final String label;

    AttendanceStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}