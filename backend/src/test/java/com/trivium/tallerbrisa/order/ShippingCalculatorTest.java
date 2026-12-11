package com.trivium.tallerbrisa.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShippingCalculatorTest {
    private final ShippingCalculator calculator = new ShippingCalculator();

    @Test
    void chargesStandardShippingBelowThreshold() {
        assertThat(calculator.calculate(5999)).isEqualTo(490);
    }

    @Test
    void shipsForFreeFromThreshold() {
        assertThat(calculator.calculate(6000)).isZero();
    }
}
