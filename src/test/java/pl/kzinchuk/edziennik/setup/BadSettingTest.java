package pl.kzinchuk.edziennik.setup;

import org.junit.jupiter.api.Test;
import org.springframework.boot.diagnostics.FailureAnalysis;
import org.springframework.boot.diagnostics.FailureAnalyzer;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.core.io.support.SpringFactoriesLoader.FailureHandler;

import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

class BadSettingTest {

    /** Spring Boot looks for analyzers in the same way when the application does not start. */
    @Test
    void shortPasswordIsExplainedInTheLog() {
        Throwable failure = catchThrowable(() -> BadSetting.password("ADMIN_PASSWORD", "short"));

        FailureAnalysis analysis = SpringFactoriesLoader.forDefaultResourceLocation()
                .load(FailureAnalyzer.class, FailureHandler.handleMessage((message, error) -> { })).stream()
                .map(analyzer -> analyzer.analyze(failure)).filter(Objects::nonNull).findFirst().orElseThrow();

        assertThat(analysis.getAction()).isEqualTo("Set ADMIN_PASSWORD to a password of at least 8 characters.");
    }

    @Test
    void longEnoughPasswordIsReturned() {
        assertThat(BadSetting.password("ADMIN_PASSWORD", "long-enough")).isEqualTo("long-enough");
    }
}
