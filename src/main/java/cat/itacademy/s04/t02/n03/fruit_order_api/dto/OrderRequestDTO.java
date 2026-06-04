package cat.itacademy.s04.t02.n03.fruit_order_api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record OrderRequestDTO (

    @NotBlank(message = "Client name must not be blank")
    String clientName,

    @NotNull(message = "Delivery date must not be null")
    LocalDate deliveryDate,

    @NotEmpty(message = "Order must contain at least one item")
    @Valid
    List<OrderItemDTO> items
) {}
