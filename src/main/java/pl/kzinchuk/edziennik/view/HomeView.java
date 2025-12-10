package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.security.SecurityService;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Start | E-Dziennik")
@PermitAll
public class HomeView extends VerticalLayout {

    public HomeView(SecurityService securityService) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Pobieramy zalogowanego użytkownika
        User user = securityService.getAuthenticatedUser().orElse(null);

        if (user != null) {
            // Ikona (duża)
            var icon = VaadinIcon.ACADEMY_CAP.create();
            icon.setSize("100px");
            icon.setColor("#2c3e50");

            // Powitanie
            H1 welcome = new H1("Witaj, " + user.getFirstName() + " " + user.getLastName() + "!");
            welcome.getStyle().set("margin-bottom", "0");

            // Rola
            Span roleBadge = new Span("Rola: " + translateRole(user.getRole()));
            roleBadge.getElement().getThemeList().add("badge success pill");
            roleBadge.getStyle().set("font-size", "1.2em");

            // Instrukcja
            Paragraph info = new Paragraph("Wybierz odpowiednią zakładkę z menu po lewej stronie, aby rozpocząć pracę.");
            info.getStyle().set("color", "#666");

            add(icon, welcome, roleBadge, info);
        } else {
            add(new H2("Witaj w systemie E-Dziennik"));
        }
    }

    private String translateRole(User.Role role) {
        return switch (role) {
            case ADMIN -> "Administrator";
            case TEACHER -> "Nauczyciel";
            case STUDENT -> "Uczeń";
            case PARENT -> "Rodzic";
        };
    }
}