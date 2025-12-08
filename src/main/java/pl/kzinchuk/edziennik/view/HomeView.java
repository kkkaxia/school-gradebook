package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "", layout = MainLayout.class) // Pusta ścieżka = Strona główna
@PermitAll
public class HomeView extends VerticalLayout {

    public HomeView() {
        add(new H2("Witaj w E-Dzienniku!"));
        add("Wybierz opcję z menu (menu jeszcze budujemy).");
    }
}