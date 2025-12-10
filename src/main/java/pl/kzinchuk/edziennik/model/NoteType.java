package pl.kzinchuk.edziennik.model;

public enum NoteType {
    POSITIVE("Pozytywna"),
    NEGATIVE("Negatywna"),
    NEUTRAL("Neutralna");

    private final String label;

    NoteType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}