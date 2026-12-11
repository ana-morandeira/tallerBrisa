package com.trivium.tallerbrisa.order;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record OrderRequest(
        @NotBlank(message = "Indica tu nombre")
        @Size(max = 80, message = "El nombre es demasiado largo")
        String customerName,

        @NotBlank(message = "Indica tu email")
        @Email(message = "El email no es válido")
        @Size(max = 150, message = "El email es demasiado largo")
        String customerEmail,

        @NotEmpty(message = "El carrito está vacío")
        @Size(max = 20, message = "El pedido tiene demasiadas líneas")
        List<@Valid OrderItemRequest> items
) {
}
