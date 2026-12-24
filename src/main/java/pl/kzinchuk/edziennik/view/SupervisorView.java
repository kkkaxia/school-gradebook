package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.service.ProfileService;
import pl.kzinchuk.edziennik.service.StudentService;

import java.util.List;

@Route(value = "teacher/class", layout = MainLayout.class)
@PageTitle("Moja klasa | E-Dziennik")
@RolesAllowed("TEACHER")
public class SupervisorView extends ChosenStudent {

    public SupervisorView(ProfileService profile, StudentService students, StudentPanel panel) {
        super("Uczeń", profile.supervisedClass().map(c -> students.ofClass(c.id())).orElse(List.of()),
                "Nie masz wychowawstwa albo w klasie nie ma uczniów.", panel);
    }
}
