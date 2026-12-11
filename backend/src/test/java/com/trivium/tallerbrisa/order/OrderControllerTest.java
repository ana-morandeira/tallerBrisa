package com.trivium.tallerbrisa.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {
    @Mock
    private OrderService orderService;

    private OrderController orderController;

    @BeforeEach
    void setUp() {
        orderController = new OrderController(orderService, new ClientAddressResolver());
    }

    @Test
    void placeOrderDelegatesWithClientAddress() {
        OrderRequest request = new OrderRequest("Marta", "marta@example.com", List.of(new OrderItemRequest("taza-duna", 1)));
        OrderResponse expected = new OrderResponse("TB-1234ABCD", 2290, true);
        MockHttpServletRequest httpRequest = new MockHttpServletRequest();
        httpRequest.setRemoteAddr("198.51.100.4");
        when(orderService.placeOrder(request, "198.51.100.4")).thenReturn(expected);

        OrderResponse response = orderController.placeOrder(request, httpRequest);

        assertThat(response).isEqualTo(expected);
        verify(orderService).placeOrder(request, "198.51.100.4");
    }
}
