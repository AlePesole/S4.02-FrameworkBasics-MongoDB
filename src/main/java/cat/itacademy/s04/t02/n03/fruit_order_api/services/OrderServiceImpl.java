package cat.itacademy.s04.t02.n03.fruit_order_api.services;

import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderItemDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderRequestDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderResponseDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.exception.InvalidDeliveryDateException;
import cat.itacademy.s04.t02.n03.fruit_order_api.exception.OrderNotFoundException;
import cat.itacademy.s04.t02.n03.fruit_order_api.model.Order;
import cat.itacademy.s04.t02.n03.fruit_order_api.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit_order_api.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public OrderResponseDTO create(OrderRequestDTO request) {
        validateDeliveryDate(request.deliveryDate());
        Order saved = orderRepository.save(toDocument(request));
        return toResponseDTO(saved);
    }

    @Override
    public List<OrderResponseDTO> findAll() {
        return orderRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDTO findById(String id) {
        return toResponseDTO(orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id)));
    }

    @Override
    public OrderResponseDTO update(String id, OrderRequestDTO request) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }
        validateDeliveryDate(request.deliveryDate());
        Order updated = new Order(id, request.clientName(), request.deliveryDate(), toItemList(request.items()));
        return toResponseDTO(orderRepository.save(updated));
    }

    @Override
    public void delete(String id) {
        if (!orderRepository.existsById(id)) {
            throw new OrderNotFoundException(id);
        }
        orderRepository.deleteById(id);
    }

    // Mappers
    private Order toDocument(OrderRequestDTO request) {
        return new Order(request.clientName(), request.deliveryDate(), toItemList(request.items()));
    }

    private List<OrderItem> toItemList(List<OrderItemDTO> dtos) {
        return dtos.stream()
                .map(dto -> new OrderItem(dto.fruitName(), dto.quantityInKilos()))
                .collect(Collectors.toList());
    }

    private OrderResponseDTO toResponseDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(item -> new OrderItemDTO(item.getFruitName(), item.getQuantityInKilos()))
                .collect(Collectors.toList());
        return new OrderResponseDTO(order.getId(), order.getClientName(), order.getDeliveryDate(), itemDTOs);
    }

    // Validation
    private void validateDeliveryDate(LocalDate date) {
        if (!date.isAfter(LocalDate.now())) {
            throw new InvalidDeliveryDateException();
        }
    }
}
