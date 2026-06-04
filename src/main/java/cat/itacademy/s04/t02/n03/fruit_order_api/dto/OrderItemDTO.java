package cat.itacademy.s04.t02.n03.fruit_order_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record OrderItemDTO (
    @NotBlank(message = "Fruit name must not be blank")
    String fruitName,

    @Positive(message = "Quantity in kilos must be a positive number")
    int quantityInKilos
) {}
