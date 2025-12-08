package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pl.kzinchuk.edziennik.dto.CreateLessonRequest;
import pl.kzinchuk.edziennik.model.Lesson;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;

    public Lesson addLesson(CreateLessonRequest request) {
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));

        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));

        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        // (Tu w przyszłości można dodać walidację: czy nauczyciel nie ma w tym czasie innej lekcji?)

        Lesson lesson = Lesson.builder()
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .classroom(request.getClassroom())
                .schoolClass(schoolClass)
                .subject(subject)
                .teacher(teacher)
                .build();

        return lessonRepository.save(lesson);
    }

    public List<Lesson> getTimetableForClass(Long classId) {
        return lessonRepository.findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(classId);
    }

    public Lesson updateLesson(Long id, CreateLessonRequest request) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lekcja nie istnieje"));

        // Pobieramy obiekty dla nowych relacji
        SchoolClass schoolClass = schoolClassRepository.findById(request.getClassId())
                .orElseThrow(() -> new RuntimeException("Klasa nie istnieje"));
        Subject subject = subjectRepository.findById(request.getSubjectId())
                .orElseThrow(() -> new RuntimeException("Przedmiot nie istnieje"));
        Teacher teacher = teacherRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new RuntimeException("Nauczyciel nie istnieje"));

        // Ustawiamy pola czasu/miejsca
        lesson.setDayOfWeek(request.getDayOfWeek());
        lesson.setStartTime(request.getStartTime());
        lesson.setEndTime(request.getEndTime());
        lesson.setClassroom(request.getClassroom());

        // Ustawiamy nowe relacje (możliwa zmiana nauczyciela, przedmiotu lub sali)
        lesson.setSchoolClass(schoolClass);
        lesson.setSubject(subject);
        lesson.setTeacher(teacher);

        return lessonRepository.save(lesson);
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }
}