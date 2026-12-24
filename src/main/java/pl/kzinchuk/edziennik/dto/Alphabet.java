package pl.kzinchuk.edziennik.dto;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Function;

/** Polish alphabetical order, in which "Dąbek" comes before "Drozd". The database compares only character codes. */
public final class Alphabet {

    public static final Comparator<String> POLISH = Collator.getInstance(Locale.of("pl"))::compare;

    private Alphabet() {
    }

    static <T> Comparator<T> byName(Function<T, String> lastName, Function<T, String> firstName) {
        return Comparator.comparing(lastName, POLISH).thenComparing(firstName, POLISH);
    }
}
