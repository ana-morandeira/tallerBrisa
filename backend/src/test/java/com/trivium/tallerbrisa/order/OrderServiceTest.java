package com.trivium.tallerbrisa.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trivium.tallerbrisa.exception.ResourceNotFoundException;
import com.trivium.tallerbrisa.exception.TooManyRequestsException;
import com.trivium.tallerbrisa.mail.OrderConfirmationException;
import com.trivium.tallerbrisa.mail.OrderConfirmationSender;
import com.trivium.tallerbrisa.product.Product;
import com.trivium.tallerbrisa.product.ProductRepository;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    private static final String CLIENT = "203.0.113.7";

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderReferenceGenerator referenceGenerator;

    @Mock
    private OrderRateLimiter rateLimiter;

    @Mock
    private OrderConfirmationSender confirmationSender;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                productRepository, new ShippingCalculator(), referenceGenerator, rateLimiter, confirmationSender);
    }

    @Test
    void placeOrderUsesServerPricesAndSendsConfirmation() {
        when(referenceGenerator.next()).thenReturn("TB-1234ABCD");
        when(productRepository.findBySlug("taza-duna")).thenReturn(Optional.of(product("Taza Duna", 1800)));

        OrderResponse response = orderService.placeOrder(request(new OrderItemRequest("taza-duna", 2)), CLIENT);

        ArgumentCaptor<OrderSummary> summaryCaptor = ArgumentCaptor.forClass(OrderSummary.class);
        verify(confirmationSender).send(summaryCaptor.capture());
        OrderSummary summary = summaryCaptor.getValue();
        assertThat(summary.subtotalCents()).isEqualTo(3600);
        assertThat(summary.shippingCents()).isEqualTo(490);
        assertThat(summary.customerEmail()).isEqualTo("marta@example.com");
        assertThat(response).isEqualTo(new OrderResponse("TB-1234ABCD", 4090, true));
    }

    @Test
    void placeOrderReportsWhenConfirmationFails() {
        when(referenceGenerator.next()).thenReturn("TB-1234ABCD");
        when(productRepository.findBySlug("jarron-ola")).thenReturn(Optional.of(product("Jarrón Ola", 5600)));
        doThrow(new OrderConfirmationException("fallo", new RuntimeException()))
                .when(confirmationSender).send(any());

        OrderResponse response = orderService.placeOrder(request(new OrderItemRequest("jarron-ola", 2)), CLIENT);

        assertThat(response.confirmationSent()).isFalse();
        assertThat(response.totalCents()).isEqualTo(11200);
    }

    @Test
    void placeOrderRejectsUnknownProducts() {
        when(productRepository.findBySlug("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.placeOrder(request(new OrderItemRequest("missing", 1)), CLIENT))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Producto no encontrado: missing");
        verify(confirmationSender, never()).send(any());
    }

    @Test
    void placeOrderStopsWhenRateLimitIsReached() {
        doThrow(new TooManyRequestsException("límite")).when(rateLimiter).acquire(CLIENT);

        assertThatThrownBy(() -> orderService.placeOrder(request(new OrderItemRequest("taza-duna", 1)), CLIENT))
                .isInstanceOf(TooManyRequestsException.class);
        verify(confirmationSender, never()).send(any());
    }

    private OrderRequest request(OrderItemRequest item) {
        return new OrderRequest(" Marta ", " marta@example.com ", List.of(item));
    }

    private Product product(String name, long priceCents) {
        return Product.builder().name(name).priceCents(priceCents).build();
    }
}
