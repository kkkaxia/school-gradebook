package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** A service method without an access rule would be open to every logged-in user, so there must be none. */
class ServiceRulesTest {

    @Test
    void everyPublicServiceMethodHasAnAccessRule() throws ClassNotFoundException {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Service.class));
        List<String> open = new ArrayList<>();
        int checked = 0;
        for (var bean : scanner.findCandidateComponents("pl.kzinchuk.edziennik.service")) {
            Class<?> service = Class.forName(bean.getBeanClassName());
            for (Method method : service.getDeclaredMethods()) {
                if (Modifier.isPublic(method.getModifiers()) && !method.isSynthetic()) {
                    checked++;
                    if (!method.isAnnotationPresent(PreAuthorize.class)
                            && !service.isAnnotationPresent(PreAuthorize.class)) {
                        open.add(service.getSimpleName() + "." + method.getName());
                    }
                }
            }
        }
        assertThat(checked).isGreaterThan(30);
        assertThat(open).isEmpty();
    }
}
