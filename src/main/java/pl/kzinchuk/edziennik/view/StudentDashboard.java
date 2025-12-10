package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.service.*;

public class StudentDashboard extends VerticalLayout {

    private final LessonService lessonService;
    private final GradeService gradeService;
    private final AttendanceService attendanceService;
    private final HomeworkService homeworkService;
    private final NoteService noteService;
    private final StudentService studentService; // Potrzebny do bezpiecznego pobrania ID klasy

    private final Student student;

    public StudentDashboard(Student student,
                            LessonService lessonService,
                            GradeService gradeService,
                            AttendanceService attendanceService,
                            HomeworkService homeworkService,
                            NoteService noteService) {
        this.student = student;
        this.lessonService = lessonService;
        this.gradeService = gradeService;
        this.attendanceService = attendanceService;
        this.homeworkService = homeworkService;
        this.noteService = noteService;

        // UWAGA: Musimy "ręcznie" dostać studentService,
        // ponieważ ten komponent nie jest zarządzany przez Springa (tworzymy go przez 'new').
        // Pobieramy go z kontekstu aplikacji lub przekazujemy w konstruktorze.
        // Żeby nie zmieniać konstruktorów w ParentView/StudentView, użyjemy helpera Vaadina:
        this.studentService = com.vaadin.flow.server.VaadinServlet.getCurrent().getServletContext()
                .getAttribute(org.springframework.web.context.WebApplicationContext.class.getName()) != null
                ? ((org.springframework.web.context.WebApplicationContext) com.vaadin.flow.server.VaadinServlet.getCurrent().getServletContext()
                .getAttribute(org.springframework.web.context.WebApplicationContext.class.getName()))
                .getBean(StudentService.class)
                : null;
        // Powyższe to "brzydkie" obejście, jeśli nie chcemy zmieniać sygnatury konstruktora.
        // ALE: Lepiej zmienić sygnaturę konstruktora, to czystsze rozwiązanie. Zróbmy to poprawnie poniżej.
    }

    // --- POPRAWNY KONSTRUKTOR (Zmieniony) ---
    public StudentDashboard(Student student,
                            LessonService lessonService,
                            GradeService gradeService,
                            AttendanceService attendanceService,
                            HomeworkService homeworkService,
                            NoteService noteService,
                            StudentService studentService) { // Dodany parametr
        this.student = student;
        this.lessonService = lessonService;
        this.gradeService = gradeService;
        this.attendanceService = attendanceService;
        this.homeworkService = homeworkService;
        this.noteService = noteService;
        this.studentService = studentService;

        setSizeFull();
        setPadding(false);

        // Zakładki (Bez Planu Zajęć)
        Tab gradesTab = new Tab("Oceny");
        Tab attendanceTab = new Tab("Frekwencja");
        Tab homeworkTab = new Tab("Zadania");
        Tab notesTab = new Tab("Uwagi");
        Tabs tabs = new Tabs(gradesTab, attendanceTab, homeworkTab, notesTab);

        VerticalLayout content = new VerticalLayout();
        content.setSizeFull();

        tabs.addSelectedChangeListener(event -> {
            content.removeAll();
            if (event.getSelectedTab().equals(gradesTab)) {
                content.add(createGradesGrid());
            } else if (event.getSelectedTab().equals(attendanceTab)) {
                content.add(createAttendanceGrid());
            } else if (event.getSelectedTab().equals(homeworkTab)) {
                content.add(createHomeworkGrid());
            } else if (event.getSelectedTab().equals(notesTab)) {
                content.add(createNotesGrid());
            }
        });

        // Domyślny widok
        content.add(createGradesGrid());

        add(tabs, content);
    }

    // --- 1. OCENY ---
    private Component createGradesGrid() {
        Grid<Grade> grid = new Grid<>(Grade.class, false);
        grid.setItems(gradeService.getGradesForStudent(student.getId()));

        grid.addColumn(g -> g.getSubject().getName()).setHeader("Przedmiot").setSortable(true);
        grid.addColumn(g -> g.getValue().toString()).setHeader("Ocena");
        grid.addColumn(Grade::getWeight).setHeader("Waga");
        grid.addColumn(Grade::getComment).setHeader("Opis");
        grid.addColumn(g -> g.getCreatedAt().toLocalDate()).setHeader("Data");

        return grid;
    }

    // --- 2. FREKWENCJA ---
    private Component createAttendanceGrid() {
        Grid<Attendance> grid = new Grid<>(Attendance.class, false);
        grid.setItems(attendanceService.getStudentAttendance(student.getId()));

        grid.addColumn(Attendance::getDate).setHeader("Data").setSortable(true);
        grid.addColumn(a -> a.getSubject().getName()).setHeader("Przedmiot");
        grid.addColumn(Attendance::getStatus).setHeader("Status");

        grid.addComponentColumn(a -> {
            Span s = new Span(a.getStatus().toString());
            if (a.getStatus() == AttendanceStatus.ABSENT) s.getStyle().set("color", "red");
            else if (a.getStatus() == AttendanceStatus.LATE) s.getStyle().set("color", "orange");
            else s.getStyle().set("color", "green");
            return s;
        }).setHeader("Status (Wizualnie)");

        return grid;
    }

    // --- 3. ZADANIA (NAPRAWIONE) ---
    private Component createHomeworkGrid() {
        // Używamy studentService do pobrania ID klasy (bezpiecznie, w transakcji)
        Long classId = studentService.getStudentClassId(student.getId());

        if (classId == null) {
            return new H4("Brak przypisanej klasy.");
        }

        Grid<Homework> grid = new Grid<>(Homework.class, false);
        grid.setItems(homeworkService.getHomeworkForClass(classId));

        grid.addColumn(Homework::getDeadline).setHeader("Termin").setSortable(true);
        grid.addColumn(h -> h.getSubject().getName()).setHeader("Przedmiot");
        grid.addColumn(Homework::getDescription).setHeader("Treść");

        return grid;
    }

    // --- 4. UWAGI ---
    private Component createNotesGrid() {
        Grid<Note> grid = new Grid<>(Note.class, false);
        grid.setItems(noteService.getNotesByStudent(student.getId()));

        grid.addColumn(n -> n.getCreatedAt().toLocalDate()).setHeader("Data");
        grid.addColumn(n -> n.getTeacher().getUser().getLastName()).setHeader("Nauczyciel");
        grid.addColumn(Note::getContent).setHeader("Treść");
        grid.addColumn(Note::getType).setHeader("Typ");

        return grid;
    }
}