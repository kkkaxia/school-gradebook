package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.security.LoggedUser;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Start | E-Dziennik")
@PermitAll
public class HomeView extends VerticalLayout {

    public HomeView() {
        LoggedUser user = LoggedUser.require();
        add(new H2("Dzień dobry, " + user.fullName()),
                Ui.badge(user.role().getLabel(), "role"),
                new Paragraph(switch (user.role()) {
                    case ADMIN -> "Tutaj zakładasz konta, klasy i przedmioty oraz układasz plan zajęć.";
                    case TEACHER -> "W dzienniku są Twoje klasy i przedmioty z planu zajęć.";
                    case STUDENT -> "W zakładce Moje dane są oceny, frekwencja, zadania i uwagi.";
                    case PARENT -> "W zakładce Moje dzieci są oceny, frekwencja, zadania i uwagi każdego dziecka.";
                }));
    }
}
