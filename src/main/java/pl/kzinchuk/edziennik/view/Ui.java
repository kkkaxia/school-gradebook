package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.model.AttendanceStatus;
import pl.kzinchuk.edziennik.service.Problem;
import pl.kzinchuk.edziennik.service.WeightedAverage;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Pieces shared by the screens: messages, forms and confirmations. */
final class Ui {

    static final Locale POLISH = Locale.of("pl", "PL");
    private static final int LONG = 5000;

    private Ui() {
    }

    /** Runs an action of a service. Returns false and shows the reason when the service refuses. */
    static boolean run(String success, Runnable action) {
        try {
            action.run();
        } catch (Problem e) {
            error(e.getMessage());
            return false;
        } catch (ConstraintViolationException e) {
            error(e.getConstraintViolations().stream().map(ConstraintViolation::getMessage)
                    .distinct().sorted().collect(Collectors.joining(", ")));
            return false;
        } catch (AccessDeniedException e) {
            error("Brak uprawnień");
            return false;
        } catch (DataIntegrityViolationException e) {
            error("Dane zmieniły się w międzyczasie. Odśwież stronę");
            return false;
        }
        Notification.show(success, 2500, Notification.Position.BOTTOM_END);
        return true;
    }

    static void error(String message) {
        Notification.show(message, LONG, Notification.Position.MIDDLE)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    /** A dialog with fields. It stays open until save succeeds. */
    static Dialog form(String title, String success, Runnable save, Component... fields) {
        Dialog dialog = new Dialog(title);
        VerticalLayout layout = new VerticalLayout(fields);
        layout.setPadding(false);
        layout.setSpacing(false);
        layout.setAlignItems(FlexComponent.Alignment.STRETCH);
        dialog.add(layout);
        dialog.setWidth("440px");
        dialog.getFooter().add(new Button("Anuluj", e -> dialog.close()), primary("Zapisz", () -> {
            if (run(success, save)) {
                dialog.close();
            }
        }));
        dialog.open();
        return dialog;
    }

    static void confirmDelete(String question, Runnable delete) {
        ConfirmDialog dialog = new ConfirmDialog("Potwierdź usunięcie", question, "Usuń",
                e -> run("Usunięto", delete));
        dialog.setCancelable(true);
        dialog.setCancelText("Anuluj");
        dialog.setConfirmButtonTheme("error primary");
        dialog.open();
    }

    static Button primary(String text, Runnable action) {
        Button button = new Button(text, e -> action.run());
        button.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return button;
    }

    /** Edit and delete buttons at the end of a table row. */
    static HorizontalLayout rowButtons(Runnable edit, Runnable delete) {
        return new HorizontalLayout(icon(VaadinIcon.EDIT, "Edytuj", edit), icon(VaadinIcon.TRASH, "Usuń", delete));
    }

    static Button icon(VaadinIcon icon, String name, Runnable action) {
        Button button = new Button(icon.create(), e -> action.run());
        button.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
        button.setTooltipText(name);
        button.setAriaLabel(name);
        return button;
    }

    static Span badge(String text, String kind) {
        Span badge = new Span(text);
        badge.addClassNames("badge", kind);
        return badge;
    }

    static Span badge(GradeInfo grade) {
        double number = grade.value().getNumber();
        Span badge = badge(grade.value().getLabel(), number < 3 ? "low" : number < 4 ? "middle" : "high");
        badge.setTitle("Waga: " + grade.weight()
                + (grade.comment() == null || grade.comment().isBlank() ? "" : ", " + grade.comment()));
        return badge;
    }

    static Span badge(AttendanceStatus status) {
        return badge(status.getLabel(), switch (status) {
            case PRESENT -> "high";
            case ABSENT -> "low";
            case EXCUSED, LATE -> "middle";
        });
    }

    static String average(Collection<GradeInfo> grades) {
        return WeightedAverage.of(grades).map(a -> a.toString().replace('.', ',')).orElse("-");
    }

    static <T> Grid<T> grid(List<T> items) {
        Grid<T> grid = new Grid<>();
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.setItems(items);
        grid.setAllRowsVisible(true);
        return grid;
    }
}
