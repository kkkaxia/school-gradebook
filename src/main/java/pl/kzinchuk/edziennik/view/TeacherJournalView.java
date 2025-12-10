package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.CreateGradeRequest;
import pl.kzinchuk.edziennik.dto.CreateHomeworkRequest;
import pl.kzinchuk.edziennik.dto.CreateNoteRequest;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.*;

import java.time.LocalDate;
import java.util.List;

@Route(value = "teacher/journal", layout = MainLayout.class)
@PageTitle("Dziennik Lekcyjny")
@RolesAllowed("TEACHER")
public class TeacherJournalView extends VerticalLayout {

    private final SchoolClassService classService;
    private final GradeService gradeService;
    private final HomeworkService homeworkService;
    private final NoteService noteService;
    private final AttendanceService attendanceService; // <--- NOWY SERWIS
    private final SecurityService securityService;
    private final UserService userService;
    private final StudentService studentService;

    // Elementy interfejsu
    private final ComboBox<SchoolClass> classSelect = new ComboBox<>("Wybierz klasę");
    private final ComboBox<Subject> subjectSelect = new ComboBox<>("Wybierz przedmiot");
    private final VerticalLayout contentContainer = new VerticalLayout();

    // Zakładki
    private final Tab gradesTab = new Tab("Oceny");
    private final Tab attendanceTab = new Tab("Frekwencja"); // <--- NOWA ZAKŁADKA
    private final Tab homeworkTab = new Tab("Zadania Domowe");
    private final Tab notesTab = new Tab("Uwagi");
    private final Tabs tabs = new Tabs(gradesTab, attendanceTab, homeworkTab, notesTab);

    // Stan widoku
    private Teacher currentTeacher;
    private SchoolClass selectedClass;
    private Subject selectedSubject;

    // Do frekwencji: data
    private DatePicker attendanceDate = new DatePicker("Data");

    public TeacherJournalView(SchoolClassService classService,
                              GradeService gradeService,
                              HomeworkService homeworkService,
                              NoteService noteService,
                              AttendanceService attendanceService,
                              SecurityService securityService,
                              UserService userService,
                              StudentService studentService) {
        this.classService = classService;
        this.gradeService = gradeService;
        this.homeworkService = homeworkService;
        this.noteService = noteService;
        this.attendanceService = attendanceService;
        this.securityService = securityService;
        this.userService = userService;
        this.studentService = studentService;

        setSizeFull();
        setSpacing(true);

        loadTeacherProfile();
        buildHeader();

        contentContainer.setSizeFull();
        contentContainer.setPadding(false);

        tabs.addSelectedChangeListener(event -> refreshCurrentView());

        add(new HorizontalLayout(classSelect, subjectSelect), tabs, contentContainer);
    }

    private void loadTeacherProfile() {
        var user = securityService.getAuthenticatedUser().orElseThrow();
        currentTeacher = userService.getTeacherProfile(user.getId());
    }

    private void buildHeader() {
        classSelect.setItems(classService.getAllClasses());
        classSelect.setItemLabelGenerator(SchoolClass::getName);
        classSelect.setWidth("200px");

        subjectSelect.setItems(currentTeacher.getSubjects());
        subjectSelect.setItemLabelGenerator(Subject::getName);
        subjectSelect.setWidth("250px");

        classSelect.addValueChangeListener(e -> {
            selectedClass = e.getValue();
            refreshCurrentView();
        });

        subjectSelect.addValueChangeListener(e -> {
            selectedSubject = e.getValue();
            refreshCurrentView();
        });

        // Konfiguracja daty frekwencji (domyślnie dzisiaj)
        attendanceDate.setValue(LocalDate.now());
        attendanceDate.addValueChangeListener(e -> {
            if (tabs.getSelectedTab().equals(attendanceTab)) {
                showAttendanceView(); // Odśwież widok po zmianie daty
            }
        });
    }

    private void refreshCurrentView() {
        contentContainer.removeAll();

        if (selectedClass == null || selectedSubject == null) {
            contentContainer.add(new Span("Wybierz klasę i przedmiot, aby rozpocząć."));
            return;
        }

        if (tabs.getSelectedTab().equals(gradesTab)) {
            showGradesView();
        } else if (tabs.getSelectedTab().equals(attendanceTab)) {
            showAttendanceView();
        } else if (tabs.getSelectedTab().equals(homeworkTab)) {
            showHomeworkView();
        } else if (tabs.getSelectedTab().equals(notesTab)) {
            showNotesView();
        }
    }

    // ================== ZAKŁADKA 1: OCENY ==================
    private void showGradesView() {
        contentContainer.removeAll();

        Grid<Student> grid = new Grid<>(Student.class, false);
        List<Student> students = studentService.getStudentsByClassId(selectedClass.getId());
        grid.setItems(students);

        grid.addColumn(s -> s.getUser().getFirstName() + " " + s.getUser().getLastName())
                .setHeader("Uczeń")
                .setWidth("200px")
                .setFlexGrow(0);

        grid.addComponentColumn(student -> {
            List<Grade> grades = gradeService.getGradesForStudentAndSubject(student.getId(), selectedSubject.getId());
            FlexLayout layout = new FlexLayout();
            layout.setFlexWrap(FlexLayout.FlexWrap.WRAP);
            layout.getStyle().set("gap", "5px");

            for (Grade grade : grades) {
                Span badge = new Span(grade.getValue().toString());
                badge.getElement().getThemeList().add("badge " + getBadgeColor(grade.getValue()));
                badge.setTitle("Waga: " + grade.getWeight() + ", Opis: " + grade.getComment());

                badge.getStyle().set("cursor", "pointer");
                badge.addClickListener(e -> openEditGradeDialog(grade));

                layout.add(badge);
            }
            return layout;
        }).setHeader("Oceny").setAutoWidth(true);

        grid.addComponentColumn(student -> {
            Button addBtn = new Button(VaadinIcon.PLUS.create(), e -> openAddGradeDialog(student));
            addBtn.addThemeVariants(ButtonVariant.LUMO_SMALL);
            return addBtn;
        }).setHeader("Dodaj").setWidth("100px").setFlexGrow(0);

        contentContainer.add(grid);
    }

    // ... (metody openAddGradeDialog, openEditGradeDialog, getBadgeColor BEZ ZMIAN) ...
    // Skopiuj je z poprzedniej wersji lub zostaw jeśli edytujesz plik ręcznie.
    // Dla kompletności pliku podaję je skrótowo, ale w Twoim projekcie muszą być pełne.

    private void openAddGradeDialog(Student student) {
        // ... (kod bez zmian)
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Nowa ocena: " + student.getUser().getFirstName());
        ComboBox<GradeValue> valueSelect = new ComboBox<>("Ocena");
        valueSelect.setItems(GradeValue.values());
        IntegerField weightField = new IntegerField("Waga");
        weightField.setValue(1); weightField.setMin(1); weightField.setMax(10); weightField.setStepButtonsVisible(true);
        TextField commentField = new TextField("Komentarz");
        Button saveButton = new Button("Wystaw", e -> {
            try {
                CreateGradeRequest req = new CreateGradeRequest();
                req.setStudentId(student.getId());
                req.setSubjectId(selectedSubject.getId());
                req.setTeacherId(currentTeacher.getId());
                req.setValue(valueSelect.getValue());
                req.setWeight(weightField.getValue());
                req.setComment(commentField.getValue());
                gradeService.addGrade(req);
                Notification.show("Wystawiono ocenę");
                dialog.close();
                showGradesView();
            } catch (Exception ex) { Notification.show("Błąd: " + ex.getMessage()); }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(valueSelect, weightField, commentField));
        dialog.getFooter().add(new Button("Anuluj", e -> dialog.close()), saveButton);
        dialog.open();
    }

    private void openEditGradeDialog(Grade grade) {
        // ... (kod bez zmian - taki jak w poprzedniej odpowiedzi)
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edytuj ocenę");
        ComboBox<GradeValue> valueSelect = new ComboBox<>("Ocena");
        valueSelect.setItems(GradeValue.values()); valueSelect.setValue(grade.getValue());
        IntegerField weightField = new IntegerField("Waga");
        weightField.setMin(1); weightField.setMax(10); weightField.setStepButtonsVisible(true); weightField.setValue(grade.getWeight());
        TextField commentField = new TextField("Komentarz");
        commentField.setValue(grade.getComment() != null ? grade.getComment() : "");
        Button saveButton = new Button("Zapisz", e -> {
            try {
                CreateGradeRequest req = new CreateGradeRequest();
                req.setStudentId(grade.getStudent().getId());
                req.setSubjectId(grade.getSubject().getId());
                req.setTeacherId(grade.getTeacher().getId());
                req.setValue(valueSelect.getValue());
                req.setWeight(weightField.getValue());
                req.setComment(commentField.getValue());
                gradeService.updateGrade(grade.getId(), req);
                Notification.show("Zaktualizowano");
                dialog.close();
                showGradesView();
            } catch (Exception ex) { Notification.show("Błąd: " + ex.getMessage()); }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button deleteButton = new Button("Usuń", e -> {
            gradeService.deleteGrade(grade.getId());
            Notification.show("Usunięto");
            dialog.close();
            showGradesView();
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        dialog.add(new VerticalLayout(valueSelect, weightField, commentField));
        HorizontalLayout footer = new HorizontalLayout(deleteButton, new Button("Anuluj", e -> dialog.close()), saveButton);
        footer.setJustifyContentMode(JustifyContentMode.BETWEEN); footer.setWidthFull();
        dialog.getFooter().add(footer);
        dialog.open();
    }

    private String getBadgeColor(GradeValue value) {
        String s = value.name();
        if (s.contains("ONE") || s.contains("TWO")) return "error";
        if (s.contains("THREE")) return "contrast";
        return "success";
    }

    // ================== NOWOŚĆ: ZAKŁADKA FREKWENCJA ==================
    private void showAttendanceView() {
        contentContainer.removeAll();

        // Dodajemy pasek z wyborem daty na górze widoku frekwencji
        HorizontalLayout dateBar = new HorizontalLayout(attendanceDate);
        dateBar.setAlignItems(FlexComponent.Alignment.BASELINE);

        Grid<Student> grid = new Grid<>(Student.class, false);
        List<Student> students = studentService.getStudentsByClassId(selectedClass.getId());
        grid.setItems(students);

        grid.addColumn(s -> s.getUser().getFirstName() + " " + s.getUser().getLastName())
                .setHeader("Uczeń")
                .setWidth("200px")
                .setFlexGrow(0);

        // KOLUMNA Z RADIO BUTTONAMI
        grid.addComponentColumn(student -> {
            RadioButtonGroup<AttendanceStatus> radioGroup = new RadioButtonGroup<>();
            radioGroup.setItems(AttendanceStatus.values());
            radioGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL); // Pionowo, żeby się mieściły, lub poziomo jeśli szeroki ekran
            // Opcjonalnie poziomo: radioGroup.removeThemeVariants(RadioGroupVariant.LUMO_VERTICAL);

            // 1. Ustawiamy aktualną wartość z bazy
            AttendanceStatus status = attendanceService.getStatus(student.getId(), selectedSubject.getId(), attendanceDate.getValue());
            radioGroup.setValue(status);

            // 2. Listener: Zapisz od razu po kliknięciu
            radioGroup.addValueChangeListener(e -> {
                if (e.getValue() != null) {
                    attendanceService.saveOrUpdateAttendance(
                            student.getId(),
                            selectedSubject.getId(),
                            currentTeacher.getId(),
                            attendanceDate.getValue(),
                            e.getValue()
                    );
                    Notification.show("Zapisano: " + e.getValue(), 1000, Notification.Position.BOTTOM_END);
                }
            });

            return radioGroup;
        }).setHeader("Status Obecności").setAutoWidth(true);

        contentContainer.add(dateBar, grid);
    }

    // ================== ZAKŁADKA 3: ZADANIA DOMOWE ==================
    // ... (kod showHomeworkView i openAddHomeworkDialog bez zmian) ...
    private void showHomeworkView() {
        Button addBtn = new Button("Zadaj nowe", VaadinIcon.PLUS.create(), e -> openHomeworkDialog(null));
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Grid<Homework> grid = new Grid<>(Homework.class, false);
        grid.setItems(homeworkService.getHomeworksByClassAndSubject(selectedClass.getId(), selectedSubject.getId()));
        grid.addColumn(Homework::getDeadline).setHeader("Termin oddania");
        grid.addColumn(Homework::getDescription).setHeader("Treść zadania").setAutoWidth(true);
        grid.addComponentColumn(hw -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openHomeworkDialog(hw));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                homeworkService.deleteHomework(hw.getId()); showHomeworkView(); Notification.show("Usunięto");
            });
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje").setFlexGrow(0).setWidth("150px");
        contentContainer.add(addBtn, grid);
    }

    private void openHomeworkDialog(Homework homeworkToEdit) {
        boolean isEdit = (homeworkToEdit != null);
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isEdit ? "Edytuj Zadanie" : "Nowe Zadanie Domowe");
        TextArea descField = new TextArea("Treść"); descField.setWidthFull();
        DatePicker deadlinePicker = new DatePicker("Termin");
        if (isEdit) { descField.setValue(homeworkToEdit.getDescription()); deadlinePicker.setValue(homeworkToEdit.getDeadline()); }
        Button saveButton = new Button(isEdit ? "Zapisz zmiany" : "Zadaj", e -> {
            try {
                CreateHomeworkRequest req = new CreateHomeworkRequest();
                req.setClassId(selectedClass.getId()); req.setSubjectId(selectedSubject.getId()); req.setTeacherId(currentTeacher.getId());
                req.setDescription(descField.getValue()); req.setDeadline(deadlinePicker.getValue());
                if (isEdit) { homeworkService.updateHomework(homeworkToEdit.getId(), req); Notification.show("Zaktualizowano"); }
                else { homeworkService.addHomework(req); Notification.show("Dodano"); }
                dialog.close(); showHomeworkView();
            } catch (Exception ex) { Notification.show("Błąd: " + ex.getMessage()); }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(descField, deadlinePicker));
        dialog.getFooter().add(new Button("Anuluj", e -> dialog.close()), saveButton);
        dialog.open();
    }

    // ================== ZAKŁADKA 4: UWAGI ==================
    // ... (kod showNotesView i openNoteDialog bez zmian) ...
    private void showNotesView() {
        com.vaadin.flow.component.splitlayout.SplitLayout splitLayout = new com.vaadin.flow.component.splitlayout.SplitLayout();
        splitLayout.setSizeFull();
        Grid<Student> studentGrid = new Grid<>(Student.class, false);
        List<Student> students = studentService.getStudentsByClassId(selectedClass.getId());
        studentGrid.setItems(students);
        studentGrid.addColumn(s -> s.getUser().getFirstName() + " " + s.getUser().getLastName()).setHeader("Uczeń");
        VerticalLayout notesLayout = new VerticalLayout(); notesLayout.setSizeFull();
        Span selectedStudentLabel = new Span("Wybierz ucznia, aby zobaczyć uwagi"); selectedStudentLabel.getStyle().set("font-weight", "bold");
        Grid<Note> noteGrid = new Grid<>(Note.class, false);
        noteGrid.addColumn(note -> note.getCreatedAt().toLocalDate()).setHeader("Data").setAutoWidth(true);
        noteGrid.addColumn(Note::getContent).setHeader("Treść");
        noteGrid.addColumn(Note::getType).setHeader("Typ").setAutoWidth(true);
        noteGrid.addColumn(note -> note.getTeacher().getUser().getLastName()).setHeader("Nauczyciel").setAutoWidth(true);
        noteGrid.addComponentColumn(note -> {
            Button editBtn = new Button(VaadinIcon.EDIT.create(), e -> openNoteDialog(note.getStudent(), note, () -> noteGrid.setItems(noteService.getNotesByStudent(note.getStudent().getId()))));
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            Button deleteBtn = new Button(VaadinIcon.TRASH.create(), e -> {
                noteService.deleteNote(note.getId()); noteGrid.setItems(noteService.getNotesByStudent(note.getStudent().getId())); Notification.show("Usunięto");
            });
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            return new HorizontalLayout(editBtn, deleteBtn);
        }).setHeader("Akcje");
        noteGrid.setVisible(false); notesLayout.add(selectedStudentLabel, noteGrid);
        studentGrid.asSingleSelect().addValueChangeListener(event -> {
            Student selected = event.getValue();
            if (selected != null) {
                selectedStudentLabel.setText("Uwagi: " + selected.getUser().getFirstName() + " " + selected.getUser().getLastName());
                noteGrid.setItems(noteService.getNotesByStudent(selected.getId())); noteGrid.setVisible(true);
            } else { selectedStudentLabel.setText("Wybierz ucznia"); noteGrid.setVisible(false); }
        });
        studentGrid.addComponentColumn(student -> {
            Button addNoteBtn = new Button(VaadinIcon.PLUS.create(), e -> openNoteDialog(student, null, () -> {
                if (student.equals(studentGrid.asSingleSelect().getValue())) noteGrid.setItems(noteService.getNotesByStudent(student.getId())); else studentGrid.select(student);
            }));
            return addNoteBtn;
        }).setHeader("Dodaj").setWidth("90px").setFlexGrow(0);
        splitLayout.addToPrimary(studentGrid); splitLayout.addToSecondary(notesLayout); splitLayout.setSplitterPosition(40);
        contentContainer.add(splitLayout);
    }

    private void openNoteDialog(Student student, Note noteToEdit, Runnable onSaveSuccess) {
        boolean isEdit = (noteToEdit != null);
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isEdit ? "Edytuj uwagę" : "Uwaga dla: " + student.getUser().getFirstName());
        TextArea contentField = new TextArea("Treść uwagi"); contentField.setWidthFull();
        ComboBox<NoteType> typeSelect = new ComboBox<>("Typ"); typeSelect.setItems(NoteType.values());
        if (isEdit) { contentField.setValue(noteToEdit.getContent()); typeSelect.setValue(noteToEdit.getType()); }
        Button saveButton = new Button(isEdit ? "Zapisz zmiany" : "Dodaj", e -> {
            try {
                CreateNoteRequest req = new CreateNoteRequest();
                req.setStudentId(student.getId()); req.setTeacherId(currentTeacher.getId());
                req.setContent(contentField.getValue()); req.setType(typeSelect.getValue());
                if (isEdit) { noteService.updateNote(noteToEdit.getId(), req); Notification.show("Zaktualizowano"); }
                else { noteService.addNote(req); Notification.show("Dodano"); }
                dialog.close(); if (onSaveSuccess != null) onSaveSuccess.run();
            } catch (Exception ex) { Notification.show("Błąd: " + ex.getMessage()); }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.add(new VerticalLayout(contentField, typeSelect));
        dialog.getFooter().add(new Button("Anuluj", e -> dialog.close()), saveButton);
        dialog.open();
    }
}