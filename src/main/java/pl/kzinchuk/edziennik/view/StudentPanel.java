package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.spring.annotation.SpringComponent;
import lombok.RequiredArgsConstructor;
import pl.kzinchuk.edziennik.dto.Alphabet;
import pl.kzinchuk.edziennik.dto.AttendanceInfo;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.dto.HomeworkInfo;
import pl.kzinchuk.edziennik.dto.NoteInfo;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.service.AttendanceService;
import pl.kzinchuk.edziennik.service.GradeService;
import pl.kzinchuk.edziennik.service.HomeworkService;
import pl.kzinchuk.edziennik.service.NoteService;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Grades, attendance, homework and notes of one pupil, read only. */
@SpringComponent
@RequiredArgsConstructor
class StudentPanel {

    private final GradeService grades;
    private final AttendanceService attendance;
    private final HomeworkService homework;
    private final NoteService notes;

    TabSheet of(StudentInfo student) {
        TabSheet tabs = new TabSheet();
        tabs.setWidthFull();
        tabs.add("Oceny", grades(student));
        tabs.add("Frekwencja", attendance(student));
        tabs.add("Zadania", student.classId() == null
                ? new Paragraph("Uczeń nie jest przypisany do klasy.") : homework(student.classId()));
        tabs.add("Uwagi", notes(student));
        return tabs;
    }

    private Grid<Map.Entry<String, List<GradeInfo>>> grades(StudentInfo student) {
        Map<String, List<GradeInfo>> bySubject = grades.ofStudent(student.id()).stream()
                .collect(Collectors.groupingBy(GradeInfo::subjectName, () -> new TreeMap<>(Alphabet.POLISH), Collectors.toList()));
        Grid<Map.Entry<String, List<GradeInfo>>> grid = Ui.grid(List.copyOf(bySubject.entrySet()));
        grid.addColumn(Map.Entry::getKey).setHeader("Przedmiot");
        grid.addComponentColumn(row -> {
            Div badges = new Div();
            badges.addClassName("badges");
            row.getValue().forEach(grade -> badges.add(Ui.badge(grade)));
            return badges;
        }).setHeader("Oceny").setFlexGrow(2);
        grid.addColumn(row -> Ui.average(row.getValue())).setHeader("Średnia ważona");
        grid.setItemDetailsRenderer(new ComponentRenderer<>(row -> {
            Div details = new Div();
            details.addClassName("details");
            row.getValue().forEach(grade -> details.add(new Paragraph(grade.createdAt().toLocalDate() + ": "
                    + grade.value().getLabel() + ", waga " + grade.weight()
                    + (grade.comment() == null || grade.comment().isBlank() ? "" : ", " + grade.comment())
                    + " (" + grade.teacherName() + ")")));
            return details;
        }));
        return grid;
    }

    private Grid<AttendanceInfo> attendance(StudentInfo student) {
        Grid<AttendanceInfo> grid = Ui.grid(attendance.ofStudent(student.id()));
        grid.setAllRowsVisible(false);
        grid.addColumn(AttendanceInfo::date).setHeader("Data").setSortable(true);
        grid.addColumn(AttendanceInfo::subjectName).setHeader("Przedmiot")
                .setComparator(Comparator.comparing(AttendanceInfo::subjectName, Alphabet.POLISH));
        grid.addComponentColumn(entry -> Ui.badge(entry.status())).setHeader("Status");
        return grid;
    }

    private Grid<HomeworkInfo> homework(Long classId) {
        Grid<HomeworkInfo> grid = Ui.grid(homework.ofClass(classId));
        grid.addColumn(HomeworkInfo::deadline).setHeader("Termin").setSortable(true);
        grid.addColumn(HomeworkInfo::subjectName).setHeader("Przedmiot");
        grid.addColumn(HomeworkInfo::description).setHeader("Treść").setFlexGrow(3);
        return grid;
    }

    private Grid<NoteInfo> notes(StudentInfo student) {
        Grid<NoteInfo> grid = Ui.grid(notes.ofStudent(student.id()));
        grid.addColumn(note -> note.createdAt().toLocalDate()).setHeader("Data");
        grid.addColumn(NoteInfo::teacherName).setHeader("Nauczyciel");
        grid.addColumn(note -> note.type().getLabel()).setHeader("Typ");
        grid.addColumn(NoteInfo::content).setHeader("Treść").setFlexGrow(3);
        return grid;
    }
}
