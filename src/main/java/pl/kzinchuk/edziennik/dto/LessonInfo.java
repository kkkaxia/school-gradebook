package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.Subject;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Comparator;

public record LessonInfo(Long id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, String classroom,
                         Long classId, String className, Long subjectId, String subjectName,
                         Long teacherId, String teacherName) {

    /** Monday first. The database keeps names of days, so its own order would be alphabetical. */
    public static final Comparator<LessonInfo> BY_TIME =
            Comparator.comparing(LessonInfo::dayOfWeek).thenComparing(LessonInfo::startTime);

    public static LessonInfo of(Lesson lesson) {
        Subject subject = lesson.getSubject();
        return new LessonInfo(lesson.getId(), lesson.getDayOfWeek(), lesson.getStartTime(), lesson.getEndTime(),
                lesson.getClassroom(), lesson.getSchoolClass().getId(), lesson.getSchoolClass().getName(),
                subject == null ? null : subject.getId(), subject == null ? null : subject.getName(),
                lesson.getTeacher().getId(), TeacherInfo.nameOf(lesson.getTeacher()));
    }
}
