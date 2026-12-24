package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.security.LoggedUser;
import pl.kzinchuk.edziennik.security.Passwords;
import pl.kzinchuk.edziennik.service.ProfileService;

@Route("change-password")
@PageTitle("Zmiana hasła | E-Dziennik")
@PermitAll
public class ChangePasswordView extends VerticalLayout {

    public ChangePasswordView(ProfileService profile, AuthenticationContext authentication) {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        boolean required = LoggedUser.require().mustChangePassword();
        PasswordField current = new PasswordField(required ? "Hasło tymczasowe" : "Obecne hasło");
        PasswordField first = new PasswordField("Nowe hasło");
        first.setHelperText("Co najmniej " + Passwords.MIN_LENGTH + " znaków");
        PasswordField second = new PasswordField("Powtórz nowe hasło");
        Button save = Ui.primary("Zapisz i zaloguj się ponownie", () -> {
            if (!first.getValue().equals(second.getValue())) {
                Ui.error("Nowe hasła są różne");
            } else if (Ui.run("Hasło zmienione",
                    () -> profile.changePassword(current.getValue(), first.getValue()))) {
                // A new login gives the session the rights that a temporary password did not have.
                authentication.logout();
            }
        });
        add(new H2(required ? "Ustaw własne hasło" : "Zmiana hasła"), current, first, second, save);
        if (!required) {
            add(new RouterLink("Wróć", HomeView.class));
        }
    }
}
