package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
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

        // --- KONFIGURACJA NAPISÓW (Tłumaczenie + Zmiana Username na Email) ---
        LoginI18n i18n = LoginI18n.createDefault();

        LoginI18n.Form form = i18n.getForm();
        form.setTitle("Zaloguj się"); // Nagłówek formularza
        form.setUsername("Email");    // <--- TU ZMIENIAMY ETYKIETĘ NA EMAIL
        form.setPassword("Hasło");
        form.setSubmit("Zaloguj");    // Przycisk
        form.setForgotPassword("Zapomniałem hasła");

        LoginI18n.ErrorMessage errorMessage = i18n.getErrorMessage();
        errorMessage.setTitle("Niepoprawne dane");
        errorMessage.setMessage("Sprawdź czy wpisałeś poprawny email i hasło.");
        i18n.setErrorMessage(errorMessage);

        i18n.setForm(form);

        // Przypisujemy naszą konfigurację do komponentu
        login.setI18n(i18n);

        // Ustawiamy akcję logowania (musi pasować do Spring Security)
        login.setAction("login");

        add(new H1("E-Dziennik"), login);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        // Obsługa błędu logowania (parametr ?error w URL)
        if(beforeEnterEvent.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}