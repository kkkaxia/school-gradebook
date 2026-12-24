package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.ClassRequest;
import pl.kzinchuk.edziennik.dto.TeacherInfo;
import pl.kzinchuk.edziennik.service.AccountService;
import pl.kzinchuk.edziennik.service.ClassService;

@Route(value = "admin/classes", layout = MainLayout.class)
@PageTitle("Klasy | E-Dziennik")
@RolesAllowed("ADMIN")
public class AdminClassView extends VerticalLayout {

    private final ClassService classes;
    private final AccountService accounts;

    public AdminClassView(ClassService classes, AccountService accounts) {
        this.classes = classes;
        this.accounts = accounts;
        refresh();
    }

    private void refresh() {
        removeAll();
        Grid<ClassInfo> grid = Ui.grid(classes.visible());
        grid.addColumn(ClassInfo::name).setHeader("Klasa").setSortable(true);
        grid.addColumn(c -> c.supervisorName() == null ? "-" : c.supervisorName()).setHeader("Wychowawca");
        grid.addComponentColumn(c -> Ui.rowButtons(() -> edit(c), () -> Ui.confirmDelete(
                "Usunąć klasę " + c.name() + "? Znikną jej plan zajęć i zadania, uczniowie zostaną bez klasy.", () -> {
                    classes.delete(c.id());
                    refresh();
                }))).setHeader("Akcje").setFlexGrow(0).setWidth("120px");
        add(Ui.primary("Nowa klasa", () -> edit(null)), grid);
    }

    private void edit(ClassInfo schoolClass) {
        TextField name = new TextField("Nazwa, na przykład 1A");
        ComboBox<TeacherInfo> supervisor = new ComboBox<>("Wychowawca", accounts.teachers());
        supervisor.setItemLabelGenerator(TeacherInfo::fullName);
        supervisor.setClearButtonVisible(true);
        if (schoolClass != null) {
            name.setValue(schoolClass.name());
            supervisor.getListDataView().getItems().filter(t -> t.id().equals(schoolClass.supervisorId()))
                    .findFirst().ifPresent(supervisor::setValue);
        }
        Ui.form(schoolClass == null ? "Nowa klasa" : "Zmiana klasy", "Zapisano klasę", () -> {
            ClassRequest request = new ClassRequest(name.getValue(),
                    supervisor.getValue() == null ? null : supervisor.getValue().id());
            if (schoolClass == null) {
                classes.add(request);
            } else {
                classes.update(schoolClass.id(), request);
            }
            refresh();
        }, name, supervisor);
    }
}
