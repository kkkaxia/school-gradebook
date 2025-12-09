package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.SchoolClassService;
import pl.kzinchuk.edziennik.service.StudentService;
import pl.kzinchuk.edziennik.service.SubjectService;
import pl.kzinchuk.edziennik.service.UserService;

import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Zarządzanie Użytkownikami")
@RolesAllowed("ADMIN")
public class AdminUserView extends VerticalLayout {

    private final UserService userService;
    private final SecurityService securityService;

    // Potrzebne do wypełniania list rozwijanych
    private final SchoolClassService schoolClassService;
    private final SubjectService subjectService;
    private final StudentService studentService;

    private final Grid<User> grid = new Grid<>(User.class);

    // Wstrzykujemy wszystkie potrzebne serwisy
    public AdminUserView(UserService userService, SecurityService securityService,
                         SchoolClassService schoolClassService, SubjectService subjectService, StudentService studentService) {
        this.userService = userService;
        this.securityService = securityService;
        this.schoolClassService = schoolClassService;
        this.subjectService = subjectService;
        this.studentService = studentService;

        setSizeFull();
        configureGrid();

        Button addButton = new Button("Dodaj Użytkownika", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openUserDialog(new User(), true));

        add(addButton, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.setColumns("firstName", "lastName", "email", "role");
        grid.getColumnByKey("firstName").setHeader("Imię");
        grid.getColumnByKey("lastName").setHeader("Nazwisko");
        grid.getColumnByKey("email").setHeader("Email");
        grid.getColumnByKey("role").setHeader("Rola");

        User currentUser = securityService.getAuthenticatedUser().orElse(null);

        grid.addComponentColumn(user -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openUserDialog(user, false));
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            if (currentUser != null && currentUser.getId().equals(user.getId())) {
                deleteBtn.setEnabled(false);
            } else {
                deleteBtn.addClickListener(e -> openConfirmationDialog(user));
            }
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje");
    }

    private void updateList() {
        grid.setItems(userService.getAllUsers());
    }

    private void openConfirmationDialog(User user) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Potwierdź usunięcie");
        confirmDialog.add(new Text("Czy usunąć użytkownika " + user.getFirstName() + " " + user.getLastName() + "?"));

        Button confirmButton = new Button("Usuń", e -> {
            try {
                userService.deleteUser(user.getId());
                updateList();
                confirmDialog.close();
                Notification.show("Usunięto");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage());
            }
        });
        confirmButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Anuluj", e -> confirmDialog.close());
        confirmDialog.getFooter().add(cancelButton, confirmButton);
        confirmDialog.open();
    }

    // --- FORMULARZ (TU DZIEJE SIĘ MAGIA) ---
    private void openUserDialog(User user, boolean isNew) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isNew ? "Nowy Użytkownik" : "Edycja Użytkownika");
        dialog.setWidth("500px");

        // Pola podstawowe
        TextField firstNameField = new TextField("Imię");
        firstNameField.setValue(user.getFirstName() != null ? user.getFirstName() : "");
        TextField lastNameField = new TextField("Nazwisko");
        lastNameField.setValue(user.getLastName() != null ? user.getLastName() : "");
        TextField emailField = new TextField("Email");
        emailField.setValue(user.getEmail() != null ? user.getEmail() : "");

        PasswordField passwordField = new PasswordField("Hasło");
        if (isNew) {
            String randomPass = UUID.randomUUID().toString().substring(0, 8);
            passwordField.setValue(randomPass);
            passwordField.setHelperText("Hasło: " + randomPass);
        } else {
            passwordField.setPlaceholder("Puste = bez zmian");
        }
        passwordField.setRevealButtonVisible(true);

        ComboBox<User.Role> roleComboBox = new ComboBox<>("Rola");
        roleComboBox.setItems(User.Role.values());
        roleComboBox.setValue(user.getRole());

        // --- POLA SPECYFICZNE DLA RÓL ---

        // 1. Dla Ucznia: Wybór klasy
        ComboBox<SchoolClass> classSelect = new ComboBox<>("Klasa");
        classSelect.setItems(schoolClassService.getAllClasses());
        classSelect.setItemLabelGenerator(SchoolClass::getName);
        classSelect.setVisible(false); // Domyślnie ukryte

        // 2. Dla Nauczyciela: Przedmioty (Multi) i Wychowawstwo (Single)
        MultiSelectComboBox<Subject> subjectsSelect = new MultiSelectComboBox<>("Przedmioty");
        subjectsSelect.setItems(subjectService.getAllSubjects());
        subjectsSelect.setItemLabelGenerator(Subject::getName);
        subjectsSelect.setVisible(false);

        ComboBox<SchoolClass> supervisedClassSelect = new ComboBox<>("Wychowawstwo (opcjonalne)");
        supervisedClassSelect.setItems(schoolClassService.getAllClasses());
        supervisedClassSelect.setItemLabelGenerator(SchoolClass::getName);
        supervisedClassSelect.setClearButtonVisible(true);
        supervisedClassSelect.setVisible(false);

        // 3. Dla Rodzica: Dzieci (Multi)
        MultiSelectComboBox<Student> childrenSelect = new MultiSelectComboBox<>("Dzieci");
        childrenSelect.setItems(studentService.getAllStudents());
        // Wyświetlamy imię i nazwisko dziecka (pobieramy z usera podpiętego pod studenta)
        childrenSelect.setItemLabelGenerator(student ->
                student.getUser().getFirstName() + " " + student.getUser().getLastName());
        childrenSelect.setVisible(false);

        // --- LOGIKA POKAZYWANIA PÓL ---
        roleComboBox.addValueChangeListener(e -> {
            User.Role role = e.getValue();
            classSelect.setVisible(role == User.Role.STUDENT);
            subjectsSelect.setVisible(role == User.Role.TEACHER);
            supervisedClassSelect.setVisible(role == User.Role.TEACHER);
            childrenSelect.setVisible(role == User.Role.PARENT);
        });

        // --- ŁADOWANIE DANYCH PRZY EDYCJI ---
        if (!isNew && user.getRole() != null) {
            roleComboBox.setValue(user.getRole());
            roleComboBox.setReadOnly(true); // Blokada zmiany roli przy edycji

            // Odpalamy listener ręcznie, żeby pokazać odpowiednie pola
            User.Role role = user.getRole();
            classSelect.setVisible(role == User.Role.STUDENT);
            subjectsSelect.setVisible(role == User.Role.TEACHER);
            supervisedClassSelect.setVisible(role == User.Role.TEACHER);
            childrenSelect.setVisible(role == User.Role.PARENT);

            // Wypełniamy pola danymi z bazy
            switch (role) {
                case STUDENT -> {
                    Student s = userService.getStudentProfile(user.getId());
                    if (s != null) classSelect.setValue(s.getSchoolClass());
                }
                case TEACHER -> {
                    Teacher t = userService.getTeacherProfile(user.getId());
                    if (t != null) {
                        subjectsSelect.setValue(t.getSubjects());
                        supervisedClassSelect.setValue(t.getSupervisedClass());
                    }
                }
                case PARENT -> {
                    Parent p = userService.getParentProfile(user.getId());
                    if (p != null) childrenSelect.setValue(p.getChildren());
                }
            }
        }

        Button saveButton = new Button("Zapisz", e -> {
            try {
                // Pobieramy ID wybranych obiektów
                Long classId = classSelect.getValue() != null ? classSelect.getValue().getId() : null;
                Set<Long> subjectIds = subjectsSelect.getValue().stream().map(Subject::getId).collect(Collectors.toSet());
                Long supervisedId = supervisedClassSelect.getValue() != null ? supervisedClassSelect.getValue().getId() : null;
                Set<Long> childIds = childrenSelect.getValue().stream().map(Student::getId).collect(Collectors.toSet());

                if (isNew) {
                    userService.createUser(
                            firstNameField.getValue(), lastNameField.getValue(), emailField.getValue(),
                            passwordField.getValue(), roleComboBox.getValue(),
                            classId, subjectIds, supervisedId, childIds
                    );
                } else {
                    userService.updateUser(
                            user.getId(), firstNameField.getValue(), lastNameField.getValue(), emailField.getValue(),
                            roleComboBox.getValue(),
                            classId, subjectIds, supervisedId, childIds
                    );
                    if (!passwordField.isEmpty()) {
                        userService.adminResetPassword(user.getId(), passwordField.getValue());
                    }
                }
                updateList();
                dialog.close();
                Notification.show("Zapisano pomyślnie");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        VerticalLayout dialogLayout = new VerticalLayout(
                firstNameField, lastNameField, emailField, passwordField, roleComboBox,
                classSelect, subjectsSelect, supervisedClassSelect, childrenSelect
        );
        dialogLayout.setPadding(false);
        dialog.add(dialogLayout);
        dialog.getFooter().add(cancelButton, saveButton);
        dialog.open();
    }
}