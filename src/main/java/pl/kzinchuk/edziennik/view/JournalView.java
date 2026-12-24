package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.service.AttendanceService;
import pl.kzinchuk.edziennik.service.GradeService;
import pl.kzinchuk.edziennik.service.HomeworkService;
import pl.kzinchuk.edziennik.service.NoteService;
import pl.kzinchuk.edziennik.service.ProfileService;
import pl.kzinchuk.edziennik.service.StudentService;

import java.util.List;

@Route(value = "teacher/journal", layout = MainLayout.class)
@PageTitle("Dziennik | E-Dziennik")
@RolesAllowed("TEACHER")
public class JournalView extends VerticalLayout {

    public JournalView(ProfileService profile, StudentService students, GradeService grades,
                       AttendanceService attendance, HomeworkService homework, NoteService notes) {
        List<Teaching> teachings = profile.teachings();
        if (teachings.isEmpty()) {
            add(new H3("W planie zajęć nie masz jeszcze żadnej lekcji."));
            return;
        }
        Long teacherId = profile.teacher().id();
        Div content = new Div();
        content.setWidthFull();
        ComboBox<Teaching> choice = new ComboBox<>("Klasa i przedmiot", teachings);
        choice.setItemLabelGenerator(t -> t.schoolClass().name() + ", " + t.subject().name());
        choice.setWidth("300px");
        choice.addValueChangeListener(e -> {
            content.removeAll();
            if (e.getValue() != null) {
                TabSheet tabs = new TabSheet();
                tabs.setWidthFull();
                tabs.add("Oceny", new GradesTab(e.getValue(), students, grades));
                tabs.add("Frekwencja", new AttendanceTab(e.getValue(), students, attendance));
                tabs.add("Zadania domowe", new HomeworkTab(e.getValue(), homework));
                tabs.add("Uwagi", new NotesTab(e.getValue(), teacherId, students, notes));
                content.add(tabs);
            }
        });
        choice.setValue(teachings.getFirst());
        add(choice, content);
    }
}
