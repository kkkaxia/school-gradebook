package pl.kzinchuk.edziennik.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.repository.*;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogicUnitTests {

    @Mock SchoolClassRepository classRepo;
    @Mock StudentRepository studentRepo;
    @Mock LessonRepository lessonRepo;
    @Mock HomeworkRepository homeworkRepo;

    @InjectMocks SchoolClassService classService;

    // TEST 9: Logika usuwania klasy (Cleaning)
    @Test
    void shouldCleanRelationsBeforeDeletingClass() {
        // Given
        Long classId = 1L;
        SchoolClass clazz = new SchoolClass();
        clazz.setId(classId);

        Student s1 = new Student();
        s1.setSchoolClass(clazz);
        clazz.setStudents(List.of(s1));

        when(classRepo.findById(classId)).thenReturn(Optional.of(clazz));

        // When
        classService.deleteClass(classId);

        // Then
        verify(lessonRepo).deleteAll(any());   // Czy usunięto lekcje?
        verify(homeworkRepo).deleteAll(any()); // Czy usunięto zadania?
        verify(studentRepo).save(s1);          // Czy zapisano studenta (z nullem w klasie)?
        verify(classRepo).delete(clazz);       // Czy usunięto klasę?
    }
}