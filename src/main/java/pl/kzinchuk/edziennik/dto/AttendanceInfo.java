package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Attendance;
import pl.kzinchuk.edziennik.model.AttendanceStatus;

import java.time.LocalDate;

public record AttendanceInfo(Long studentId, LocalDate date, String subjectName, AttendanceStatus status) {

    public static AttendanceInfo of(Attendance attendance) {
        return new AttendanceInfo(attendance.getStudent().getId(), attendance.getDate(),
                attendance.getSubject().getName(), attendance.getStatus());
    }
}
