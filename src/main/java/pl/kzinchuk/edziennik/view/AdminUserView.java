package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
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
import pl.kzinchuk.edziennik.model.User;
import pl.kzinchuk.edziennik.service.UserService;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Zarządzanie Użytkownikami")
@RolesAllowed("ADMIN") // Tylko Admin tu wejdzie!
public class AdminUserView extends VerticalLayout {

    private final UserService userService;
    private final Grid<User> grid = new Grid<>(User.class);

    public AdminUserView(UserService userService) {
        this.userService = userService;
        setSizeFull();

        configureGrid();

        Button addButton = new Button("Dodaj Użytkownika", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> openUserDialog(new User(), true)); // true = tryb tworzenia

        add(addButton, grid);
        updateList();
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.setColumns("username", "role", "passwordChangeRequired"); // Wybieramy kolumny
        grid.getColumnByKey("username").setHeader("Login");
        grid.getColumnByKey("role").setHeader("Rola");
        grid.getColumnByKey("passwordChangeRequired").setHeader("Wymaga zmiany hasła?");

        // Dodajemy kolumnę z przyciskami edycji/usuwania
        grid.addComponentColumn(user -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openUserDialog(user, false));

            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                userService.deleteUser(user.getId());
                updateList();
                Notification.show("Usunięto użytkownika");
            });
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);

            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje");
    }

    private void updateList() {
        grid.setItems(userService.getAllUsers());
    }

    // Okno dialogowe do Dodawania/Edycji
    private void openUserDialog(User user, boolean isNew) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isNew ? "Nowy Użytkownik" : "Edycja Użytkownika");

        TextField usernameField = new TextField("Login");
        usernameField.setValue(user.getUsername() != null ? user.getUsername() : "");

        PasswordField passwordField = new PasswordField("Hasło");
        if (!isNew) {
            passwordField.setPlaceholder("Pozostaw puste, aby nie zmieniać");
        }

        ComboBox<User.Role> roleComboBox = new ComboBox<>("Rola");
        roleComboBox.setItems(User.Role.values());
        roleComboBox.setValue(user.getRole());

        Button saveButton = new Button("Zapisz", e -> {
            try {
                if (isNew) {
                    // Tworzenie nowego
                    userService.createUser(usernameField.getValue(), passwordField.getValue(), roleComboBox.getValue());
                } else {
                    // Edycja istniejącego (Logika uproszczona - w UserService mamy oddzielne metody,
                    // tutaj dla uproszczenia frontu używamy update)
                    userService.updateUser(user.getId(), usernameField.getValue(), roleComboBox.getValue());

                    // Jeśli admin wpisał hasło przy edycji -> resetujemy hasło
                    if (!passwordField.isEmpty()) {
                        userService.adminResetPassword(user.getId(), passwordField.getValue());
                    }
                }
                updateList();
                dialog.close();
                Notification.show("Zapisano pomyślnie");
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelButton = new Button("Anuluj", e -> dialog.close());

        VerticalLayout dialogLayout = new VerticalLayout(usernameField, passwordField, roleComboBox);
        dialog.add(dialogLayout);
        dialog.getFooter().add(cancelButton, saveButton);

        dialog.open();
    }
}