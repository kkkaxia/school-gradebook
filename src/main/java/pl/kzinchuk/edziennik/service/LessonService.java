package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateLessonRequest;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.repository.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    // --- POBIERANIE PLANU ---

    public List<Lesson> getTimetableForClass(Long classId) {
        return lessonRepository.findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(classId);
    }

    public List<Lesson> getTimetableForTeacher(Long teacherId) {
        return lessonRepository.findByTeacherIdOrderByDayOfWeekAscStartTimeAsc(teacherId);
    }

    // --- TWORZENIE ---

    public Lesson addLesson(CreateLessonRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        DayOfWeek dayEnum;
        try {
            dayEnum = DayOfWeek.valueOf(request.getDayOfWeek());
        } catch (Exception e) {
            throw new RuntimeException("Niepoprawny dzień: " + request.getDayOfWeek());
        }

        // Walidacja konfliktów (dla nowej lekcji sprawdzamy wszystko)
        validateConflicts(request, dayEnum, null);

        Subject subject = null;
        if (request.getSubjectId() != null) {
            subject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));
        }

        Lesson lesson = Lesson.builder()
                .dayOfWeek(dayEnum)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .classroom(request.getClassroom())
                .schoolClass(schoolClass)
                .subject(subject)
                .teacher(teacher)
                .build();

        return lessonRepository.save(lesson);
    }

    // --- EDYCJA (NOWOŚĆ) ---

    public Lesson updateLesson(Long id, CreateLessonRequest request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lekcja nie istnieje"));

        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        DayOfWeek dayEnum;
        try {
            dayEnum = DayOfWeek.valueOf(request.getDayOfWeek());
        } catch (Exception e) {
            throw new RuntimeException("Niepoprawny dzień: " + request.getDayOfWeek());
        }

        // Walidacja konfliktów (DLA EDYCJI: przekazujemy ID lekcji, którą ignorujemy)
        validateConflicts(request, dayEnum, id);

        Subject subject = null;
        if (request.getSubjectId() != null) {
            subject = subjectRepository.findById(request.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));
        }

        // Aktualizacja pól
        lesson.setDayOfWeek(dayEnum);
        lesson.setStartTime(request.getStartTime());
        lesson.setEndTime(request.getEndTime());
        lesson.setClassroom(request.getClassroom());
        lesson.setSchoolClass(schoolClass);
        lesson.setSubject(subject);
        lesson.setTeacher(teacher);

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    // --- Metoda pomocnicza do walidacji (obsługuje dodawanie i edycję) ---
    private void validateConflicts(CreateLessonRequest request, DayOfWeek day, Long ignoreLessonId) {
        // 1. Sprawdzamy Nauczyciela
        List<Lesson> teacherLessons = lessonRepository.findByTeacherIdAndDayOfWeek(request.getTeacherId(), day);
        // Jeśli edytujemy, usuwamy z listy "siebie samego", żeby nie było fałszywego alarmu
        if (ignoreLessonId != null) {
            teacherLessons.removeIf(l -> l.getId().equals(ignoreLessonId));
        }
        checkForConflicts(teacherLessons, request.getStartTime(), request.getEndTime(), "Nauczyciel ma już zajęcia!");

        // 2. Sprawdzamy Klasę
        List<Lesson> classLessons = lessonRepository.findBySchoolClassIdAndDayOfWeek(request.getClassId(), day);
        if (ignoreLessonId != null) {
            classLessons.removeIf(l -> l.getId().equals(ignoreLessonId));
        }
        checkForConflicts(classLessons, request.getStartTime(), request.getEndTime(), "Ta klasa ma już lekcję!");
    }

    private void checkForConflicts(List<Lesson> existingLessons, LocalTime newStart, LocalTime newEnd, String errorMessage) {
        for (Lesson existing : existingLessons) {
            if (newStart.isBefore(existing.getEndTime()) && newEnd.isAfter(existing.getStartTime())) {
                throw new RuntimeException(errorMessage +
                        " (" + existing.getStartTime() + " - " + existing.getEndTime() + ")");
            }
        }
    }
}