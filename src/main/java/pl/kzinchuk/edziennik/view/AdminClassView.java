package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import pl.kzinchuk.edziennik.dto.CreateClassRequest;
import pl.kzinchuk.edziennik.model.SchoolClass;
import pl.kzinchuk.edziennik.model.Teacher;
import pl.kzinchuk.edziennik.service.SchoolClassService;
import pl.kzinchuk.edziennik.service.TeacherService;

@Route(value = "admin/classes", layout = MainLayout.class)
@PageTitle("Zarządzanie Klasami")
@RolesAllowed("ADMIN")
public class AdminClassView extends VerticalLayout {

    private final SchoolClassService classService;
    private final TeacherService teacherService; // Potrzebny do listy wychowawców
    private final Grid<SchoolClass> grid = new Grid<>(SchoolClass.class);

    public AdminClassView(SchoolClassService classService, TeacherService teacherService) {
        this.classService = classService;
        this.teacherService = teacherService;
        setSizeFull();

        configureGrid();

        Button addButton = new Button("Dodaj Klasę", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openClassDialog(new SchoolClass(), true));

        add(addButton, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.removeAllColumns(); // Czyścimy domyślne, bo chcemy niestandardowe wyświetlanie nauczyciela

        grid.addColumn(SchoolClass::getName).setHeader("Nazwa Klasy");

        // Kolumna z Wychowawcą (musimy "wejść" głęboko w obiekt: Class -> Teacher -> User -> Name)
        grid.addColumn(schoolClass -> {
            Teacher supervisor = schoolClass.getSupervisor();
            if (supervisor != null && supervisor.getUser() != null) {
                return supervisor.getUser().getFirstName() + " " + supervisor.getUser().getLastName();
            }
            return "- Brak -";
        }).setHeader("Wychowawca");

        grid.addComponentColumn(schoolClass -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openClassDialog(schoolClass, false));

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> openConfirmationDialog(schoolClass));
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje");
    }

    private void updateList() {
        grid.setItems(classService.getAllClasses());
    }

    private void openConfirmationDialog(SchoolClass schoolClass) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Potwierdź usunięcie");
        confirmDialog.add(new Text("Czy na pewno chcesz usunąć klasę " + schoolClass.getName() + "? Uczniowie zostaną z niej wypisani."));

        Button confirmButton = new Button("Usuń", e -> {
            try {
                classService.deleteClass(schoolClass.getId());
                updateList();
                confirmDialog.close();
                Notification.show("Usunięto klasę");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Anuluj", e -> confirmDialog.close());

        confirmDialog.getFooter().add(cancelButton, confirmButton);
        confirmDialog.open();
    }

    private void openClassDialog(SchoolClass schoolClass, boolean isNew) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isNew ? "Nowa Klasa" : "Edycja Klasy");

        TextField nameField = new TextField("Nazwa (np. 1A)");
        nameField.setValue(schoolClass.getName() != null ? schoolClass.getName() : "");

        // Lista rozwijana z Nauczycielami
        ComboBox<Teacher> supervisorCombo = new ComboBox<>("Wychowawca");
        supervisorCombo.setItems(teacherService.getAllTeachers());
        // Konfigurujemy, co ma się wyświetlać na liście (Imię + Nazwisko)
        supervisorCombo.setItemLabelGenerator(teacher ->
                teacher.getUser().getFirstName() + " " + teacher.getUser().getLastName());

        supervisorCombo.setValue(schoolClass.getSupervisor());
        supervisorCombo.setClearButtonVisible(true);

        Button saveButton = new Button("Zapisz", e -> {
            try {
                CreateClassRequest request = new CreateClassRequest();
                request.setName(nameField.getValue());
                // Jeśli wybrano nauczyciela, pobieramy jego ID
                if (supervisorCombo.getValue() != null) {
                    request.setSupervisorId(supervisorCombo.getValue().getId());
                }

                if (isNew) {
                    classService.addClass(request);
                } else {
                    classService.updateClass(schoolClass.getId(), request);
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

        VerticalLayout layout = new VerticalLayout(nameField, supervisorCombo);
        layout.setPadding(false);
        dialog.add(layout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }
}