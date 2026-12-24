package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.textfield.TextArea;
import pl.kzinchuk.edziennik.dto.HomeworkInfo;
import pl.kzinchuk.edziennik.dto.HomeworkRequest;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.service.HomeworkService;

class HomeworkTab extends Div {

    private final Teaching teaching;
    private final HomeworkService homework;

    HomeworkTab(Teaching teaching, HomeworkService homework) {
        this.teaching = teaching;
        this.homework = homework;
        refresh();
    }

    private void refresh() {
        removeAll();
        Grid<HomeworkInfo> grid = Ui.grid(homework.ofClass(teaching.schoolClass().id()).stream()
                .filter(h -> h.subjectId().equals(teaching.subject().id())).toList());
        grid.addColumn(HomeworkInfo::deadline).setHeader("Termin");
        grid.addColumn(HomeworkInfo::description).setHeader("Treść").setFlexGrow(3);
        grid.addComponentColumn(entry -> Ui.rowButtons(() -> edit(entry),
                () -> Ui.confirmDelete("Usunąć zadanie?", () -> {
                    homework.delete(entry.id());
                    refresh();
                }))).setHeader("Akcje").setFlexGrow(0).setWidth("120px");
        add(Ui.primary("Nowe zadanie", () -> edit(null)), grid);
    }

    private void edit(HomeworkInfo entry) {
        TextArea description = new TextArea("Treść");
        DatePicker deadline = new DatePicker("Termin");
        deadline.setLocale(Ui.POLISH);
        if (entry != null) {
            description.setValue(entry.description());
            deadline.setValue(entry.deadline());
        }
        Ui.form(entry == null ? "Nowe zadanie" : "Zmiana zadania", "Zapisano zadanie", () -> {
            HomeworkRequest request = new HomeworkRequest(teaching.schoolClass().id(), teaching.subject().id(),
                    description.getValue(), deadline.getValue());
            if (entry == null) {
                homework.add(request);
            } else {
                homework.update(entry.id(), request);
            }
            refresh();
        }, description, deadline);
    }
}
