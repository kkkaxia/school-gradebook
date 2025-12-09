package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.repository.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final PasswordEncoder passwordEncoder;

    // --- CREATE ---
    @Transactional
    public User createUser(String firstName, String lastName, String email, String tempPassword, User.Role role,
                           Long classId,
                           Set<Long> subjectIds,
                           Long supervisedClassId,
                           Set<Long> childIds) {

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Użytkownik o takim emailu już istnieje");
        }

        User user = User.builder()
                .firstName(firstName)
                .lastName(lastName)
                .email(email)
                .password(passwordEncoder.encode(tempPassword))
                .role(role)
                .passwordChangeRequired(true)
                .build();

        userRepository.save(user);

        switch (role) {
            case STUDENT -> {
                Student student = new Student();
                student.setUser(user);
                if (classId != null) {
                    SchoolClass schoolClass = schoolClassRepository.findById(classId).orElse(null);
                    student.setSchoolClass(schoolClass);
                }
                studentRepository.save(student);
            }
            case TEACHER -> {
                Teacher teacher = new Teacher();
                teacher.setUser(user);
                if (subjectIds != null && !subjectIds.isEmpty()) {
                    teacher.setSubjects(new HashSet<>(subjectRepository.findAllById(subjectIds)));
                }
                teacherRepository.save(teacher);

                if (supervisedClassId != null) {
                    SchoolClass schoolClass = schoolClassRepository.findById(supervisedClassId).orElse(null);
                    if (schoolClass != null) {
                        schoolClass.setSupervisor(teacher);
                        schoolClassRepository.save(schoolClass);
                    }
                }
            }
            case PARENT -> {
                Parent parent = new Parent();
                parent.setUser(user);
                if (childIds != null && !childIds.isEmpty()) {
                    parent.setChildren(new HashSet<>(studentRepository.findAllById(childIds)));
                }
                parentRepository.save(parent);
            }
            case ADMIN -> {}
        }

        return user;
    }

    // --- UPDATE ---
    @Transactional
    public User updateUser(Long id, String newFirstName, String newLastName, String newEmail, User.Role newRole,
                           Long classId,
                           Set<Long> subjectIds,
                           Long supervisedClassId,
                           Set<Long> childIds) {

        User user = getUserById(id);

        if (!user.getEmail().equals(newEmail) && userRepository.findByEmail(newEmail).isPresent()) {
            throw new RuntimeException("Email jest już zajęty");
        }

        if (user.getRole() != newRole) {
            throw new RuntimeException("Zmiana roli jest zablokowana.");
        }

        user.setFirstName(newFirstName);
        user.setLastName(newLastName);
        user.setEmail(newEmail);
        userRepository.save(user);

        switch (user.getRole()) {
            case STUDENT -> {
                Student student = studentRepository.findByUserId(id).orElseThrow();
                if (classId != null) {
                    student.setSchoolClass(schoolClassRepository.findById(classId).orElse(null));
                } else {
                    student.setSchoolClass(null);
                }
                studentRepository.save(student);
            }
            case TEACHER -> {
                Teacher teacher = teacherRepository.findByUserId(id).orElseThrow();

                if (subjectIds != null) {
                    teacher.setSubjects(new HashSet<>(subjectRepository.findAllById(subjectIds)));
                } else {
                    teacher.getSubjects().clear();
                }
                teacherRepository.save(teacher);

                if (teacher.getSupervisedClass() != null && !teacher.getSupervisedClass().getId().equals(supervisedClassId)) {
                    SchoolClass oldClass = teacher.getSupervisedClass();
                    oldClass.setSupervisor(null);
                    schoolClassRepository.save(oldClass);
                }
                if (supervisedClassId != null) {
                    SchoolClass newClass = schoolClassRepository.findById(supervisedClassId).orElse(null);
                    if (newClass != null) {
                        newClass.setSupervisor(teacher);
                        schoolClassRepository.save(newClass);
                    }
                }
            }
            case PARENT -> {
                Parent parent = parentRepository.findByUserId(id).orElseThrow();
                if (childIds != null) {
                    parent.setChildren(new HashSet<>(studentRepository.findAllById(childIds)));
                } else {
                    parent.getChildren().clear();
                }
                parentRepository.save(parent);
            }
        }

        return user;
    }

    // --- READ ---
    public List<User> getAllUsers() { return userRepository.findAll(); }
    public User getUserById(Long id) { return userRepository.findById(id).orElseThrow(() -> new RuntimeException("Brak usera")); }

    public void adminResetPassword(Long id, String tempPassword) {
        User user = getUserById(id);
        user.setPassword(passwordEncoder.encode(tempPassword));
        user.setPasswordChangeRequired(true);
        userRepository.save(user);
    }

    public void changePassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email).orElseThrow();
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordChangeRequired(false);
        userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        switch (user.getRole()) {
            case STUDENT -> studentRepository.findByUserId(userId).ifPresent(studentRepository::delete);
            case TEACHER -> teacherRepository.findByUserId(userId).ifPresent(teacherRepository::delete);
            case PARENT -> parentRepository.findByUserId(userId).ifPresent(parentRepository::delete);
            case ADMIN -> userRepository.delete(user);
        }
    }

    // --- NAPRAWIONE METODY DO POBIERANIA PROFILI ---
    // Dodajemy @Transactional, aby sesja bazy była otwarta.
    // Wywołujemy .size(), aby wymusić pobranie danych z tabel połączonych.

    @Transactional(readOnly = true)
    public Student getStudentProfile(Long userId) {
        return studentRepository.findByUserId(userId).orElse(null);
    }

    @Transactional(readOnly = true)
    public Teacher getTeacherProfile(Long userId) {
        Teacher teacher = teacherRepository.findByUserId(userId).orElse(null);
        if (teacher != null) {
            // Wymuszamy pobranie przedmiotów z bazy (rozwiązuje LazyInitializationException)
            teacher.getSubjects().size();
        }
        return teacher;
    }

    @Transactional(readOnly = true)
    public Parent getParentProfile(Long userId) {
        Parent parent = parentRepository.findByUserId(userId).orElse(null);
        if (parent != null) {
            // Wymuszamy pobranie dzieci z bazy (rozwiązuje LazyInitializationException)
            parent.getChildren().size();
        }
        return parent;
    }
}