package com.trivium.tallerbrisa.order;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trivium.tallerbrisa.exception.ResourceNotFoundException;
import com.trivium.tallerbrisa.mail.OrderConfirmationException;
import com.trivium.tallerbrisa.mail.OrderConfirmationSender;
import com.trivium.tallerbrisa.product.Product;
import com.trivium.tallerbrisa.product.ProductRepository;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final ProductRepository productRepository;
    private final ShippingCalculator shippingCalculator;
    private final OrderReferenceGenerator referenceGenerator;
    private final OrderRateLimiter rateLimiter;
    private final OrderConfirmationSender confirmationSender;

    public OrderService(
            ProductRepository productRepository,
            ShippingCalculator shippingCalculator,
            OrderReferenceGenerator referenceGenerator,
            OrderRateLimiter rateLimiter,
            OrderConfirmationSender confirmationSender) {
        this.productRepository = productRepository;
        this.shippingCalculator = shippingCalculator;
        this.referenceGenerator = referenceGenerator;
        this.rateLimiter = rateLimiter;
        this.confirmationSender = confirmationSender;
    }

    public OrderResponse placeOrder(OrderRequest request, String clientAddress) {
        rateLimiter.acquire(clientAddress);
        OrderSummary summary = buildSummary(request);
        boolean confirmationSent = sendConfirmation(summary);
        return new OrderResponse(summary.reference(), summary.totalCents(), confirmationSent);
    }

    private OrderSummary buildSummary(OrderRequest request) {
        List<OrderLine> lines = request.items().stream().map(this::toLine).toList();
        long subtotalCents = lines.stream().mapToLong(line -> line.totalCents()).sum();
        return new OrderSummary(
                referenceGenerator.next(),
                request.customerName().trim(),
                request.customerEmail().trim(),
                lines,
                subtotalCents,
                shippingCalculator.calculate(subtotalCents)
        );
    }

    private OrderLine toLine(OrderItemRequest item) {
        Product product = productRepository.findBySlug(item.slug())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + item.slug()));
        return new OrderLine(product.getName(), item.quantity(), product.getPriceCents());
    }

    private boolean sendConfirmation(OrderSummary summary) {
        try {
            confirmationSender.send(summary);
            return true;
        } catch (OrderConfirmationException exception) {
            log.warn("No se pudo enviar la confirmación del pedido {}", summary.reference(), exception);
            return false;
        }
    }
}
