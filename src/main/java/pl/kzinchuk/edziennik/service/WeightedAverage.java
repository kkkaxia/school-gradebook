package pl.kzinchuk.edziennik.service;

import pl.kzinchuk.edziennik.dto.GradeInfo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Optional;

/** Weighted average of grades: the sum of value times weight divided by the sum of weights. */
public final class WeightedAverage {

    private WeightedAverage() {
    }

    /** Rounded to two decimal places, half up. Empty when there are no grades. */
    public static Optional<BigDecimal> of(Collection<GradeInfo> grades) {
        int weights = grades.stream().mapToInt(GradeInfo::weight).sum();
        if (weights == 0) {
            return Optional.empty();
        }
        BigDecimal sum = grades.stream()
                .map(g -> BigDecimal.valueOf(g.value().getNumber()).multiply(BigDecimal.valueOf(g.weight())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(sum.divide(BigDecimal.valueOf(weights), 2, RoundingMode.HALF_UP));
    }
}
