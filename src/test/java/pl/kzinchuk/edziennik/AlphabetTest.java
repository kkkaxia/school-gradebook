package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import pl.kzinchuk.edziennik.dto.Alphabet;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class AlphabetTest {

    @Test
    void polishLettersFollowTheirNeighbours() {
        assertThat(Stream.of("Zawada", "Łoza", "Mirt", "Dzięcioł", "Lis", "Dąbek", "Drozd").sorted(Alphabet.POLISH))
                .containsExactly("Dąbek", "Drozd", "Dzięcioł", "Lis", "Łoza", "Mirt", "Zawada");
    }
}
