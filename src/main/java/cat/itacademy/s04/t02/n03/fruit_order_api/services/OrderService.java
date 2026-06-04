package cat.itacademy.s04.t02.n03.fruit_order_api.services;

import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderRequestDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderResponseDTO;

import java.util.List;

public interface OrderService {

    OrderResponseDTO create(OrderRequestDTO request);

    List<OrderResponseDTO> findAll();

    OrderResponseDTO findById(String id);

    OrderResponseDTO update(String id, OrderRequestDTO request);

    void delete(String id);
}
