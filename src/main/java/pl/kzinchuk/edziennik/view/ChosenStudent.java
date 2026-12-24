package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import pl.kzinchuk.edziennik.dto.StudentInfo;

import java.util.List;

/** A list of pupils and, below it, the panel of the chosen one. */
abstract class ChosenStudent extends VerticalLayout {

    ChosenStudent(String label, List<StudentInfo> students, String emptyText, StudentPanel panel) {
        if (students.isEmpty()) {
            add(new H3(emptyText));
            return;
        }
        Div details = new Div();
        details.setWidthFull();
        ComboBox<StudentInfo> choice = new ComboBox<>(label, students);
        choice.setItemLabelGenerator(s -> s.fullName() + (s.className() == null ? "" : ", " + s.className()));
        choice.setWidth("300px");
        choice.setAllowCustomValue(false);
        choice.addValueChangeListener(e -> {
            details.removeAll();
            if (e.getValue() != null) {
                details.add(panel.of(e.getValue()));
            }
        });
        choice.setValue(students.getFirst());
        add(choice, details);
    }
}
