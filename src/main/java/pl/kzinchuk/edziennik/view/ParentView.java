package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.service.ProfileService;

@Route(value = "parent/dashboard", layout = MainLayout.class)
@PageTitle("Moje dzieci | E-Dziennik")
@RolesAllowed("PARENT")
public class ParentView extends ChosenStudent {

    public ParentView(ProfileService profile, StudentPanel panel) {
        super("Dziecko", profile.children(), "Do konta nie przypisano dzieci.", panel);
    }
}
