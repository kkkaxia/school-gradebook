package pl.kzinchuk.edziennik.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kzinchuk.edziennik.dto.CreateLessonRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock private LessonRepository lessonRepository;
    @Mock private SchoolClassRepository classRepository;
    @Mock private TeacherRepository teacherRepository;
    @Mock private SubjectRepository subjectRepository;

    @InjectMocks private LessonService lessonService;

    // TEST 5: Dodanie lekcji (Brak konfliktów)
    @Test
    void shouldAddLessonWhenNoConflict() {
        // Given
        CreateLessonRequest req = createRequest();
        when(classRepository.findById(any())).thenReturn(Optional.of(new SchoolClass()));
        when(teacherRepository.findById(any())).thenReturn(Optional.of(new Teacher()));

        // Brak istniejących lekcji
        when(lessonRepository.findByTeacherIdAndDayOfWeek(any(), any())).thenReturn(List.of());
        when(lessonRepository.findBySchoolClassIdAndDayOfWeek(any(), any())).thenReturn(List.of());

        // When
        lessonService.addLesson(req);

        // Then
        verify(lessonRepository).save(any(Lesson.class));
    }

    // TEST 6: Konflikt Nauczyciela (Nakładanie się czasu)
    @Test
    void shouldThrowExceptionWhenTeacherHasConflict() {
        // Given
        CreateLessonRequest req = createRequest(); // 8:00 - 8:45

        // Istniejąca lekcja nauczyciela: 8:30 - 9:15 (KOLIZJA!)
        Lesson existing = Lesson.builder()
                .startTime(LocalTime.of(8, 30))
                .endTime(LocalTime.of(9, 15))
                .build();

        when(classRepository.findById(any())).thenReturn(Optional.of(new SchoolClass()));
        when(teacherRepository.findById(any())).thenReturn(Optional.of(new Teacher()));
        when(lessonRepository.findByTeacherIdAndDayOfWeek(any(), any())).thenReturn(List.of(existing));

        // When & Then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> lessonService.addLesson(req));
        assertTrue(ex.getMessage().contains("Nauczyciel ma już zajęcia"));
    }

    // TEST 7: Konflikt Klasy
    @Test
    void shouldThrowExceptionWhenClassHasConflict() {
        // Given
        CreateLessonRequest req = createRequest();
        Lesson existing = Lesson.builder() // Lekcja w tym samym czasie
                .startTime(LocalTime.of(8, 0))
                .endTime(LocalTime.of(8, 45))
                .build();

        when(classRepository.findById(any())).thenReturn(Optional.of(new SchoolClass()));
        when(teacherRepository.findById(any())).thenReturn(Optional.of(new Teacher()));
        when(lessonRepository.findBySchoolClassIdAndDayOfWeek(any(), any())).thenReturn(List.of(existing));

        // When & Then
        assertThrows(RuntimeException.class, () -> lessonService.addLesson(req));
    }

    // TEST 8: Edycja Lekcji (Ignorowanie samej siebie)
    @Test
    void shouldUpdateLessonIgnoringSelfConflict() {
        // Given
        Long lessonId = 100L;
        CreateLessonRequest req = createRequest();

        Lesson self = Lesson.builder().id(lessonId).startTime(LocalTime.of(8,0)).endTime(LocalTime.of(8,45)).build();

        when(lessonRepository.findById(lessonId)).thenReturn(Optional.of(self));
        when(classRepository.findById(any())).thenReturn(Optional.of(new SchoolClass()));
        when(teacherRepository.findById(any())).thenReturn(Optional.of(new Teacher()));

        // Repozytorium zwraca "siebie", co normalnie byłoby kolizją
        when(lessonRepository.findByTeacherIdAndDayOfWeek(any(), any())).thenReturn(java.util.ArrayList.class.cast(new java.util.ArrayList<>(List.of(self))));
        when(lessonRepository.findBySchoolClassIdAndDayOfWeek(any(), any())).thenReturn(java.util.ArrayList.class.cast(new java.util.ArrayList<>(List.of(self))));

        // When
        lessonService.updateLesson(lessonId, req);

        // Then
        verify(lessonRepository).save(any(Lesson.class)); // Powinno przejść, bo serwis usunie "self" z listy do sprawdzenia
    }

    private CreateLessonRequest createRequest() {
        CreateLessonRequest r = new CreateLessonRequest();
        r.setDayOfWeek("MONDAY");
        r.setStartTime(LocalTime.of(8, 0));
        r.setEndTime(LocalTime.of(8, 45));
        r.setClassId(1L);
        r.setTeacherId(1L);
        return r;
    }
}