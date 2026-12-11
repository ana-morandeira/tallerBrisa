package com.trivium.tallerbrisa.mail;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.trivium.tallerbrisa.order.OrderLine;
import com.trivium.tallerbrisa.order.OrderSummary;

class OrderEmailTemplateTest {
    private final OrderEmailTemplate template = new OrderEmailTemplate();

    @Test
    void subjectIncludesReference() {
        assertThat(template.render(summary("Marta", 0)).subject()).contains("TB-1234ABCD");
    }

    @Test
    void htmlEscapesCustomerName() {
        OrderEmail email = template.render(summary("<b>Marta</b>", 0));

        assertThat(email.htmlContent()).contains("&lt;b&gt;Marta&lt;/b&gt;").doesNotContain("<b>Marta</b>");
    }

    @Test
    void showsFreeShippingAndLines() {
        OrderEmail email = template.render(summary("Marta", 0));

        assertThat(email.textContent()).contains("Envío: Gratis").contains("Jarrón Ola × 2");
        assertThat(email.htmlContent()).contains("Jarrón Ola × 2");
    }

    @Test
    void formatsAmountsInEuros() {
        OrderEmail email = template.render(summary("Marta", 490));

        assertThat(email.textContent()).containsPattern("Total: 116,90\\h€");
    }

    private OrderSummary summary(String customerName, long shippingCents) {
        return new OrderSummary(
                "TB-1234ABCD",
                customerName,
                "marta@example.com",
                List.of(new OrderLine("Jarrón Ola", 2, 5600)),
                11200,
                shippingCents);
    }
}
