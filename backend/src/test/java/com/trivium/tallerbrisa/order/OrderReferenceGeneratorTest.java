package com.trivium.tallerbrisa.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OrderReferenceGeneratorTest {
    private final OrderReferenceGenerator generator = new OrderReferenceGenerator();

    @Test
    void generatesPrefixedUppercaseReference() {
        assertThat(generator.next()).matches("TB-[0-9A-F]{8}");
    }

    @Test
    void generatesDifferentReferences() {
        assertThat(generator.next()).isNotEqualTo(generator.next());
    }
}
