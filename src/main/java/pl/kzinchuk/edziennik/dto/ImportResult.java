package pl.kzinchuk.edziennik.dto;

import java.util.List;

/** How many records were added. Records that already existed are left as they were and not counted. */
public record ImportResult(int subjects, int classes, int accounts, int lessons, List<NewPassword> passwords) {

    /** A temporary password drawn for an account that had none in the file. Shown once. */
    public record NewPassword(String email, String password) {
    }
}
