package pl.kzinchuk.edziennik.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.repository.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentRepository studentRepository;
    @Mock private TeacherRepository teacherRepository;
    @Mock private ParentRepository parentRepository;
    @Mock private SchoolClassRepository schoolClassRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    // TEST 1: Sukces - Tworzenie Studenta z przypisaniem do klasy
    @Test
    void shouldCreateStudentWithClass() {
        // Given
        String email = "jan@test.pl";
        Long classId = 1L;
        SchoolClass schoolClass = new SchoolClass();
        schoolClass.setId(classId);

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(schoolClassRepository.findById(classId)).thenReturn(Optional.of(schoolClass));
        when(passwordEncoder.encode(any())).thenReturn("hashedPass");

        // When
        userService.createUser("Jan", "Kowalski", email, "pass", User.Role.STUDENT,
                classId, null, null, null);

        // Then
        verify(userRepository).save(any(User.class));
        verify(studentRepository).save(any(Student.class)); // Sprawdzamy czy zapisał się profil
    }

    // TEST 2: Błąd - Email zajęty
    @Test
    void shouldThrowExceptionWhenEmailTaken() {
        // Given
        String email = "zajety@test.pl";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(new User()));

        // When & Then
        assertThrows(RuntimeException.class, () ->
                userService.createUser("Jan", "Kowalski", email, "pass", User.Role.STUDENT, null, null, null, null)
        );
    }

    // TEST 3: Sukces - Tworzenie Nauczyciela
    @Test
    void shouldCreateTeacherProfile() {
        // Given
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());

        // When
        userService.createUser("Adam", "Nowak", "belfer@test.pl", "pass", User.Role.TEACHER,
                null, null, null, null);

        // Then
        verify(teacherRepository).save(any(Teacher.class));
    }

    // TEST 4: Błąd - Zmiana roli w edycji
    @Test
    void shouldThrowExceptionWhenChangingRole() {
        // Given
        User existingUser = User.builder().id(1L).email("test@test.pl").role(User.Role.STUDENT).build();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));

        // When & Then - Próbujemy zmienić rolę na TEACHER
        assertThrows(RuntimeException.class, () ->
                userService.updateUser(1L, "Jan", "Kowalski", "test@test.pl", User.Role.TEACHER, null, null, null, null)
        );
    }
}