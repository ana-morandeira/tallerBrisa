package com.trivium.tallerbrisa.order;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;
    private final ClientAddressResolver clientAddressResolver;

    public OrderController(OrderService orderService, ClientAddressResolver clientAddressResolver) {
        this.orderService = orderService;
        this.clientAddressResolver = clientAddressResolver;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@Valid @RequestBody OrderRequest request, HttpServletRequest httpRequest) {
        return orderService.placeOrder(request, clientAddressResolver.resolve(httpRequest));
    }
}
