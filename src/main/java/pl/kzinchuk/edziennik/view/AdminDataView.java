package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.UploadI18N;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.flow.server.streams.UploadHandler;
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.dto.ImportResult;
import pl.kzinchuk.edziennik.service.SchoolFileService;

import java.io.ByteArrayInputStream;
import java.util.stream.Collectors;

@Route(value = "admin/data", layout = MainLayout.class)
@PageTitle("Import i eksport | E-Dziennik")
@RolesAllowed("ADMIN")
public class AdminDataView extends VerticalLayout {

    private static final int MAX_BYTES = 5 * 1024 * 1024;

    private final Div result = new Div();

    public AdminDataView(SchoolFileService files) {
        Anchor export = new Anchor(DownloadHandler.fromInputStream(event -> {
            byte[] json = files.exportJson();
            return new DownloadResponse(new ByteArrayInputStream(json), "school.json", "application/json", json.length);
        }), "Pobierz plik JSON");

        Upload upload = new Upload(UploadHandler.inMemory((metadata, json) -> importFile(files, json)));
        upload.setAcceptedFileTypes(".json");
        upload.setMaxFileSize(MAX_BYTES);
        upload.setI18n(polish());

        add(new H3("Eksport"),
                new Paragraph("Konta, klasy, przedmioty i plan zajęć. Bez haseł i bez wpisów w dzienniku."), export,
                new H3("Import"),
                new Paragraph("Dodaje to, czego brakuje. Istniejących kont, klas i lekcji nie zmienia."), upload, result);
    }

    private static UploadI18N polish() {
        return new UploadI18N()
                .setAddFiles(new UploadI18N.AddFiles().setOne("Wybierz plik").setMany("Wybierz pliki"))
                .setDropFiles(new UploadI18N.DropFiles().setOne("albo upuść go tutaj").setMany("albo upuść je tutaj"))
                .setError(new UploadI18N.Error().setTooManyFiles("Można wczytać tylko jeden plik")
                        .setFileIsTooBig("Plik jest za duży, limit to 5 MB")
                        .setIncorrectFileType("To musi być plik .json"))
                .setUploading(new UploadI18N.Uploading()
                        .setStatus(new UploadI18N.Uploading.Status().setConnecting("Łączenie").setStalled("Wstrzymano")
                                .setProcessing("Wczytywanie").setHeld("W kolejce"))
                        .setRemainingTime(new UploadI18N.Uploading.RemainingTime()
                                .setPrefix("pozostało ").setUnknown("nie wiadomo, ile jeszcze"))
                        .setError(new UploadI18N.Uploading.Error()
                                .setServerUnavailable("Serwer nie odpowiada")
                                .setUnexpectedServerError("Błąd serwera")
                                .setForbidden("Brak uprawnień")
                                .setFileTooLarge("Plik jest za duży, limit to 5 MB")))
                .setFile(new UploadI18N.File().setRetry("Ponów").setStart("Rozpocznij").setRemove("Usuń"));
    }

    private void importFile(SchoolFileService files, byte[] json) {
        result.removeAll();
        Ui.run("Import zakończony", () -> show(files.importJson(json)));
    }

    private void show(ImportResult added) {
        result.add(new Paragraph("Dodano: przedmioty " + added.subjects() + ", klasy " + added.classes()
                + ", konta " + added.accounts() + ", lekcje " + added.lessons() + "."));
        if (!added.passwords().isEmpty()) {
            TextArea passwords = new TextArea("Hasła tymczasowe, widoczne tylko teraz");
            passwords.setValue(added.passwords().stream().map(p -> p.email() + "  " + p.password())
                    .collect(Collectors.joining("\n")));
            passwords.setReadOnly(true);
            passwords.setWidth("420px");
            result.add(passwords);
        }
    }
}
