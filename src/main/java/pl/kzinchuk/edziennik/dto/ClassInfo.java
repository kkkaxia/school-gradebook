package pl.kzinchuk.edziennik.dto;

import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Teacher;

public record ClassInfo(Long id, String name, Long supervisorId, String supervisorName) {

    public static ClassInfo of(SchoolClass schoolClass) {
        Teacher supervisor = schoolClass.getSupervisor();
        return new ClassInfo(schoolClass.getId(), schoolClass.getName(),
                supervisor == null ? null : supervisor.getId(),
                supervisor == null ? null : TeacherInfo.nameOf(supervisor));
    }
}
