package pl.kzinchuk.edziennik.model;

import lombok.Getter;

@Getter
public enum GradeValue {
    ONE(1.0, "1"),
    ONE_PLUS(1.5, "1+"),
    TWO(2.0, "2"),
    TWO_PLUS(2.5, "2+"),
    THREE(3.0, "3"),
    THREE_PLUS(3.5, "3+"),
    FOUR(4.0, "4"),
    FOUR_PLUS(4.5, "4+"),
    FIVE(5.0, "5"),
    FIVE_PLUS(5.5, "5+"),
    SIX(6.0, "6");

    private final double numericValue;
    private final String displayName;

    GradeValue(double numericValue, String displayName) {
        this.numericValue = numericValue;
        this.displayName = displayName;
    }
}
