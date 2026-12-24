package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.dto.SubjectRequest;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.repository.AttendanceRepository;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.HomeworkRepository;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;

import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final LessonRepository lessons;
    private final GradeRepository grades;
    private final HomeworkRepository homework;
    private final AttendanceRepository attendance;

    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<SubjectInfo> all() {
        return subjects.findAll().stream().map(SubjectInfo::of).sorted(SubjectInfo.BY_NAME).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SubjectInfo add(@Valid SubjectRequest request) {
        return save(new Subject(), request);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public SubjectInfo update(Long subjectId, @Valid SubjectRequest request) {
        return save(find(subjectId), request);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long subjectId) {
        Subject subject = find(subjectId);
        if (teachers.existsBySubjectsId(subjectId) || lessons.existsBySubjectId(subjectId)
                || grades.existsBySubjectId(subjectId) || homework.existsBySubjectId(subjectId)
                || attendance.existsBySubjectId(subjectId)) {
            throw Problem.conflict("Przedmiot " + subject.getName()
                    + " jest używany przez nauczycieli, plan zajęć albo wpisy w dzienniku");
        }
        subjects.delete(subject);
    }

    private SubjectInfo save(Subject subject, SubjectRequest request) {
        String name = request.name().strip();
        subjects.findByName(name).filter(other -> !other.getId().equals(subject.getId())).ifPresent(other -> {
            throw Problem.conflict("Przedmiot " + name + " już istnieje");
        });
        subject.setName(name);
        return SubjectInfo.of(subjects.save(subject));
    }

    private Subject find(Long subjectId) {
        return subjects.findById(subjectId).orElseThrow(() -> Problem.notFound("przedmiot"));
    }
}
