package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.dto.SubjectRequest;
import pl.kzinchuk.edziennik.service.SubjectService;

@Route(value = "admin/subjects", layout = MainLayout.class)
@PageTitle("Przedmioty | E-Dziennik")
@RolesAllowed("ADMIN")
public class AdminSubjectView extends VerticalLayout {

    private final SubjectService subjects;

    public AdminSubjectView(SubjectService subjects) {
        this.subjects = subjects;
        refresh();
    }

    private void refresh() {
        removeAll();
        Grid<SubjectInfo> grid = Ui.grid(subjects.all());
        grid.addColumn(SubjectInfo::name).setHeader("Przedmiot").setComparator(SubjectInfo.BY_NAME);
        grid.addComponentColumn(s -> Ui.rowButtons(() -> edit(s),
                () -> Ui.confirmDelete("Usunąć przedmiot " + s.name() + "?", () -> {
                    subjects.delete(s.id());
                    refresh();
                }))).setHeader("Akcje").setFlexGrow(0).setWidth("120px");
        add(Ui.primary("Nowy przedmiot", () -> edit(null)), grid);
    }

    private void edit(SubjectInfo subject) {
        TextField name = new TextField("Nazwa");
        name.setValue(subject == null ? "" : subject.name());
        Ui.form(subject == null ? "Nowy przedmiot" : "Zmiana przedmiotu", "Zapisano przedmiot", () -> {
            SubjectRequest request = new SubjectRequest(name.getValue());
            if (subject == null) {
                subjects.add(request);
            } else {
                subjects.update(subject.id(), request);
            }
            refresh();
        }, name);
    }
}
