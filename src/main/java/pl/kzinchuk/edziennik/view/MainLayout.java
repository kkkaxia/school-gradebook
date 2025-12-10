package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.theme.lumo.LumoUtility;
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.security.SecurityService;

public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final SecurityService securityService;

    public MainLayout(SecurityService securityService) {
        this.securityService = securityService;
        createHeader();
        createDrawer();
    }

    private void createHeader() {
        H1 logo = new H1("E-Dziennik");
        logo.addClassNames(LumoUtility.FontSize.LARGE, LumoUtility.Margin.MEDIUM);

        // Przycisk wylogowania
        Button logout = new Button("Wyloguj", e -> securityService.logout());

        HorizontalLayout header = new HorizontalLayout(new DrawerToggle(), logo, logout);
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames(LumoUtility.Padding.Vertical.NONE, LumoUtility.Padding.Horizontal.MEDIUM);

        addToNavbar(header);
    }

    private void createDrawer() {
        // Sprawdzamy, kim jest użytkownik, żeby pokazać odpowiednie menu
        User user = securityService.getAuthenticatedUser().orElse(null);

        SideNav nav = new SideNav();

        // Link do strony głównej
        nav.addItem(new SideNavItem("Start", HomeView.class, VaadinIcon.HOME.create()));
        nav.addItem(new SideNavItem("Plan Zajęć", TimetableView.class, VaadinIcon.CALENDAR.create()));

        // MENU TYLKO DLA ADMINA
        if (user != null && user.getRole() == User.Role.ADMIN) {
            SideNavItem adminSection = new SideNavItem("Administracja");
            adminSection.setPrefixComponent(VaadinIcon.TOOLS.create());

            // Tutaj dodamy widok, który zaraz stworzymy
            adminSection.addItem(new SideNavItem("Użytkownicy", AdminUserView.class, VaadinIcon.USERS.create()));


            adminSection.addItem(new SideNavItem("Klasy", AdminClassView.class, VaadinIcon.ACADEMY_CAP.create()));
             adminSection.addItem(new SideNavItem("Przedmioty", AdminSubjectView.class, VaadinIcon.BOOK.create()));
            adminSection.addItem(new SideNavItem("Import/Eksport", AdminDataView.class, VaadinIcon.DATABASE.create()));
            nav.addItem(adminSection);
        }

        // MENU DLA NAUCZYCIELA
        if (user != null && user.getRole() == User.Role.TEACHER) {
            SideNavItem teacherSection = new SideNavItem("Nauczyciel");
            teacherSection.setPrefixComponent(VaadinIcon.NOTEBOOK.create());

            teacherSection.addItem(new SideNavItem("Dziennik Lekcyjny", TeacherJournalView.class, VaadinIcon.EDIT.create()));

            nav.addItem(teacherSection);
        }

        // MENU DLA UCZNIA
        if (user != null && user.getRole() == User.Role.STUDENT) {
            nav.addItem(new SideNavItem("Moje Dane", StudentView.class, VaadinIcon.USER.create()));
        }

        // MENU DLA RODZICA
        if (user != null && user.getRole() == User.Role.PARENT) {
            nav.addItem(new SideNavItem("Moje Dzieci", ParentView.class, VaadinIcon.FAMILY.create()));
        }

        // Dodajemy menu do paska bocznego (scroller pozwala przewijać, jak menu jest długie)
        addToDrawer(new Scroller(nav));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = securityService.getAuthenticatedUser().orElse(null);
        if (user != null && user.isPasswordChangeRequired()) {
            if (!event.getNavigationTarget().equals(ChangePasswordView.class)) {
                event.forwardTo(ChangePasswordView.class);
            }
        }
    }
}