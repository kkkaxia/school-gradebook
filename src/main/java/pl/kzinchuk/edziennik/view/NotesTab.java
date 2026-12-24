package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.splitlayout.SplitLayout;
import com.vaadin.flow.component.textfield.TextArea;
import pl.kzinchuk.edziennik.dto.NoteInfo;
import pl.kzinchuk.edziennik.dto.NoteRequest;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.Teaching;
import pl.kzinchuk.edziennik.model.NoteType;
import pl.kzinchuk.edziennik.service.NoteService;
import pl.kzinchuk.edziennik.service.StudentService;

class NotesTab extends SplitLayout {

    private final Long teacherId;
    private final NoteService notes;
    private final Div details = new Div();

    NotesTab(Teaching teaching, Long teacherId, StudentService students, NoteService notes) {
        this.teacherId = teacherId;
        this.notes = notes;
        setWidthFull();
        Grid<StudentInfo> list = Ui.grid(students.ofClass(teaching.schoolClass().id()));
        list.addColumn(StudentInfo::fullName).setHeader("Uczeń");
        list.addSelectionListener(e -> show(e.getFirstSelectedItem().orElse(null)));
        details.addClassName("details");
        addToPrimary(list);
        addToSecondary(details);
        setSplitterPosition(35);
        show(null);
    }

    private void show(StudentInfo student) {
        details.removeAll();
        if (student == null) {
            details.add(new Paragraph("Wybierz ucznia, aby zobaczyć uwagi."));
            return;
        }
        Grid<NoteInfo> grid = Ui.grid(notes.ofStudent(student.id()));
        grid.addColumn(note -> note.createdAt().toLocalDate()).setHeader("Data");
        grid.addColumn(note -> note.type().getLabel()).setHeader("Typ");
        grid.addColumn(NoteInfo::content).setHeader("Treść").setFlexGrow(3);
        grid.addColumn(NoteInfo::teacherName).setHeader("Nauczyciel");
        grid.addComponentColumn(note -> note.teacherId().equals(teacherId)
                ? Ui.rowButtons(() -> edit(student, note), () -> Ui.confirmDelete("Usunąć uwagę?", () -> {
                    notes.delete(note.id());
                    show(student);
                })) : new Span()).setHeader("Akcje").setFlexGrow(0).setWidth("120px");
        details.add(Ui.primary("Nowa uwaga: " + student.fullName(), () -> edit(student, null)), grid);
    }

    private void edit(StudentInfo student, NoteInfo note) {
        TextArea content = new TextArea("Treść");
        ComboBox<NoteType> type = new ComboBox<>("Typ", NoteType.values());
        type.setItemLabelGenerator(NoteType::getLabel);
        if (note != null) {
            content.setValue(note.content());
            type.setValue(note.type());
        }
        Ui.form(note == null ? "Nowa uwaga: " + student.fullName() : "Zmiana uwagi", "Zapisano uwagę", () -> {
            NoteRequest request = new NoteRequest(student.id(), content.getValue(), type.getValue(), null);
            if (note == null) {
                notes.add(request);
            } else {
                notes.update(note.id(), request);
            }
            show(student);
        }, content, type);
    }
}
