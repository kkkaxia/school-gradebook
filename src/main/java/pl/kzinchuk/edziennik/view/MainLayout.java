package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.spring.security.AuthenticationContext;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.security.LoggedUser;

/** The bar at the top and the menu of the logged-in role. */
@PermitAll
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    public MainLayout(AuthenticationContext authentication) {
        H1 title = new H1("E-Dziennik");
        title.addClassName("app-title");
        Span name = new Span(LoggedUser.current().map(LoggedUser::fullName).orElse(""));
        name.addClassName("user-name");
        HorizontalLayout bar = new HorizontalLayout(new DrawerToggle(), title, name,
                new Button("Wyloguj", VaadinIcon.SIGN_OUT.create(), e -> authentication.logout()));
        bar.addClassName("bar");
        bar.setWidthFull();
        bar.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        bar.expand(title);
        addToNavbar(bar);
        addToDrawer(new Scroller(menu()));
    }

    private static SideNav menu() {
        SideNav menu = new SideNav();
        menu.addItem(new SideNavItem("Start", HomeView.class, VaadinIcon.HOME.create()),
                new SideNavItem("Plan zajęć", TimetableView.class, VaadinIcon.CALENDAR.create()));
        LoggedUser.current().map(LoggedUser::role).ifPresent(role -> {
            switch (role) {
                case ADMIN -> menu.addItem(
                        new SideNavItem("Użytkownicy", AdminAccountView.class, VaadinIcon.USERS.create()),
                        new SideNavItem("Klasy", AdminClassView.class, VaadinIcon.ACADEMY_CAP.create()),
                        new SideNavItem("Przedmioty", AdminSubjectView.class, VaadinIcon.BOOK.create()),
                        new SideNavItem("Import i eksport", AdminDataView.class, VaadinIcon.DATABASE.create()));
                case TEACHER -> menu.addItem(
                        new SideNavItem("Dziennik", JournalView.class, VaadinIcon.EDIT.create()),
                        new SideNavItem("Moja klasa", SupervisorView.class, VaadinIcon.GROUP.create()));
                case STUDENT -> menu.addItem(
                        new SideNavItem("Moje dane", StudentView.class, VaadinIcon.USER.create()));
                case PARENT -> menu.addItem(
                        new SideNavItem("Moje dzieci", ParentView.class, VaadinIcon.FAMILY.create()));
            }
        });
        menu.addItem(new SideNavItem("Zmień hasło", ChangePasswordView.class, VaadinIcon.KEY.create()));
        return menu;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (LoggedUser.current().filter(LoggedUser::mustChangePassword).isPresent()) {
            event.forwardTo(ChangePasswordView.class);
        }
    }
}
