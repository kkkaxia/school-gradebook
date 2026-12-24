package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Role;

import java.util.Comparator;

/** An account. profileId is the id of the teacher, pupil or parent, empty for an administrator. */
public record AccountInfo(Long userId, Long profileId, String firstName, String lastName, String email, Role role) {

    public static final Comparator<AccountInfo> BY_NAME = Alphabet.byName(AccountInfo::lastName, AccountInfo::firstName);

    public String fullName() {
        return firstName + " " + lastName;
    }
}
