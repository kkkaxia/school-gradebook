package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.CreateSubjectRequest;
import pl.kzinchuk.edziennik.model.Subject;
import pl.kzinchuk.edziennik.service.SubjectService;

@Route(value = "admin/subjects", layout = MainLayout.class)
@PageTitle("Zarządzanie Przedmiotami")
@RolesAllowed("ADMIN")
public class AdminSubjectView extends VerticalLayout {

    private final SubjectService subjectService;
    private final Grid<Subject> grid = new Grid<>(Subject.class);

    public AdminSubjectView(SubjectService subjectService) {
        this.subjectService = subjectService;
        setSizeFull();

        configureGrid();

        Button addButton = new Button("Dodaj Przedmiot", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openSubjectDialog(new Subject(), true));

        add(addButton, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.setColumns("name"); // Pokazujemy tylko nazwę
        grid.getColumnByKey("name").setHeader("Nazwa Przedmiotu");

        grid.addComponentColumn(subject -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openSubjectDialog(subject, false));

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> openConfirmationDialog(subject));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje");
    }

    private void updateList() {
        grid.setItems(subjectService.getAllSubjects());
    }

    private void openConfirmationDialog(Subject subject) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Potwierdź usunięcie");
        confirmDialog.add(new Text("Czy na pewno chcesz usunąć przedmiot: " + subject.getName() + "?"));

        Button confirmButton = new Button("Usuń", e -> {
            try {
                subjectService.deleteSubject(subject.getId());
                updateList();
                confirmDialog.close();
                Notification.show("Usunięto przedmiot");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Anuluj", e -> confirmDialog.close());

        confirmDialog.getFooter().add(cancelButton, confirmButton);
        confirmDialog.open();
    }

    private void openSubjectDialog(Subject subject, boolean isNew) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isNew ? "Nowy Przedmiot" : "Edycja Przedmiotu");

        TextField nameField = new TextField("Nazwa");
        nameField.setValue(subject.getName() != null ? subject.getName() : "");

        Button saveButton = new Button("Zapisz", e -> {
            try {
                CreateSubjectRequest request = new CreateSubjectRequest();
                request.setName(nameField.getValue());

                if (isNew) {
                    subjectService.addSubject(request);
                } else {
                    subjectService.updateSubject(subject.getId(), request);
                }
                updateList();
                dialog.close();
                Notification.show("Zapisano pomyślnie");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage());
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        VerticalLayout layout = new VerticalLayout(nameField);
        layout.setPadding(false);
        dialog.add(layout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }
}