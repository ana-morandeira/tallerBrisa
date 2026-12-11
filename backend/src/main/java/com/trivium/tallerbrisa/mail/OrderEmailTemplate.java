package com.trivium.tallerbrisa.mail;

import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import com.trivium.tallerbrisa.order.OrderLine;
import com.trivium.tallerbrisa.order.OrderSummary;

@Component
public class OrderEmailTemplate {
    private static final Locale SPANISH = Locale.forLanguageTag("es-ES");
    private static final long CENTS_PER_EURO = 100;

    public OrderEmail render(OrderSummary summary) {
        return new OrderEmail(subject(summary), html(summary), text(summary));
    }

    private String subject(OrderSummary summary) {
        return "Taller Brisa · Pedido " + summary.reference() + " confirmado";
    }

    private String html(OrderSummary summary) {
        String rows = summary.lines().stream().map(this::htmlRow).collect(Collectors.joining());
        return """
                <div style="font-family:Arial,sans-serif;color:#302b26;max-width:560px;margin:0 auto">
                  <h1 style="color:#73566c;font-size:22px">¡Gracias por tu pedido, %s!</h1>
                  <p>Hemos recibido tu pedido <strong>%s</strong>.</p>
                  <table style="width:100%%;border-collapse:collapse">%s</table>
                  <p style="margin-top:16px">Subtotal: %s<br>Envío: %s<br><strong>Total: %s</strong></p>
                  <p style="color:#726a62;font-size:13px">Pedido de demostración del portfolio de tresdevs: no se ha realizado ningún cobro.</p>
                </div>
                """.formatted(
                escape(summary.customerName()),
                escape(summary.reference()),
                rows,
                euros(summary.subtotalCents()),
                shippingLabel(summary.shippingCents()),
                euros(summary.totalCents()));
    }

    private String htmlRow(OrderLine line) {
        return """
                <tr><td style="padding:8px 0;border-bottom:1px solid #eee8df">%s × %d</td>\
                <td style="padding:8px 0;border-bottom:1px solid #eee8df;text-align:right">%s</td></tr>"""
                .formatted(escape(line.productName()), line.quantity(), euros(line.totalCents()));
    }

    private String text(OrderSummary summary) {
        String lines = summary.lines().stream()
                .map(line -> "- %s × %d: %s".formatted(line.productName(), line.quantity(), euros(line.totalCents())))
                .collect(Collectors.joining("\n"));
        return """
                ¡Gracias por tu pedido, %s!

                Pedido: %s
                %s

                Subtotal: %s
                Envío: %s
                Total: %s

                Pedido de demostración del portfolio de tresdevs: no se ha realizado ningún cobro.
                """.formatted(
                summary.customerName(),
                summary.reference(),
                lines,
                euros(summary.subtotalCents()),
                shippingLabel(summary.shippingCents()),
                euros(summary.totalCents()));
    }

    private String shippingLabel(long shippingCents) {
        return shippingCents == 0 ? "Gratis" : euros(shippingCents);
    }

    private String euros(long cents) {
        return NumberFormat.getCurrencyInstance(SPANISH).format((double) cents / CENTS_PER_EURO);
    }

    private String escape(String value) {
        return HtmlUtils.htmlEscape(value, StandardCharsets.UTF_8.name());
    }
}
