package pl.kzinchuk.edziennik.dto;

/** A subject that the logged-in teacher has with a class, taken from the timetable. */
public record Teaching(ClassInfo schoolClass, SubjectInfo subject) {
}
