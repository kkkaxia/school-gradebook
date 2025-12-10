package pl.kzinchuk.edziennik.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature; // Import do ładnego formatowania
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.kzinchuk.edziennik.dto.SchoolDataDto;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.repository.*;

import java.io.InputStream;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DataImportExportService {

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final ParentRepository parentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final LessonRepository lessonRepository;
    private final PasswordEncoder passwordEncoder;

    // --- IMPORT (Kod bez zmian - zostaw go tak jak był) ---
    @Transactional
    public void importData(InputStream inputStream) throws Exception {
        // ... (Twoja obecna logika importu) ...
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        SchoolDataDto data = mapper.readValue(inputStream, SchoolDataDto.class);

        // Mapy do tłumaczenia ID z pliku na ID z bazy
        Map<Long, Subject> subjectMap = new HashMap<>();
        Map<Long, User> userMap = new HashMap<>();
        Map<Long, Teacher> teacherMap = new HashMap<>();
        Map<String, SchoolClass> classMap = new HashMap<>();
        Map<Long, Student> studentMap = new HashMap<>();

        // 1. PRZEDMIOTY
        if (data.getSubjects() != null) {
            for (SchoolDataDto.SubjectDto dto : data.getSubjects()) {
                // Sprawdzamy czy przedmiot o takiej nazwie już istnieje, żeby nie dublować
                // (W prostym imporcie zakładamy czystą bazę lub nadpisujemy, tu prosta wersja)
                Subject subject = new Subject();
                subject.setName(dto.getName());
                subject = subjectRepository.save(subject);
                subjectMap.put(dto.getTempId(), subject);
            }
        }

        // 2. UŻYTKOWNICY
        if (data.getUsers() != null) {
            for (SchoolDataDto.UserDto dto : data.getUsers()) {
                if (userRepository.findByEmail(dto.getEmail()).isPresent()) continue;

                User user = User.builder()
                        .firstName(dto.getFirstName())
                        .lastName(dto.getLastName())
                        .email(dto.getEmail())
                        .password(passwordEncoder.encode(dto.getPassword())) // Hasło z pliku
                        .role(dto.getRole())
                        .passwordChangeRequired(true)
                        .build();
                user = userRepository.save(user);
                userMap.put(dto.getTempId(), user);
            }
        }

        // 3. NAUCZYCIELE
        if (data.getTeachers() != null) {
            for (SchoolDataDto.TeacherDto dto : data.getTeachers()) {
                User user = userMap.get(dto.getUserTempId());
                if (user == null) continue;

                Teacher teacher = new Teacher();
                teacher.setUser(user);

                Set<Subject> subjects = new HashSet<>();
                if (dto.getSubjectTempIds() != null) {
                    for (Long subId : dto.getSubjectTempIds()) {
                        if (subjectMap.containsKey(subId)) {
                            subjects.add(subjectMap.get(subId));
                        }
                    }
                }
                teacher.setSubjects(subjects);
                teacher = teacherRepository.save(teacher);
                teacherMap.put(dto.getUserTempId(), teacher);
            }
        }

        // 4. KLASY
        if (data.getClasses() != null) {
            for (SchoolDataDto.ClassDto dto : data.getClasses()) {
                SchoolClass schoolClass = new SchoolClass();
                schoolClass.setName(dto.getName());

                if (dto.getSupervisorUserTempId() != null) {
                    // Szukamy nauczyciela, którego UserTempId pasuje
                    // (W mapie trzymamy nauczyciela pod kluczem userTempId z jsona)
                    // Musimy znaleźć ID usera w jsonie, który odpowiada ID nauczyciela?
                    // W JSONIE: supervisorUserTempId to ID USERA.
                    // W MAPIE: teacherMap kluczem jest ID USERA.
                    Teacher supervisor = teacherMap.get(dto.getSupervisorUserTempId());
                    schoolClass.setSupervisor(supervisor);
                }
                schoolClass = schoolClassRepository.save(schoolClass);
                classMap.put(dto.getName(), schoolClass);
            }
        }

        // 5. UCZNIOWIE
        if (data.getStudents() != null) {
            for (SchoolDataDto.StudentDto dto : data.getStudents()) {
                User user = userMap.get(dto.getUserTempId());
                if (user == null) continue;

                Student student = new Student();
                student.setUser(user);

                if (dto.getClassName() != null) {
                    student.setSchoolClass(classMap.get(dto.getClassName()));
                }
                student = studentRepository.save(student);
                studentMap.put(dto.getUserTempId(), student);
            }
        }

        // 6. RODZICE
        if (data.getParents() != null) {
            for (SchoolDataDto.ParentDto dto : data.getParents()) {
                User user = userMap.get(dto.getUserTempId());
                if (user == null) continue;

                Parent parent = new Parent();
                parent.setUser(user);

                Set<Student> children = new HashSet<>();
                if (dto.getChildrenUserTempIds() != null) {
                    for (Long childTempId : dto.getChildrenUserTempIds()) {
                        if (studentMap.containsKey(childTempId)) {
                            children.add(studentMap.get(childTempId));
                        }
                    }
                }
                parent.setChildren(children);
                parentRepository.save(parent);
            }
        }

        // 7. LEKCJE
        if (data.getLessons() != null) {
            for (SchoolDataDto.LessonDto dto : data.getLessons()) {
                SchoolClass schoolClass = classMap.get(dto.getClassName());
                Subject subject = subjectMap.get(dto.getSubjectTempId());
                // Nauczyciela szukamy po tempID usera
                Teacher teacher = teacherMap.get(dto.getTeacherUserTempId());

                if (schoolClass != null && teacher != null) {
                    Lesson lesson = Lesson.builder()
                            .dayOfWeek(DayOfWeek.valueOf(dto.getDayOfWeek()))
                            .startTime(LocalTime.parse(dto.getStartTime()))
                            .endTime(LocalTime.parse(dto.getEndTime()))
                            .classroom(dto.getClassroom())
                            .schoolClass(schoolClass)
                            .subject(subject)
                            .teacher(teacher)
                            .build();
                    lessonRepository.save(lesson);
                }
            }
        }
    }

    // --- EKSPORT (UZUPEŁNIONE) ---
    @Transactional(readOnly = true)
    public String exportData() throws Exception {
        SchoolDataDto dto = new SchoolDataDto();

        // Metadata
        SchoolDataDto.MetadataDto meta = new SchoolDataDto.MetadataDto();
        meta.setVersion("1.0");
        meta.setExportDate(LocalDate.now().toString());
        meta.setDescription("Eksport z systemu E-Dziennik");
        dto.setMetadata(meta);

        // 1. Subjects
        List<Subject> subjects = subjectRepository.findAll();
        dto.setSubjects(subjects.stream().map(s -> {
            SchoolDataDto.SubjectDto d = new SchoolDataDto.SubjectDto();
            d.setTempId(s.getId()); // Używamy ID z bazy jako tempID
            d.setName(s.getName());
            return d;
        }).collect(Collectors.toList()));

        // 2. Users (Wszyscy)
        List<User> users = userRepository.findAll();
        dto.setUsers(users.stream().map(u -> {
            SchoolDataDto.UserDto d = new SchoolDataDto.UserDto();
            d.setTempId(u.getId());
            d.setFirstName(u.getFirstName());
            d.setLastName(u.getLastName());
            d.setEmail(u.getEmail());
            d.setRole(u.getRole());
            d.setPassword("EXPORTED_HASH"); // Nie eksportujemy prawdziwych haseł dla bezpieczeństwa
            return d;
        }).collect(Collectors.toList()));

        // 3. Teachers
        List<Teacher> teachers = teacherRepository.findAll();
        dto.setTeachers(teachers.stream().map(t -> {
            SchoolDataDto.TeacherDto d = new SchoolDataDto.TeacherDto();
            d.setUserTempId(t.getUser().getId());
            d.setSubjectTempIds(t.getSubjects().stream().map(Subject::getId).collect(Collectors.toList()));
            return d;
        }).collect(Collectors.toList()));

        // 4. Classes
        List<SchoolClass> classes = schoolClassRepository.findAll();
        dto.setClasses(classes.stream().map(c -> {
            SchoolDataDto.ClassDto d = new SchoolDataDto.ClassDto();
            d.setName(c.getName());
            if (c.getSupervisor() != null) {
                d.setSupervisorUserTempId(c.getSupervisor().getUser().getId());
            }
            return d;
        }).collect(Collectors.toList()));

        // 5. Students
        List<Student> students = studentRepository.findAll();
        dto.setStudents(students.stream().map(s -> {
            SchoolDataDto.StudentDto d = new SchoolDataDto.StudentDto();
            d.setUserTempId(s.getUser().getId());
            if (s.getSchoolClass() != null) {
                d.setClassName(s.getSchoolClass().getName());
            }
            return d;
        }).collect(Collectors.toList()));

        // 6. Parents
        List<Parent> parents = parentRepository.findAll();
        dto.setParents(parents.stream().map(p -> {
            SchoolDataDto.ParentDto d = new SchoolDataDto.ParentDto();
            d.setUserTempId(p.getUser().getId());
            d.setChildrenUserTempIds(p.getChildren().stream()
                    .map(child -> child.getUser().getId())
                    .collect(Collectors.toList()));
            return d;
        }).collect(Collectors.toList()));

        // 7. Lessons
        List<Lesson> lessons = lessonRepository.findAll();
        dto.setLessons(lessons.stream().map(l -> {
            SchoolDataDto.LessonDto d = new SchoolDataDto.LessonDto();
            d.setClassName(l.getSchoolClass().getName());
            d.setDayOfWeek(l.getDayOfWeek().name());
            d.setStartTime(l.getStartTime().toString());
            d.setEndTime(l.getEndTime().toString());
            d.setClassroom(l.getClassroom());
            if (l.getSubject() != null) d.setSubjectTempId(l.getSubject().getId());
            if (l.getTeacher() != null) d.setTeacherUserTempId(l.getTeacher().getUser().getId());
            return d;
        }).collect(Collectors.toList()));

        // Generowanie JSON
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.enable(SerializationFeature.INDENT_OUTPUT); // Ładne formatowanie
        return mapper.writeValueAsString(dto);
    }
}