package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Subject;

import java.util.Comparator;

public record SubjectInfo(Long id, String name) {

    public static final Comparator<SubjectInfo> BY_NAME = Comparator.comparing(SubjectInfo::name, Alphabet.POLISH);

    public static SubjectInfo of(Subject subject) {
        return new SubjectInfo(subject.getId(), subject.getName());
    }
}
