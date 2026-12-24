package pl.kzinchuk.edziennik.view;

import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.AccessDeniedException;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.ParentLayout;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import org.springframework.http.HttpStatus;
import pl.kzinchuk.edziennik.security.LoggedUser;

/** Shown when an address exists, but not for this role. */
@PermitAll
@ParentLayout(MainLayout.class)
public class NoAccessView extends VerticalLayout implements HasErrorParameter<AccessDeniedException> {

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<AccessDeniedException> parameter) {
        removeAll();
        add(new H3("Nie masz dostępu do tej strony."));
        if (LoggedUser.current().filter(LoggedUser::mustChangePassword).isPresent()) {
            add(new RouterLink("Najpierw ustaw własne hasło", ChangePasswordView.class));
        }
        return HttpStatus.FORBIDDEN.value();
    }
}
