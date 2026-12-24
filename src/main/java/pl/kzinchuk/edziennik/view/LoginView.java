package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.notification.Notification;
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

    private final LoginForm form = new LoginForm();

    public LoginView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        addClassName("login");

        LoginI18n.Form labels = new LoginI18n.Form();
        labels.setTitle("Zaloguj się");
        labels.setUsername("Email");
        labels.setPassword("Hasło");
        labels.setSubmit("Zaloguj");
        labels.setForgotPassword("Nie pamiętam hasła");
        LoginI18n.ErrorMessage error = new LoginI18n.ErrorMessage();
        error.setTitle("Niepoprawne dane");
        error.setMessage("Sprawdź email i hasło.");
        error.setUsername("Wpisz email");
        error.setPassword("Wpisz hasło");
        LoginI18n texts = new LoginI18n();
        texts.setForm(labels);
        texts.setErrorMessage(error);
        form.setI18n(texts);
        form.setAction("login");
        form.addForgotPasswordListener(e ->
                Notification.show("Nowe hasło ustawia administrator szkoły.", 5000, Notification.Position.MIDDLE));
        add(new H1("E-Dziennik"), form);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        form.setError(event.getLocation().getQueryParameters().getParameters().containsKey("error"));
    }
}
