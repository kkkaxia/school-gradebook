package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import pl.kzinchuk.edziennik.dto.GradeChange;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.dto.GradeRequest;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.service.GradeService;
import pl.kzinchuk.edziennik.service.StudentService;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class GradesTab extends Div {

    private static final int MAX_WEIGHT = 10;

    private final Teaching teaching;
    private final StudentService students;
    private final GradeService grades;

    GradesTab(Teaching teaching, StudentService students, GradeService grades) {
        this.teaching = teaching;
        this.students = students;
        this.grades = grades;
        refresh();
    }

    private void refresh() {
        removeAll();
        Map<Long, List<GradeInfo>> byStudent = grades.ofClass(teaching.schoolClass().id(), teaching.subject().id())
                .stream().collect(Collectors.groupingBy(GradeInfo::studentId));
        Grid<StudentInfo> grid = Ui.grid(students.ofClass(teaching.schoolClass().id()));
        grid.addColumn(StudentInfo::fullName).setHeader("Uczeń");
        grid.addComponentColumn(student -> {
            Div badges = new Div();
            badges.addClassName("badges");
            for (GradeInfo grade : byStudent.getOrDefault(student.id(), List.of())) {
                Span badge = Ui.badge(grade);
                badge.addClassName("editable");
                badge.addClickListener(e -> edit(student, grade));
                badges.add(badge);
            }
            return badges;
        }).setHeader("Oceny").setFlexGrow(2);
        grid.addColumn(student -> Ui.average(byStudent.getOrDefault(student.id(), List.of())))
                .setHeader("Średnia ważona");
        grid.addComponentColumn(student ->
                        Ui.icon(VaadinIcon.PLUS, "Nowa ocena: " + student.fullName(), () -> edit(student, null)))
                .setHeader("Dodaj").setFlexGrow(0);
        add(grid);
    }

    /** A new grade when {@code grade} is null, otherwise a change of the existing one. */
    private void edit(StudentInfo student, GradeInfo grade) {
        ComboBox<GradeValue> value = new ComboBox<>("Ocena", GradeValue.values());
        value.setItemLabelGenerator(GradeValue::getLabel);
        IntegerField weight = new IntegerField("Waga");
        weight.setMin(1);
        weight.setMax(MAX_WEIGHT);
        weight.setStepButtonsVisible(true);
        weight.setValue(1);
        TextField comment = new TextField("Komentarz");
        if (grade != null) {
            value.setValue(grade.value());
            weight.setValue(grade.weight());
            comment.setValue(grade.comment() == null ? "" : grade.comment());
        }
        Dialog dialog = Ui.form((grade == null ? "Nowa ocena: " : "Zmiana oceny: ") + student.fullName(),
                "Zapisano ocenę", () -> {
                    if (grade == null) {
                        grades.add(new GradeRequest(student.id(), teaching.subject().id(),
                                value.getValue(), weight.getValue(), comment.getValue()));
                    } else {
                        grades.update(grade.id(),
                                new GradeChange(value.getValue(), weight.getValue(), comment.getValue()));
                    }
                    refresh();
                }, value, weight, comment);
        if (grade != null) {
            Button delete = new Button("Usuń", e -> Ui.confirmDelete("Usunąć ocenę " + grade.value().getLabel() + "?",
                    () -> {
                        grades.delete(grade.id());
                        dialog.close();
                        refresh();
                    }));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            dialog.getFooter().addComponentAsFirst(delete);
        }
    }
}
