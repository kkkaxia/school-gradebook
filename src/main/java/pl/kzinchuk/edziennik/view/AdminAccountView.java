package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.AccountInfo;
import pl.kzinchuk.edziennik.dto.Alphabet;
import pl.kzinchuk.edziennik.dto.AccountRequest;
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.model.Role;
import pl.kzinchuk.edziennik.security.Passwords;
import pl.kzinchuk.edziennik.service.AccountService;
import pl.kzinchuk.edziennik.service.ClassService;
import pl.kzinchuk.edziennik.service.StudentService;
import pl.kzinchuk.edziennik.service.SubjectService;

import java.util.Comparator;
import java.util.stream.Collectors;

@Route(value = "admin/users", layout = MainLayout.class)
@PageTitle("Użytkownicy | E-Dziennik")
@RolesAllowed("ADMIN")
public class AdminAccountView extends VerticalLayout {

    private final AccountService accounts;
    private final ClassService classes;
    private final SubjectService subjects;
    private final StudentService students;

    public AdminAccountView(AccountService accounts, ClassService classes, SubjectService subjects,
                            StudentService students) {
        this.accounts = accounts;
        this.classes = classes;
        this.subjects = subjects;
        this.students = students;
        setSizeFull();
        refresh();
    }

    private void refresh() {
        removeAll();
        Grid<AccountInfo> grid = Ui.grid(accounts.all());
        grid.setAllRowsVisible(false);
        grid.setSizeFull();
        grid.addColumn(AccountInfo::lastName).setHeader("Nazwisko").setComparator(AccountInfo.BY_NAME);
        grid.addColumn(AccountInfo::firstName).setHeader("Imię")
                .setComparator(Comparator.comparing(AccountInfo::firstName, Alphabet.POLISH));
        grid.addColumn(AccountInfo::email).setHeader("Email").setSortable(true).setFlexGrow(2);
        grid.addColumn(a -> a.role().getLabel()).setHeader("Rola").setSortable(true);
        grid.addComponentColumn(a -> Ui.rowButtons(() -> edit(a), () -> Ui.confirmDelete("Usunąć konto "
                + a.fullName() + "?" + (a.role() == Role.STUDENT ? " Znikną też oceny, uwagi i frekwencja." : ""),
                () -> {
                    accounts.delete(a.userId());
                    refresh();
                }))).setHeader("Akcje").setFlexGrow(0).setWidth("120px");
        add(Ui.primary("Nowe konto", () -> edit(null)), grid);
    }

    private void edit(AccountInfo account) {
        TextField firstName = new TextField("Imię");
        TextField lastName = new TextField("Nazwisko");
        TextField email = new TextField("Email");
        TextField password = new TextField("Hasło tymczasowe");
        ComboBox<Role> role = new ComboBox<>("Rola", Role.values());
        role.setItemLabelGenerator(Role::getLabel);

        ComboBox<ClassInfo> schoolClass = new ComboBox<>("Klasa", classes.visible());
        schoolClass.setItemLabelGenerator(ClassInfo::name);
        schoolClass.setClearButtonVisible(true);
        MultiSelectComboBox<SubjectInfo> taught = new MultiSelectComboBox<>("Przedmioty", subjects.all());
        taught.setItemLabelGenerator(SubjectInfo::name);
        ComboBox<ClassInfo> supervised = new ComboBox<>("Wychowawstwo", classes.visible());
        supervised.setItemLabelGenerator(ClassInfo::name);
        supervised.setClearButtonVisible(true);
        MultiSelectComboBox<StudentInfo> children = new MultiSelectComboBox<>("Dzieci", students.visible());
        children.setItemLabelGenerator(StudentInfo::fullName);
        role.addValueChangeListener(e -> {
            schoolClass.setVisible(e.getValue() == Role.STUDENT);
            taught.setVisible(e.getValue() == Role.TEACHER);
            supervised.setVisible(e.getValue() == Role.TEACHER);
            children.setVisible(e.getValue() == Role.PARENT);
        });

        if (account == null) {
            password.setValue(Passwords.random());
            password.setHelperText("Zapisz je teraz, później nie da się go odczytać");
            role.setValue(Role.STUDENT);
        } else {
            AccountRequest form = accounts.form(account.userId());
            firstName.setValue(form.firstName());
            lastName.setValue(form.lastName());
            email.setValue(form.email());
            password.setPlaceholder("Puste: bez zmian");
            role.setValue(form.role());
            role.setReadOnly(true);
            schoolClass.getListDataView().getItems().filter(c -> c.id().equals(form.classId()))
                    .findFirst().ifPresent(schoolClass::setValue);
            supervised.getListDataView().getItems().filter(c -> c.id().equals(form.supervisedClassId()))
                    .findFirst().ifPresent(supervised::setValue);
            taught.setValue(taught.getListDataView().getItems()
                    .filter(s -> form.subjectIds().contains(s.id())).collect(Collectors.toSet()));
            children.setValue(children.getListDataView().getItems()
                    .filter(s -> form.studentIds().contains(s.id())).collect(Collectors.toSet()));
        }
        Ui.form(account == null ? "Nowe konto" : "Zmiana konta", "Zapisano konto", () -> {
            AccountRequest request = new AccountRequest(firstName.getValue(), lastName.getValue(), email.getValue(),
                    password.getValue(), role.getValue(),
                    schoolClass.getValue() == null ? null : schoolClass.getValue().id(),
                    taught.getValue().stream().map(SubjectInfo::id).collect(Collectors.toSet()),
                    supervised.getValue() == null ? null : supervised.getValue().id(),
                    children.getValue().stream().map(StudentInfo::id).collect(Collectors.toSet()));
            if (account == null) {
                accounts.create(request);
            } else {
                accounts.update(account.userId(), request);
            }
            refresh();
        }, firstName, lastName, email, password, role, schoolClass, taught, supervised, children);
    }
}
