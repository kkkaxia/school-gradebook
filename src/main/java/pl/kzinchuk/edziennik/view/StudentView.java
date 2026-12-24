package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.service.ProfileService;

@Route(value = "student/dashboard", layout = MainLayout.class)
@PageTitle("Moje dane | E-Dziennik")
@RolesAllowed("STUDENT")
public class StudentView extends VerticalLayout {

    public StudentView(ProfileService profile, StudentPanel panel) {
        StudentInfo student = profile.student();
        add(new H3(student.fullName() + (student.className() == null ? "" : ", klasa " + student.className())),
                panel.of(student));
    }
}
