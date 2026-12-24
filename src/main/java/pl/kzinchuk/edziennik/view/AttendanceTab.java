package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import pl.kzinchuk.edziennik.dto.AttendanceInfo;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.model.AttendanceStatus;
import pl.kzinchuk.edziennik.service.AttendanceService;
import pl.kzinchuk.edziennik.service.StudentService;

import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

class AttendanceTab extends Div {

    private final Teaching teaching;
    private final StudentService students;
    private final AttendanceService attendance;
    private final DatePicker date = new DatePicker("Dzień", LocalDate.now());
    private final Div list = new Div();

    AttendanceTab(Teaching teaching, StudentService students, AttendanceService attendance) {
        this.teaching = teaching;
        this.students = students;
        this.attendance = attendance;
        date.setLocale(Ui.POLISH);
        date.setMax(LocalDate.now());
        date.addValueChangeListener(e -> refresh());
        add(date, list);
        refresh();
    }

    private void refresh() {
        list.removeAll();
        LocalDate day = date.getValue();
        if (day == null) {
            return;
        }
        Map<Long, AttendanceStatus> marked = attendance
                .ofClass(teaching.schoolClass().id(), teaching.subject().id(), day).stream()
                .collect(Collectors.toMap(AttendanceInfo::studentId, AttendanceInfo::status));
        Grid<StudentInfo> grid = Ui.grid(students.ofClass(teaching.schoolClass().id()));
        grid.addColumn(StudentInfo::fullName).setHeader("Uczeń");
        grid.addComponentColumn(student -> {
            RadioButtonGroup<AttendanceStatus> status = new RadioButtonGroup<>();
            status.setItems(AttendanceStatus.values());
            status.setItemLabelGenerator(AttendanceStatus::getLabel);
            status.setAriaLabel("Obecność: " + student.fullName());
            status.setValue(marked.get(student.id()));
            status.addValueChangeListener(e -> Ui.run("Zapisano: " + e.getValue().getLabel(),
                    () -> attendance.mark(student.id(), teaching.subject().id(), day, e.getValue())));
            return status;
        }).setHeader("Obecność").setFlexGrow(3);
        list.add(grid);
    }
}
