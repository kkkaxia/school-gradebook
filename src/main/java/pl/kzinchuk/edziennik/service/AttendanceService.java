package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.repository.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    @Transactional
    public void saveOrUpdateAttendance(Long studentId, Long subjectId, Long teacherId, LocalDate date, AttendanceStatus status) {
        // 1. Sprawdź czy wpis już istnieje
        Optional<Attendance> existing = attendanceRepository.findByStudentIdAndSubjectIdAndDate(studentId, subjectId, date);

        if (existing.isPresent()) {
            // Aktualizacja
            Attendance attendance = existing.get();
            attendance.setStatus(status);
            attendanceRepository.save(attendance);
        } else {
            // Tworzenie nowego
            Student student = studentRepository.findById(studentId).orElseThrow();
            Subject subject = subjectRepository.findById(subjectId).orElseThrow();
            Teacher teacher = teacherRepository.findById(teacherId).orElseThrow();

            Attendance attendance = Attendance.builder()
                    .student(student)
                    .subject(subject)
                    .teacher(teacher)
                    .date(date)
                    .status(status)
                    .build();
            attendanceRepository.save(attendance);
        }
    }

    public AttendanceStatus getStatus(Long studentId, Long subjectId, LocalDate date) {
        return attendanceRepository.findByStudentIdAndSubjectIdAndDate(studentId, subjectId, date)
                .map(Attendance::getStatus)
                .orElse(null); // Jeśli brak wpisu, zwracamy null (brak zaznaczenia)
    }
    public List<Attendance> getStudentAttendance(Long studentId) {
        return attendanceRepository.findAllByStudentIdOrderByDateDesc(studentId);
    }
}