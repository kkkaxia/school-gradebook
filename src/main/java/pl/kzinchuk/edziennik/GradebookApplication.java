package pl.kzinchuk.edziennik;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("gradebook.css")
public class GradebookApplication implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(GradebookApplication.class, args);
    }
}
