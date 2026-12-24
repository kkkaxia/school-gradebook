package pl.kzinchuk.edziennik;

import com.github.mvysny.kaributesting.v10.GridKt;
import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.github.mvysny.kaributesting.v10.NotificationsKt;
import com.github.mvysny.kaributesting.v10.Routes;
import com.github.mvysny.kaributesting.v10.spring.MockSpringSecurity;
import com.github.mvysny.kaributesting.v10.spring.MockSpringServlet;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.component.textfield.PasswordField;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.view.ChangePasswordView;
import pl.kzinchuk.edziennik.view.JournalView;
import pl.kzinchuk.edziennik.view.NoAccessView;
import pl.kzinchuk.edziennik.view.StudentView;

import java.util.List;

import static com.github.mvysny.kaributesting.v10.LocatorJ._assertOne;
import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._find;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static com.github.mvysny.kaributesting.v10.LocatorJ._setValue;
import static org.assertj.core.api.Assertions.assertThat;

/** Opens the screens on the server side, without a browser, with a real database behind them. */
class ScreensIT extends DatabaseTest {

    private static final Routes ROUTES = new Routes().autoDiscoverViews("pl.kzinchuk.edziennik.view");

    @Autowired
    ApplicationContext context;

    @Autowired
    UserDetailsService accounts;

    @AfterEach
    void logOut() {
        MockVaadin.tearDown();
        SecurityContextHolder.clearContext();
    }

    @ParameterizedTest
    @CsvSource({
        "timetable,         admin teacher.a pupil.a parent.a",
        "admin/users,       admin",
        "admin/classes,     admin",
        "admin/subjects,    admin",
        "admin/data,        admin",
        "teacher/journal,   teacher.a",
        "teacher/class,     teacher.a",
        "student/dashboard, pupil.a",
        "parent/dashboard,  parent.a"})
    void onlyTheRightRoleOpensAScreen(String address, String allowed) {
        for (String login : List.of("admin", "teacher.a", "pupil.a", "parent.a")) {
            logIn(login);
            UI.getCurrent().navigate(address);
            boolean refused = !_find(NoAccessView.class).isEmpty();
            assertThat(refused).as(login + " at " + address).isEqualTo(!List.of(allowed.split(" ")).contains(login));
        }
    }

    /** The pupil has a 4+ with weight 2. After a 6 with weight 1 the average is (4.5 * 2 + 6 * 1) / 3 = 5. */
    @Test
    void pupilSeesTheGradeGivenByTheTeacher() {
        logIn("teacher.a");
        UI.getCurrent().navigate(JournalView.class);
        openNewGrade();
        _setValue(gradeField(), GradeValue.SIX);
        _click(_get(Button.class, spec -> spec.withText("Zapisz")));

        logIn("pupil.a");
        UI.getCurrent().navigate(StudentView.class);

        Grid<?> grid = _get(Grid.class);
        assertThat(GridKt._getFormattedRow(grid, 0)).contains("Matematyka", "5,00");
        assertThat(_find(cell(grid, "Oceny"), Span.class).stream().map(Span::getText))
                .containsExactly("4+", "6");
    }

    /** In 1.0.0 a grade without a value was saved, and the journal of the whole class stopped opening. */
    @Test
    void gradeWithoutAValueIsRefused() {
        logIn("teacher.a");
        UI.getCurrent().navigate(JournalView.class);
        openNewGrade();
        _click(_get(Button.class, spec -> spec.withText("Zapisz")));

        NotificationsKt.expectNotifications("Wybierz ocenę");
        assertThat(count("grade")).isEqualTo(2);
    }

    /** In 1.0.0 this tab failed as soon as a pupil had an entry. */
    @Test
    void pupilOpensAttendance() {
        logIn("pupil.a");
        UI.getCurrent().navigate(StudentView.class);
        _get(TabSheet.class).setSelectedIndex(1);

        Grid<?> grid = _get(Grid.class);
        assertThat(GridKt._getFormattedRow(grid, 0)).contains("2025-12-01", "Matematyka");
        assertThat(((Span) cell(grid, "Status")).getText()).isEqualTo("Spóźniony");
    }

    @Test
    void temporaryPasswordLeadsOnlyToItsChange() {
        sql.update("update app_user set password_change_required = true where email = 'pupil.a@example.com'");
        logIn("pupil.a");
        _assertOne(ChangePasswordView.class);

        List<PasswordField> fields = _find(PasswordField.class);
        _setValue(fields.get(0), TestSchool.PASSWORD);
        _setValue(fields.get(1), "my-own-password");
        _setValue(fields.get(2), "my-own-password");
        _click(_get(Button.class, spec -> spec.withText("Zapisz i zaloguj się ponownie")));

        assertThat(sql.queryForObject("select password_change_required from app_user "
                + "where email = 'pupil.a@example.com'", Boolean.class)).isFalse();
    }

    private void openNewGrade() {
        Grid<?> grid = _get(Grid.class);
        _click((Button) cell(grid, "Dodaj"));
    }

    /** The component in the first row under the given heading. */
    private static <T> Component cell(Grid<T> grid, String heading) {
        Grid.Column<T> column = GridKt._getColumnByHeader(grid, heading);
        if (column.getKey() == null) {
            column.setKey(heading);
        }
        return GridKt._getCellComponent(grid, 0, column.getKey());
    }

    @SuppressWarnings("unchecked")
    private static ComboBox<GradeValue> gradeField() {
        return _get(ComboBox.class, spec -> spec.withLabel("Ocena"));
    }

    private void logIn(String login) {
        MockVaadin.tearDown();
        UserDetails user = accounts.loadUserByUsername(login + "@example.com");
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities()));
        MockSpringSecurity.mock();
        MockVaadin.setup(UI::new, new MockSpringServlet(ROUTES, context, UI::new));
    }
}
