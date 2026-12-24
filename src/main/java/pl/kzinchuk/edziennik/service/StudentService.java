package pl.kzinchuk.edziennik.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.repository.ParentRepository;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.StudentRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.util.Collection;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository students;
    private final ParentRepository parents;
    private final SchoolClassRepository classes;

    /** An administrator sees all pupils, a teacher those from the classes that he or she teaches or supervises. */
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<StudentInfo> visible() {
        LoggedUser user = LoggedUser.require();
        List<Student> found = user.role() == Role.ADMIN ? students.findAll() : students.findBySchoolClassIdIn(
                classes.findByTeacher(user.id()).stream().map(SchoolClass::getId).toList());
        return infos(found);
    }

    @PreAuthorize("@access.listStudents(#classId)")
    public List<StudentInfo> ofClass(Long classId) {
        return infos(students.findBySchoolClassIdIn(List.of(classId)));
    }

    @PreAuthorize("hasRole('ADMIN') or @access.isParent(#parentId)")
    public List<StudentInfo> childrenOf(Long parentId) {
        return infos(parents.findById(parentId).orElseThrow(() -> Problem.notFound("rodzic")).getChildren());
    }

    static List<StudentInfo> infos(Collection<Student> found) {
        return found.stream().map(StudentInfo::of)
                .sorted(StudentInfo.BY_NAME).toList();
    }
}
