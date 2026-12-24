package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.HomeworkInfo;
import pl.kzinchuk.edziennik.dto.HomeworkRequest;
import pl.kzinchuk.edziennik.model.Homework;
import pl.kzinchuk.edziennik.repository.HomeworkRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.SubjectRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HomeworkService {

    private final HomeworkRepository homework;
    private final SchoolClassRepository classes;
    private final SubjectRepository subjects;
    private final TeacherRepository teachers;

    @PreAuthorize("@access.readClass(#classId)")
    public List<HomeworkInfo> ofClass(Long classId) {
        return homework.findBySchoolClassIdOrderByDeadline(classId).stream().map(HomeworkInfo::of).toList();
    }

    @Transactional
    @PreAuthorize("@access.teaches(#request.classId(), #request.subjectId())")
    public HomeworkInfo add(@Valid HomeworkRequest request) {
        Homework entry = Homework.builder()
                .createdAt(LocalDateTime.now())
                .teacher(teachers.findByUserId(LoggedUser.require().id()).orElseThrow())
                .build();
        fill(entry, request);
        return HomeworkInfo.of(homework.save(entry));
    }

    /** The second rule stops a teacher from moving homework to somebody else's class. */
    @Transactional
    @PreAuthorize("@access.editHomework(#homeworkId) and @access.teaches(#request.classId(), #request.subjectId())")
    public HomeworkInfo update(Long homeworkId, @Valid HomeworkRequest request) {
        Homework entry = homework.findById(homeworkId).orElseThrow();
        fill(entry, request);
        entry.setEditedAt(LocalDateTime.now());
        return HomeworkInfo.of(entry);
    }

    @Transactional
    @PreAuthorize("@access.editHomework(#homeworkId)")
    public void delete(Long homeworkId) {
        homework.deleteById(homeworkId);
    }

    private void fill(Homework entry, HomeworkRequest request) {
        entry.setDescription(request.description());
        entry.setDeadline(request.deadline());
        entry.setSchoolClass(classes.getReferenceById(request.classId()));
        entry.setSubject(subjects.getReferenceById(request.subjectId()));
    }
}
