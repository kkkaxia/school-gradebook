package pl.kzinchuk.edziennik.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.AttendanceInfo;
import pl.kzinchuk.edziennik.model.Attendance;
import pl.kzinchuk.edziennik.model.AttendanceStatus;
import pl.kzinchuk.edziennik.repository.AttendanceRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.time.LocalDate;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendance;
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;

    @PreAuthorize("@access.readWholeStudent(#studentId)")
    public List<AttendanceInfo> ofStudent(Long studentId) {
        return attendance.findByStudentIdOrderByDateDesc(studentId).stream().map(AttendanceInfo::of).toList();
    }

    @PreAuthorize("@access.teaches(#classId, #subjectId)")
    public List<AttendanceInfo> ofClass(Long classId, Long subjectId, LocalDate date) {
        return attendance.findByStudentSchoolClassIdAndSubjectIdAndDate(classId, subjectId, date).stream()
                .map(AttendanceInfo::of).toList();
    }

    /** One entry for a pupil, a subject and a day: a second one replaces the first. */
    @Transactional
    @PreAuthorize("@access.teachesStudent(#studentId, #subjectId)")
    public void mark(Long studentId, Long subjectId,
                     @NotNull @PastOrPresent(message = "Nie można sprawdzić obecności z wyprzedzeniem") LocalDate date,
                     @NotNull(message = "Wybierz status") AttendanceStatus status) {
        Attendance entry = attendance.findByStudentIdAndSubjectIdAndDate(studentId, subjectId, date)
                .orElseGet(() -> Attendance.builder()
                        .date(date)
                        .student(students.getReferenceById(studentId))
                        .subject(subjects.getReferenceById(subjectId))
                        .build());
        entry.setStatus(status);
        entry.setTeacher(teachers.findByUserId(LoggedUser.require().id()).orElseThrow());
        attendance.save(entry);
    }
}
