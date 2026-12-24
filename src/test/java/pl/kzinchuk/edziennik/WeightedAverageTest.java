package pl.kzinchuk.edziennik;

import org.junit.jupiter.api.Test;
import pl.kzinchuk.edziennik.dto.GradeInfo;
import pl.kzinchuk.edziennik.model.GradeValue;
import pl.kzinchuk.edziennik.service.WeightedAverage;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class WeightedAverageTest {

    /** (5 * 3 + 3.5 * 1 + 2 * 2) / 6 = 22.5 / 6 = 3.75, while the plain mean is 3.5. */
    @Test
    void weightsChangeTheAverage() {
        assertThat(WeightedAverage.of(List.of(
                grade(GradeValue.FIVE, 3), grade(GradeValue.THREE_PLUS, 1), grade(GradeValue.TWO, 2))))
                .contains(new BigDecimal("3.75"));
    }

    /** (4.5 * 1 + 4 * 1 + 4 * 2) / 4 = 4.125, rounded half up. */
    @Test
    void halfIsRoundedUp() {
        assertThat(WeightedAverage.of(List.of(
                grade(GradeValue.FOUR_PLUS, 1), grade(GradeValue.FOUR, 1), grade(GradeValue.FOUR, 2))))
                .contains(new BigDecimal("4.13"));
    }

    @Test
    void noGradesGiveNoAverage() {
        assertThat(WeightedAverage.of(List.of())).isEmpty();
    }

    private static GradeInfo grade(GradeValue value, int weight) {
        return new GradeInfo(1L, 1L, 1L, "Matematyka", "Anna Lipska", value, weight, null, null, null);
    }
}
