package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.model.Parent;
import pl.kzinchuk.edziennik.model.Student;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.*;

@Route(value = "parent/dashboard", layout = MainLayout.class)
@PageTitle("Panel Rodzica")
@RolesAllowed("PARENT")
public class ParentView extends VerticalLayout {

    private final LessonService lessonService;
    private final GradeService gradeService;
    private final AttendanceService attendanceService;
    private final HomeworkService homeworkService;
    private final NoteService noteService;
    private final StudentService studentService; // Dodane pole

    private final VerticalLayout dashboardContainer = new VerticalLayout();

    public ParentView(SecurityService securityService,
                      UserService userService,
                      LessonService lessonService,
                      GradeService gradeService,
                      AttendanceService attendanceService,
                      HomeworkService homeworkService,
                      NoteService noteService,
                      StudentService studentService) { // Dodany parametr
        this.lessonService = lessonService;
        this.gradeService = gradeService;
        this.attendanceService = attendanceService;
        this.homeworkService = homeworkService;
        this.noteService = noteService;
        this.studentService = studentService;

        setSizeFull();

        var user = securityService.getAuthenticatedUser().orElseThrow();
        Parent parent = userService.getParentProfile(user.getId());

        if (parent == null || parent.getChildren().isEmpty()) {
            add(new H3("Brak przypisanych dzieci."));
            return;
        }

        ComboBox<Student> childSelect = new ComboBox<>("Wybierz dziecko");
        childSelect.setItems(parent.getChildren());
        childSelect.setItemLabelGenerator(s -> s.getUser().getFirstName() + " " + s.getUser().getLastName());
        childSelect.setWidth("300px");

        childSelect.addValueChangeListener(e -> {
            dashboardContainer.removeAll();
            if (e.getValue() != null) {
                // Przekazujemy studentService
                dashboardContainer.add(new StudentDashboard(e.getValue(),
                        lessonService, gradeService, attendanceService, homeworkService, noteService, studentService));
            }
        });

        childSelect.setValue(parent.getChildren().iterator().next());

        add(childSelect, dashboardContainer);
        dashboardContainer.setSizeFull();
        dashboardContainer.setPadding(false);
    }
}