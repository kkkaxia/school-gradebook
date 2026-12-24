package pl.kzinchuk.edziennik.setup;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;
import pl.kzinchuk.edziennik.security.Passwords;
import pl.kzinchuk.edziennik.service.Problem;

/** A password from an environment variable that cannot be used. The application does not start. */
class BadSetting extends RuntimeException {

    private final String variable;

    private BadSetting(String variable, Problem cause) {
        super(cause.getMessage(), cause);
        this.variable = variable;
    }

    static String password(String variable, String value) {
        try {
            return Passwords.check(value);
        } catch (Problem e) {
            throw new BadSetting(variable, e);
        }
    }

    /** Spring Boot prints this in the log instead of a stack trace. */
    static class Analyzer extends AbstractFailureAnalyzer<BadSetting> {

        @Override
        protected FailureAnalysis analyze(Throwable root, BadSetting cause) {
            return new FailureAnalysis("The password in " + cause.variable + " is too short or too long.",
                    "Set " + cause.variable + " to a password of at least " + Passwords.MIN_LENGTH + " characters.", cause);
        }
    }
}
