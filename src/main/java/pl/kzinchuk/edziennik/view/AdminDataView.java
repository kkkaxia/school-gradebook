package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Anchor; // Ważny import
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource; // Ważny import
import jakarta.annotation.security.RolesAllowed;
import pl.kzinchuk.edziennik.service.DataImportExportService;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Route(value = "admin/data", layout = MainLayout.class)
@PageTitle("Import / Eksport Danych")
@RolesAllowed("ADMIN")
public class AdminDataView extends VerticalLayout {

    private final DataImportExportService dataService;

    public AdminDataView(DataImportExportService dataService) {
        this.dataService = dataService;

        setSizeFull();
        setPadding(true);

        // --- SEKCJA IMPORTU ---
        add(new H3("Import Danych Szkoły"));
        add(new Paragraph("Wgraj plik JSON, aby załadować strukturę szkoły (klasy, użytkownicy, plany)."));

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".json");
        upload.setMaxFiles(1);

        upload.addSucceededListener(event -> {
            try {
                InputStream inputStream = buffer.getInputStream();
                dataService.importData(inputStream);
                Notification.show("Import zakończony sukcesem!", 3000, Notification.Position.MIDDLE)
                        .addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_SUCCESS);
            } catch (Exception e) {
                e.printStackTrace();
                Notification.show("Błąd importu: " + e.getMessage(), 5000, Notification.Position.MIDDLE)
                        .addThemeVariants(com.vaadin.flow.component.notification.NotificationVariant.LUMO_ERROR);
            }
        });

        add(upload);

        // --- SEKCJA EKSPORTU ---
        add(new H3("Eksport Danych"));
        add(new Paragraph("Pobierz aktualny stan bazy danych do pliku JSON."));

        // Tworzymy przycisk
        Button exportBtn = new Button("Pobierz JSON", VaadinIcon.DOWNLOAD.create());

        // Tworzymy dynamiczny zasób do pobrania
        StreamResource resource = new StreamResource("school_data_export.json", () -> {
            try {
                // Wywołujemy serwis w momencie kliknięcia
                String json = dataService.exportData();
                return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                e.printStackTrace();
                return new ByteArrayInputStream("Error generating export".getBytes());
            }
        });

        // Opakowujemy przycisk w Anchor (Link)
        Anchor downloadLink = new Anchor(resource, "");
        downloadLink.getElement().setAttribute("download", true); // Wymusza pobieranie
        downloadLink.add(exportBtn);

        add(downloadLink);
    }
}