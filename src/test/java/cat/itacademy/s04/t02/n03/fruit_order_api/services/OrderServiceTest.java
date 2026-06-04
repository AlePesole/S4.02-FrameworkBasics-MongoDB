package cat.itacademy.s04.t02.n03.fruit_order_api.services;

import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderItemDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderRequestDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.dto.OrderResponseDTO;
import cat.itacademy.s04.t02.n03.fruit_order_api.exception.InvalidDeliveryDateException;
import cat.itacademy.s04.t02.n03.fruit_order_api.exception.OrderNotFoundException;
import cat.itacademy.s04.t02.n03.fruit_order_api.model.Order;
import cat.itacademy.s04.t02.n03.fruit_order_api.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit_order_api.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order order;
    private OrderRequestDTO requestDTO;
    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        tomorrow = LocalDate.now().plusDays(1);
        List<OrderItem> items = List.of(new OrderItem("Apple", 10));
        List<OrderItemDTO> itemDTOs = List.of(new OrderItemDTO("Apple", 10));
        order = new Order("abc123", "John", tomorrow, items);
        requestDTO = new OrderRequestDTO("John", tomorrow, itemDTOs);
    }

    // CREATE

    @Test
    @DisplayName("create() → returns saved order DTO")
    void create_shouldReturnSavedOrderDTO() {
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderResponseDTO result = orderService.create(requestDTO);

        assertThat(result.id()).isEqualTo("abc123");
        assertThat(result.clientName()).isEqualTo("John");
        assertThat(result.deliveryDate()).isEqualTo(tomorrow);
        assertThat(result.items()).hasSize(1);
        assertThat(result.items().get(0).fruitName()).isEqualTo("Apple");
    }

    @Test
    @DisplayName("create() with today's date → throws InvalidDeliveryDateException")
    void create_todayDate_shouldThrowInvalidDeliveryDateException() {
        requestDTO = new OrderRequestDTO("John", LocalDate.now(), List.of(new OrderItemDTO("Apple", 10)));

        assertThatThrownBy(() -> orderService.create(requestDTO))
                .isInstanceOf(InvalidDeliveryDateException.class)
                .hasMessageContaining("tomorrow");
    }

    @Test
    @DisplayName("create() with past date → throws InvalidDeliveryDateException")
    void create_pastDate_shouldThrowInvalidDeliveryDateException() {
        requestDTO = new OrderRequestDTO("John", LocalDate.now().minusDays(1), List.of(new OrderItemDTO("Apple", 10)));

        assertThatThrownBy(() -> orderService.create(requestDTO))
                .isInstanceOf(InvalidDeliveryDateException.class);

        verify(orderRepository, never()).save(any());
    }

    // FIND ALL

    @Test
    @DisplayName("findAll() → returns list of all orders")
    void findAll_shouldReturnAllOrders() {
        Order second = new Order("def456", "Alice", tomorrow.plusDays(1), List.of(new OrderItem("Banana", 5)));
        when(orderRepository.findAll()).thenReturn(List.of(order, second));

        List<OrderResponseDTO> result = orderService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(OrderResponseDTO::clientName).containsExactly("John", "Alice");
    }

    @Test
    @DisplayName("findAll() with empty DB → returns empty list")
    void findAll_emptyDatabase_shouldReturnEmptyList() {
        when(orderRepository.findAll()).thenReturn(List.of());

        assertThat(orderService.findAll()).isEmpty();
    }

    // FIND BY ID

    @Test
    @DisplayName("findById() with existing id → returns order DTO")
    void findById_existingId_shouldReturnOrderDTO() {
        when(orderRepository.findById("abc123")).thenReturn(Optional.of(order));

        OrderResponseDTO result = orderService.findById("abc123");

        assertThat(result.id()).isEqualTo("abc123");
        assertThat(result.clientName()).isEqualTo("John");
    }

    @Test
    @DisplayName("findById() with unknown id → throws OrderNotFoundException")
    void findById_unknownId_shouldThrowOrderNotFoundException() {
        when(orderRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.findById("unknown"))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("unknown");
    }

    // UPDATE

    @Test
    @DisplayName("update() with valid data → returns updated order DTO")
    void update_validData_shouldReturnUpdatedOrderDTO() {
        OrderRequestDTO updateRequest = new OrderRequestDTO("Alice", tomorrow.plusDays(2),
                List.of(new OrderItemDTO("Banana", 5)));
        Order updated = new Order("abc123", "Alice", tomorrow.plusDays(2), List.of(new OrderItem("Banana", 5)));

        when(orderRepository.existsById("abc123")).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(updated);

        OrderResponseDTO result = orderService.update("abc123", updateRequest);

        assertThat(result.clientName()).isEqualTo("Alice");
        assertThat(result.items().get(0).fruitName()).isEqualTo("Banana");
    }

    @Test
    @DisplayName("update() with unknown id → throws OrderNotFoundException")
    void update_unknownId_shouldThrowOrderNotFoundException() {
        when(orderRepository.existsById("unknown")).thenReturn(false);

        assertThatThrownBy(() -> orderService.update("unknown", requestDTO))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("unknown");
    }

    @Test
    @DisplayName("update() with past date → throws InvalidDeliveryDateException")
    void update_pastDate_shouldThrowInvalidDeliveryDateException() {
        when(orderRepository.existsById("abc123")).thenReturn(true);
        OrderRequestDTO pastDateRequest = new OrderRequestDTO("John", LocalDate.now().minusDays(1),
                List.of(new OrderItemDTO("Apple", 10)));

        assertThatThrownBy(() -> orderService.update("abc123", pastDateRequest))
                .isInstanceOf(InvalidDeliveryDateException.class);
    }

    // DELETE

    @Test
    @DisplayName("delete() with existing id → calls deleteById once")
    void delete_existingId_shouldDeleteOrder() {
        when(orderRepository.existsById("abc123")).thenReturn(true);

        orderService.delete("abc123");

        verify(orderRepository, times(1)).deleteById("abc123");
    }

    @Test
    @DisplayName("delete() with unknown id → throws OrderNotFoundException")
    void delete_unknownId_shouldThrowOrderNotFoundException() {
        when(orderRepository.existsById("unknown")).thenReturn(false);

        assertThatThrownBy(() -> orderService.delete("unknown"))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("unknown");

        verify(orderRepository, never()).deleteById(any());
    }
}
