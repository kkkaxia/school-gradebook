package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.GradeChange;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.model.Grade;
import pl.kzinchuk.edziennik.repository.GradeRepository;
import pl.kzinchuk.edziennik.repository.LessonRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.security.Access;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GradeService {

    private final GradeRepository grades;
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;
    private final LessonRepository lessons;
    private final Access access;

    @PreAuthorize("hasRole('ADMIN')")
    public List<GradeInfo> all() {
        return infos(grades.findAll());
    }

    /** Grades of a pupil. A teacher who does not supervise the class sees only the subjects taught to it. */
    @PreAuthorize("@access.readStudent(#studentId)")
    public List<GradeInfo> ofStudent(Long studentId) {
        List<Grade> found = grades.findByStudentIdOrderByCreatedAt(studentId);
        if (access.readWholeStudent(studentId)) {
            return infos(found);
        }
        Long classId = students.findClassId(studentId).orElseThrow();
        Set<Long> taught = lessons.findByTeacherUserId(LoggedUser.require().id()).stream()
                .filter(l -> l.getSubject() != null && l.getSchoolClass().getId().equals(classId))
                .map(l -> l.getSubject().getId()).collect(Collectors.toSet());
        return infos(found.stream().filter(g -> taught.contains(g.getSubject().getId())).toList());
    }

    @PreAuthorize("@access.teaches(#classId, #subjectId)")
    public List<GradeInfo> ofClass(Long classId, Long subjectId) {
        return infos(grades.findByStudentSchoolClassIdAndSubjectIdOrderByCreatedAt(classId, subjectId));
    }

    @Transactional
    @PreAuthorize("@access.teachesStudent(#request.studentId(), #request.subjectId())")
    public GradeInfo add(@Valid GradeRequest request) {
        return GradeInfo.of(grades.save(Grade.builder()
                .value(request.value())
                .weight(request.weight())
                .comment(request.comment())
                .createdAt(LocalDateTime.now())
                .student(students.getReferenceById(request.studentId()))
                .subject(subjects.getReferenceById(request.subjectId()))
                .teacher(teachers.findByUserId(LoggedUser.require().id()).orElseThrow())
                .build()));
    }

    @Transactional
    @PreAuthorize("@access.editGrade(#gradeId)")
    public GradeInfo update(Long gradeId, @Valid GradeChange change) {
        Grade grade = grades.findById(gradeId).orElseThrow();
        grade.setValue(change.value());
        grade.setWeight(change.weight());
        grade.setComment(change.comment());
        grade.setEditedAt(LocalDateTime.now());
        return GradeInfo.of(grade);
    }

    @Transactional
    @PreAuthorize("@access.editGrade(#gradeId)")
    public void delete(Long gradeId) {
        grades.deleteById(gradeId);
    }

    private static List<GradeInfo> infos(List<Grade> grades) {
        return grades.stream().map(GradeInfo::of).toList();
    }
}
