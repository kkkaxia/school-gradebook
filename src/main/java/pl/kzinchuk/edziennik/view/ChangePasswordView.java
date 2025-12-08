package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.UserService;

@Route("change-password")
@PageTitle("Zmiana hasła")
@PermitAll
public class ChangePasswordView extends VerticalLayout {

    public ChangePasswordView(UserService userService, SecurityService securityService) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        User currentUser = securityService.getAuthenticatedUser().orElseThrow();

        H2 title = new H2("Witaj " + currentUser.getUsername() + "! Musisz zmienić hasło.");
        PasswordField pass1 = new PasswordField("Nowe hasło");
        PasswordField pass2 = new PasswordField("Powtórz hasło");
        Button save = new Button("Zapisz i wejdź");

        save.addClickListener(e -> {
            String p1 = pass1.getValue();
            String p2 = pass2.getValue();

            if (p1.isEmpty() || !p1.equals(p2)) {
                Notification.show("Hasła muszą być identyczne i niepuste", 3000, Notification.Position.MIDDLE);
            } else {
                // Zmiana hasła w bazie
                userService.changePassword(currentUser.getUsername(), p1);
                Notification.show("Hasło zmienione!");
                // Przekierowanie na stronę główną
                getUI().ifPresent(ui -> ui.navigate(""));
            }
        });

        add(title, pass1, pass2, save);
    }
}