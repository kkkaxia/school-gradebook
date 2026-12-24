package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import pl.kzinchuk.edziennik.dto.ClassInfo;
import pl.kzinchuk.edziennik.dto.LessonInfo;
import pl.kzinchuk.edziennik.dto.LessonRequest;
import pl.kzinchuk.edziennik.dto.StudentInfo;
import pl.kzinchuk.edziennik.dto.SubjectInfo;
import pl.kzinchuk.edziennik.dto.TeacherInfo;
import pl.kzinchuk.edziennik.security.LoggedUser;
import pl.kzinchuk.edziennik.service.AccountService;
import pl.kzinchuk.edziennik.service.ClassService;
import pl.kzinchuk.edziennik.service.LessonService;
import pl.kzinchuk.edziennik.service.ProfileService;
import pl.kzinchuk.edziennik.service.SubjectService;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.function.Function;

@Route(value = "timetable", layout = MainLayout.class)
@PageTitle("Plan zajęć | E-Dziennik")
@PermitAll
public class TimetableView extends VerticalLayout {

    private static final int SCHOOL_DAYS = 5;
    private static final int LESSON_MINUTES = 45;
    private static final List<LocalTime> BELLS = List.of(LocalTime.of(8, 0), LocalTime.of(8, 55), LocalTime.of(9, 50),
            LocalTime.of(10, 45), LocalTime.of(11, 45), LocalTime.of(12, 40), LocalTime.of(13, 35), LocalTime.of(14, 25));

    private final LessonService lessons;
    private final ClassService classes;
    private final SubjectService subjects;
    private final AccountService accounts;
    private final Div board = new Div();

    public TimetableView(LessonService lessons, ClassService classes, SubjectService subjects,
                         AccountService accounts, ProfileService profile) {
        this.lessons = lessons;
        this.classes = classes;
        this.subjects = subjects;
        this.accounts = accounts;
        board.addClassName("timetable");
        switch (LoggedUser.require().role()) {
            case ADMIN -> chooseClass();
            case TEACHER -> {
                add(new H3("Twój plan zajęć"));
                show(lessons.ofTeacher(profile.teacher().id()), LessonInfo::className, null);
            }
            case STUDENT -> showStudent(profile.student());
            case PARENT -> chooseChild(profile.children());
        }
        add(board);
    }

    private void chooseClass() {
        ComboBox<ClassInfo> choice = new ComboBox<>("Klasa", classes.visible());
        choice.setItemLabelGenerator(ClassInfo::name);
        choice.addValueChangeListener(e -> showEditable(e.getValue()));
        add(choice);
        choice.getListDataView().getItems().findFirst().ifPresent(choice::setValue);
    }

    private void chooseChild(List<StudentInfo> children) {
        ComboBox<StudentInfo> choice = new ComboBox<>("Dziecko", children);
        choice.setItemLabelGenerator(StudentInfo::fullName);
        Div title = new Div();
        add(choice, title);
        choice.addValueChangeListener(e -> {
            board.removeAll();
            if (e.getValue() != null && e.getValue().classId() != null) {
                show(lessons.ofClass(e.getValue().classId()), LessonInfo::teacherName, null);
            }
        });
        children.stream().findFirst().ifPresent(choice::setValue);
    }

    private void showStudent(StudentInfo student) {
        if (student.classId() == null) {
            add(new H3("Nie masz jeszcze przypisanej klasy."));
            return;
        }
        add(new H3("Plan zajęć klasy " + student.className()));
        show(lessons.ofClass(student.classId()), LessonInfo::teacherName, null);
    }

    private void showEditable(ClassInfo schoolClass) {
        board.removeAll();
        if (schoolClass != null) {
            show(lessons.ofClass(schoolClass.id()), LessonInfo::teacherName, schoolClass);
        }
    }

    /** One column per day. The weekend appears only when it has lessons. */
    private void show(List<LessonInfo> timetable, Function<LessonInfo, String> who, ClassInfo editedClass) {
        board.removeAll();
        for (DayOfWeek day : DayOfWeek.values()) {
            List<LessonInfo> today = timetable.stream().filter(l -> l.dayOfWeek() == day).toList();
            if (today.isEmpty() && day.getValue() > SCHOOL_DAYS) {
                continue;
            }
            Div column = new Div(new H4(day.getDisplayName(TextStyle.FULL_STANDALONE, Ui.POLISH)));
            column.addClassName("day");
            today.forEach(lesson -> column.add(card(lesson, who.apply(lesson), editedClass)));
            if (editedClass != null) {
                Button add = new Button("Dodaj", VaadinIcon.PLUS.create(), e -> edit(editedClass, day, null));
                add.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
                column.add(add);
            }
            board.add(column);
        }
    }

    private Div card(LessonInfo lesson, String who, ClassInfo editedClass) {
        Span time = new Span(lesson.startTime() + " - " + lesson.endTime());
        time.addClassName("time");
        Span subject = new Span(lesson.subjectName() == null ? "Inne zajęcia" : lesson.subjectName());
        subject.addClassName("subject");
        Div card = new Div(time, subject, new Span(who + (lesson.classroom() == null || lesson.classroom().isBlank()
                ? "" : ", s. " + lesson.classroom())));
        card.addClassName("lesson");
        if (editedClass != null) {
            card.add(Ui.rowButtons(() -> edit(editedClass, lesson.dayOfWeek(), lesson),
                    () -> Ui.confirmDelete("Usunąć lekcję?", () -> {
                        lessons.delete(lesson.id());
                        showEditable(editedClass);
                    })));
        }
        return card;
    }

    private void edit(ClassInfo schoolClass, DayOfWeek day, LessonInfo lesson) {
        TimePicker start = new TimePicker("Początek");
        TimePicker end = new TimePicker("Koniec");
        start.setLocale(Ui.POLISH);
        end.setLocale(Ui.POLISH);
        ComboBox<LocalTime> bell = new ComboBox<>("Godzina lekcyjna", BELLS);
        bell.setItemLabelGenerator(t -> (BELLS.indexOf(t) + 1) + ". " + t + " - " + t.plusMinutes(LESSON_MINUTES));
        bell.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                start.setValue(e.getValue());
                end.setValue(e.getValue().plusMinutes(LESSON_MINUTES));
            }
        });
        ComboBox<SubjectInfo> subject = new ComboBox<>("Przedmiot", subjects.all());
        subject.setItemLabelGenerator(SubjectInfo::name);
        subject.setClearButtonVisible(true);
        ComboBox<TeacherInfo> teacher = new ComboBox<>("Nauczyciel", accounts.teachers());
        teacher.setItemLabelGenerator(TeacherInfo::fullName);
        TextField classroom = new TextField("Sala");
        if (lesson != null) {
            start.setValue(lesson.startTime());
            end.setValue(lesson.endTime());
            subject.getListDataView().getItems().filter(s -> s.id().equals(lesson.subjectId()))
                    .findFirst().ifPresent(subject::setValue);
            teacher.getListDataView().getItems().filter(t -> t.id().equals(lesson.teacherId()))
                    .findFirst().ifPresent(teacher::setValue);
            classroom.setValue(lesson.classroom() == null ? "" : lesson.classroom());
        }
        String dayName = day.getDisplayName(TextStyle.FULL_STANDALONE, Ui.POLISH);
        Ui.form((lesson == null ? "Nowa lekcja: " : "Zmiana lekcji: ") + dayName, "Zapisano lekcję", () -> {
            LessonRequest request = new LessonRequest(day, start.getValue(), end.getValue(), classroom.getValue(),
                    schoolClass.id(), subject.getValue() == null ? null : subject.getValue().id(),
                    teacher.getValue() == null ? null : teacher.getValue().id());
            if (lesson == null) {
                lessons.add(request);
            } else {
                lessons.update(lesson.id(), request);
            }
            showEditable(schoolClass);
        }, bell, start, end, subject, teacher, classroom);
    }
}
