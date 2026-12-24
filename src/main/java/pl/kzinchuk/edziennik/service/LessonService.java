package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.LessonInfo;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessons;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;

    @PreAuthorize("@access.readClass(#classId)")
    public List<LessonInfo> ofClass(Long classId) {
        return timetable(lessons.findBySchoolClassId(classId));
    }

    @PreAuthorize("hasRole('ADMIN') or @access.isTeacher(#teacherId)")
    public List<LessonInfo> ofTeacher(Long teacherId) {
        return timetable(lessons.findByTeacherId(teacherId));
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LessonInfo add(@Valid LessonRequest request) {
        return save(new Lesson(), request);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public LessonInfo update(Long lessonId, @Valid LessonRequest request) {
        return save(lessons.findById(lessonId).orElseThrow(() -> Problem.notFound("lekcja")), request);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long lessonId) {
        lessons.delete(lessons.findById(lessonId).orElseThrow(() -> Problem.notFound("lekcja")));
    }

    private LessonInfo save(Lesson lesson, LessonRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw Problem.invalid("Lekcja musi się kończyć po rozpoczęciu");
        }
        checkFree(lesson, request, "Nauczyciel ma już zajęcia",
                lessons.findByTeacherIdAndDayOfWeek(request.teacherId(), request.dayOfWeek()));
        checkFree(lesson, request, "Klasa ma już lekcję",
                lessons.findBySchoolClassIdAndDayOfWeek(request.classId(), request.dayOfWeek()));

        lesson.setDayOfWeek(request.dayOfWeek());
        lesson.setStartTime(request.startTime());
        lesson.setEndTime(request.endTime());
        lesson.setClassroom(request.classroom());
        lesson.setSchoolClass(classes.findById(request.classId()).orElseThrow(() -> Problem.notFound("klasa")));
        lesson.setTeacher(teachers.findById(request.teacherId()).orElseThrow(() -> Problem.notFound("nauczyciel")));
        lesson.setSubject(request.subjectId() == null ? null
                : subjects.findById(request.subjectId()).orElseThrow(() -> Problem.notFound("przedmiot")));
        return LessonInfo.of(lessons.save(lesson));
    }

    /** Lessons may touch: one that ends at 8:45 does not collide with one that starts at 8:45. */
    private static void checkFree(Lesson edited, LessonRequest request, String message, List<Lesson> sameDay) {
        sameDay.stream()
                .filter(other -> !other.getId().equals(edited.getId()))
                .filter(other -> request.startTime().isBefore(other.getEndTime())
                        && request.endTime().isAfter(other.getStartTime()))
                .findFirst()
                .ifPresent(other -> {
                    throw Problem.conflict(message + " (" + other.getStartTime() + " - " + other.getEndTime() + ")");
                });
    }

    private static List<LessonInfo> timetable(List<Lesson> found) {
        return found.stream().map(LessonInfo::of).sorted(LessonInfo.BY_TIME).toList();
    }
}
