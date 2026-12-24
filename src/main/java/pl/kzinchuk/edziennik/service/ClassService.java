package pl.kzinchuk.edziennik.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.repository.SchoolClassRepository;
import pl.kzinchuk.edziennik.repository.TeacherRepository;
import pl.kzinchuk.edziennik.security.LoggedUser;

import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClassService {

    private final SchoolClassRepository classes;
    private final TeacherRepository teachers;

    /** An administrator sees all classes, a teacher the ones that he or she teaches or supervises. */
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public List<ClassInfo> visible() {
        LoggedUser user = LoggedUser.require();
        List<SchoolClass> found = user.role() == Role.ADMIN
                ? classes.findAllByOrderByName() : classes.findByTeacher(user.id());
        return found.stream().map(ClassInfo::of).toList();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClassInfo add(@Valid ClassRequest request) {
        return save(new SchoolClass(), request);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public ClassInfo update(Long classId, @Valid ClassRequest request) {
        return save(find(classId), request);
    }

    /** Lessons and homework of the class disappear with it. Pupils stay, without a class. */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long classId) {
        classes.delete(find(classId));
    }

    private ClassInfo save(SchoolClass schoolClass, ClassRequest request) {
        String name = request.name().strip();
        classes.findByName(name).filter(other -> !other.getId().equals(schoolClass.getId())).ifPresent(other -> {
            throw Problem.conflict("Klasa " + name + " już istnieje");
        });
        Teacher supervisor = null;
        if (request.supervisorId() != null) {
            supervisor = teachers.findById(request.supervisorId())
                    .orElseThrow(() -> Problem.notFound("nauczyciel"));
            classes.findBySupervisorId(request.supervisorId())
                    .filter(other -> !other.getId().equals(schoolClass.getId())).ifPresent(other -> {
                        throw Problem.conflict("Ten nauczyciel jest już wychowawcą klasy " + other.getName());
                    });
        }
        schoolClass.setName(name);
        schoolClass.setSupervisor(supervisor);
        return ClassInfo.of(classes.save(schoolClass));
    }

    private SchoolClass find(Long classId) {
        return classes.findById(classId).orElseThrow(() -> Problem.notFound("klasa"));
    }
}
