package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Logowanie | E-Dziennik")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // --- KONFIGURACJA NAPISÓW ---
        LoginI18n i18n = LoginI18n.createDefault();

        LoginI18n.Form form = i18n.getForm();
        form.setTitle("Zaloguj się");
        form.setUsername("Email");
        form.setPassword("Hasło");
        form.setSubmit("Zaloguj");
        form.setForgotPassword("Zapomniałem hasła");

        LoginI18n.ErrorMessage errorMessage = i18n.getErrorMessage();
        errorMessage.setTitle("Niepoprawne dane");
        errorMessage.setMessage("Sprawdź czy wpisałeś poprawny email i hasło.");
        i18n.setErrorMessage(errorMessage);

        i18n.setForm(form);
        login.setI18n(i18n);

        // --- AKCJE ---
        login.setAction("login"); // Spring Security obsłuży logowanie

        // Obsługa przycisku "Zapomniałem hasła"
        login.addForgotPasswordListener(e -> {
            Notification notification = Notification.show(
                    "W celu zresetowania hasła skontaktuj się z administratorem serwisu: admin@edziennik.pl",
                    5000,
                    Notification.Position.MIDDLE
            );
            notification.addThemeVariants(NotificationVariant.LUMO_PRIMARY);
        });

        add(new H1("E-Dziennik"), login);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if(beforeEnterEvent.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}