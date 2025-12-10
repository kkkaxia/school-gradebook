package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.*;

@Route(value = "student/dashboard", layout = MainLayout.class)
@PageTitle("Panel Ucznia")
@RolesAllowed("STUDENT")
// ... importy ...
public class StudentView extends VerticalLayout {

    private final StudentService studentService; // Dodaj pole

    public StudentView(SecurityService securityService,
                       UserService userService,
                       LessonService lessonService,
                       GradeService gradeService,
                       AttendanceService attendanceService,
                       HomeworkService homeworkService,
                       NoteService noteService,
                       StudentService studentService) { // Wstrzyknij tutaj

        this.studentService = studentService; // Przypisz
        setSizeFull();

        var user = securityService.getAuthenticatedUser().orElseThrow();
        Student student = userService.getStudentProfile(user.getId());

        if (student == null) {
            add("Błąd profilu ucznia.");
            return;
        }

        // Przekazujemy studentService do konstruktora Dashboardu
        add(new StudentDashboard(student, lessonService, gradeService, attendanceService, homeworkService, noteService, studentService));
    }
}