package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.dto.CreateLessonRequest;
import pl.kzinchuk.edziennik.model.*;
import pl.kzinchuk.edziennik.security.SecurityService;
import pl.kzinchuk.edziennik.service.LessonService;
import pl.kzinchuk.edziennik.service.SchoolClassService;
import pl.kzinchuk.edziennik.service.SubjectService;
import pl.kzinchuk.edziennik.service.TeacherService;
import pl.kzinchuk.edziennik.service.UserService;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Route(value = "timetable", layout = MainLayout.class)
@PageTitle("Plan Zajęć")
@PermitAll
public class TimetableView extends VerticalLayout {

    private final LessonService lessonService;
    private final SchoolClassService classService;
    private final SubjectService subjectService;
    private final TeacherService teacherService;
    private final SecurityService securityService;
    private final UserService userService;

    private final HorizontalLayout timetableContainer = new HorizontalLayout();
    private final ComboBox<SchoolClass> classSelector = new ComboBox<>("Wybierz klasę do edycji");

    private User currentUser;
    private SchoolClass currentViewClass;
    private Teacher currentViewTeacher;

    public TimetableView(LessonService lessonService, SchoolClassService classService,
                         SubjectService subjectService, TeacherService teacherService,
                         SecurityService securityService, UserService userService) {
        this.lessonService = lessonService;
        this.classService = classService;
        this.subjectService = subjectService;
        this.teacherService = teacherService;
        this.securityService = securityService;
        this.userService = userService;

        setSizeFull();
        setSpacing(true);

        currentUser = securityService.getAuthenticatedUser().orElseThrow();
        buildHeader();

        timetableContainer.setSizeFull();
        timetableContainer.setSpacing(true);
        add(timetableContainer);

        initData();
    }

    private void buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.BASELINE);

        if (currentUser.getRole() == User.Role.ADMIN) {
            classSelector.setItems(classService.getAllClasses());
            classSelector.setItemLabelGenerator(SchoolClass::getName);
            classSelector.addValueChangeListener(e -> {
                if (e.getValue() != null) {
                    currentViewClass = e.getValue();
                    currentViewTeacher = null;
                    refreshTimetable();
                }
            });
            header.add(classSelector);
        } else if (currentUser.getRole() == User.Role.TEACHER) {
            header.add(new H3("Twój plan zajęć"));
        } else {
            header.add(new H3("Plan zajęć"));
        }
        add(header);
    }

    private void initData() {
        if (currentUser.getRole() == User.Role.ADMIN) {
            Notification.show("Wybierz klasę, aby zarządzać planem.", 3000, Notification.Position.MIDDLE);
        } else if (currentUser.getRole() == User.Role.TEACHER) {
            currentViewTeacher = userService.getTeacherProfile(currentUser.getId());
            refreshTimetable();
        } else if (currentUser.getRole() == User.Role.STUDENT) {
            Student student = userService.getStudentProfile(currentUser.getId());
            if (student != null && student.getSchoolClass() != null) {
                currentViewClass = student.getSchoolClass();
                refreshTimetable();
            } else {
                add(new H4("Nie jesteś przypisany do żadnej klasy."));
            }
        } else if (currentUser.getRole() == User.Role.PARENT) {
            Parent parent = userService.getParentProfile(currentUser.getId());
            if (parent != null && !parent.getChildren().isEmpty()) {
                Student firstChild = parent.getChildren().iterator().next();
                if (firstChild.getSchoolClass() != null) {
                    currentViewClass = firstChild.getSchoolClass();
                    add(new H4("Plan zajęć: " + firstChild.getUser().getFirstName()));
                    refreshTimetable();
                }
            } else {
                add(new H4("Brak przypisanych dzieci lub klasy."));
            }
        }
    }

    private void refreshTimetable() {
        timetableContainer.removeAll();

        List<Lesson> lessons;
        if (currentViewTeacher != null) {
            lessons = lessonService.getTimetableForTeacher(currentViewTeacher.getId());
        } else if (currentViewClass != null) {
            lessons = lessonService.getTimetableForClass(currentViewClass.getId());
        } else {
            return;
        }

        for (int i = 1; i <= 5; i++) {
            DayOfWeek day = DayOfWeek.of(i);
            List<Lesson> dailyLessons = lessons.stream()
                    .filter(l -> l.getDayOfWeek() == day)
                    .collect(Collectors.toList());
            timetableContainer.add(createDayColumn(day, dailyLessons));
        }
    }

    private VerticalLayout createDayColumn(DayOfWeek day, List<Lesson> lessons) {
        VerticalLayout column = new VerticalLayout();
        column.setSpacing(true);
        column.setPadding(false);
        column.setWidth("20%");
        column.getStyle().set("border-right", "1px solid #e0e0e0");

        String plDayName = day.getDisplayName(TextStyle.FULL, new Locale("pl", "PL"));
        H4 dayHeader = new H4(plDayName.substring(0, 1).toUpperCase() + plDayName.substring(1));
        dayHeader.getStyle().set("text-align", "center").set("width", "100%").set("background-color", "#f5f5f5").set("padding", "10px 0");
        column.add(dayHeader);

        for (Lesson lesson : lessons) {
            column.add(createLessonCard(lesson));
        }

        if (currentUser.getRole() == User.Role.ADMIN && currentViewClass != null) {
            Button addBtn = new Button("Dodaj", VaadinIcon.PLUS.create());
            addBtn.setWidthFull();
            addBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            // Przekazujemy null jako lekcję do edycji -> tryb dodawania
            addBtn.addClickListener(e -> openLessonDialog(day, null));
            column.add(addBtn);
        }

        return column;
    }

    private Component createLessonCard(Lesson lesson) {
        Div card = new Div();
        card.getStyle()
                .set("background-color", "#ffffff")
                .set("border", "1px solid #ddd")
                .set("border-left", "5px solid #2c3e50")
                .set("border-radius", "5px")
                .set("padding", "10px")
                .set("width", "100%")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.1)")
                .set("position", "relative"); // Dla pozycjonowania przycisków

        Span time = new Span(lesson.getStartTime() + " - " + lesson.getEndTime());
        time.getStyle().set("font-size", "0.8em").set("color", "#666").set("display", "block");

        String subjectName = (lesson.getSubject() != null) ? lesson.getSubject().getName() : "Inne";
        Span subject = new Span(subjectName);
        subject.getStyle().set("font-weight", "bold").set("font-size", "1.1em").set("display", "block");

        Span info = new Span();
        info.getStyle().set("font-size", "0.9em").set("color", "#444");

        if (currentUser.getRole() == User.Role.TEACHER) {
            info.setText(lesson.getSchoolClass().getName() + " (s. " + lesson.getClassroom() + ")");
        } else {
            String teacherName = lesson.getTeacher().getUser().getFirstName().charAt(0) + ". " + lesson.getTeacher().getUser().getLastName();
            info.setText(teacherName + " (s. " + lesson.getClassroom() + ")");
        }

        card.add(time, subject, info);

        // PRZYCISKI EDYCJI I USUWANIA (Dla Admina)
        if (currentUser.getRole() == User.Role.ADMIN) {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("position", "absolute").set("top", "5px").set("right", "5px");
            actions.setSpacing(false);

            Button editBtn = new Button(VaadinIcon.PENCIL.create(), e ->
                    openLessonDialog(lesson.getDayOfWeek(), lesson)); // Tryb edycji
            editBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY_INLINE);
            editBtn.getStyle().set("color", "blue").set("margin-right", "8px");

            Button deleteBtn = new Button(VaadinIcon.CLOSE_SMALL.create(), e -> {
                lessonService.deleteLesson(lesson.getId());
                refreshTimetable();
                Notification.show("Usunięto lekcję");
            });
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY_INLINE);
            deleteBtn.getStyle().set("color", "red");

            actions.add(editBtn, deleteBtn);
            card.add(actions);
        }

        return card;
    }

    // --- OKNO DODAWANIA / EDYCJI LEKCJI ---
    private void openLessonDialog(DayOfWeek day, Lesson lessonToEdit) {
        boolean isEditMode = (lessonToEdit != null);
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(isEditMode ? "Edytuj lekcję" : "Dodaj lekcję: " + day.getDisplayName(TextStyle.FULL, new Locale("pl", "PL")));

        ComboBox<String> timeSlotCombo = new ComboBox<>("Wybierz godzinę lekcyjną");
        timeSlotCombo.setItems(
                "08:00 - 08:45", "08:55 - 09:40", "09:50 - 10:35",
                "10:45 - 11:30", "11:45 - 12:30", "12:40 - 13:25",
                "13:35 - 14:20", "14:25 - 15:10"
        );

        TimePicker startPicker = new TimePicker("Start");
        TimePicker endPicker = new TimePicker("Koniec");

        // Wypełnianie danymi przy edycji
        if (isEditMode) {
            startPicker.setValue(lessonToEdit.getStartTime());
            endPicker.setValue(lessonToEdit.getEndTime());
        }

        timeSlotCombo.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                String[] parts = e.getValue().split(" - ");
                startPicker.setValue(LocalTime.parse(parts[0]));
                endPicker.setValue(LocalTime.parse(parts[1]));
            }
        });

        ComboBox<Subject> subjectCombo = new ComboBox<>("Przedmiot");
        subjectCombo.setItems(subjectService.getAllSubjects());
        subjectCombo.setItemLabelGenerator(Subject::getName);
        if (isEditMode && lessonToEdit.getSubject() != null) {
            subjectCombo.setValue(lessonToEdit.getSubject());
        }

        ComboBox<Teacher> teacherCombo = new ComboBox<>("Nauczyciel");
        teacherCombo.setItems(teacherService.getAllTeachers());
        teacherCombo.setItemLabelGenerator(t -> t.getUser().getFirstName() + " " + t.getUser().getLastName());
        if (isEditMode) {
            teacherCombo.setValue(lessonToEdit.getTeacher());
        }

        TextField classroomField = new TextField("Sala (np. 12)");
        if (isEditMode) {
            classroomField.setValue(lessonToEdit.getClassroom());
        }

        Button saveButton = new Button("Zapisz", e -> {
            try {
                if (startPicker.getValue() == null || endPicker.getValue() == null || teacherCombo.getValue() == null) {
                    Notification.show("Uzupełnij godzinę i nauczyciela");
                    return;
                }

                CreateLessonRequest req = new CreateLessonRequest();
                req.setClassId(currentViewClass.getId());
                req.setDayOfWeek(day.name());
                req.setStartTime(startPicker.getValue());
                req.setEndTime(endPicker.getValue());
                req.setTeacherId(teacherCombo.getValue().getId());
                req.setClassroom(classroomField.getValue());

                if (subjectCombo.getValue() != null) {
                    req.setSubjectId(subjectCombo.getValue().getId());
                } else {
                    req.setSubjectId(null);
                }

                if (isEditMode) {
                    lessonService.updateLesson(lessonToEdit.getId(), req);
                    Notification.show("Zaktualizowano lekcję");
                } else {
                    lessonService.addLesson(req);
                    Notification.show("Dodano lekcję");
                }

                refreshTimetable();
                dialog.close();
            } catch (Exception ex) {
                Notification.show("Błąd: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        VerticalLayout layout = new VerticalLayout(timeSlotCombo,
                new HorizontalLayout(startPicker, endPicker),
                subjectCombo, teacherCombo, classroomField);
        layout.setPadding(false);

        dialog.add(layout);
        dialog.getFooter().add(new Button("Anuluj", e -> dialog.close()), saveButton);
        dialog.open();
    }
}