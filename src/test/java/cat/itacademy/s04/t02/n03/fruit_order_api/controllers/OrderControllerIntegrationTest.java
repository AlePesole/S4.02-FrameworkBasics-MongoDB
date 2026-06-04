package cat.itacademy.s04.t02.n03.fruit_order_api.controllers;


import cat.itacademy.s04.t02.n03.fruit_order_api.model.Order;
import cat.itacademy.s04.t02.n03.fruit_order_api.model.OrderItem;
import cat.itacademy.s04.t02.n03.fruit_order_api.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    private ObjectMapper objectMapper;

    private LocalDate tomorrow;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        tomorrow = LocalDate.now().plusDays(1);
        objectMapper = new ObjectMapper();
    }

    // POST /orders

    @Test
    @DisplayName("POST /orders with valid data → 201 Created")
    void createOrder_validRequest_shouldReturn201() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", tomorrow.toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", 10))
        ));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.clientName").value("John"))
                .andExpect(jsonPath("$.items[0].fruitName").value("Apple"))
                .andExpect(jsonPath("$.items[0].quantityInKilos").value(10));
    }

    @Test
    @DisplayName("POST /orders with blank client name → 400 Bad Request")
    void createOrder_blankClientName_shouldReturn400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "",
                "deliveryDate", tomorrow.toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", 10))
        ));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.clientName").exists());
    }

    @Test
    @DisplayName("POST /orders with empty items list → 400 Bad Request")
    void createOrder_emptyItems_shouldReturn400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", tomorrow.toString(),
                "items", List.of()
        ));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.items").exists());
    }

    @Test
    @DisplayName("POST /orders with today's date → 400 Bad Request")
    void createOrder_todayDate_shouldReturn400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", LocalDate.now().toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", 10))
        ));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Delivery date must be at least tomorrow"));
    }

    @Test
    @DisplayName("POST /orders with negative quantity → 400 Bad Request")
    void createOrder_negativeQuantity_shouldReturn400() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", tomorrow.toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", -5))
        ));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    // GET /orders

    @Test
    @DisplayName("GET /orders → 200 OK with all orders")
    void findAllOrders_shouldReturn200WithList() throws Exception {
        orderRepository.save(new Order("John", tomorrow, List.of(new OrderItem("Apple", 10))));
        orderRepository.save(new Order("Alice", tomorrow.plusDays(1), List.of(new OrderItem("Banana", 5))));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].clientName").value("John"))
                .andExpect(jsonPath("$[1].clientName").value("Alice"));
    }

    @Test
    @DisplayName("GET /orders with empty DB → 200 OK with empty array")
    void findAllOrders_emptyDatabase_shouldReturn200WithEmptyArray() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // GET /orders/{id}

    @Test
    @DisplayName("GET /orders/{id} with existing id → 200 OK")
    void findOrderById_existingId_shouldReturn200() throws Exception {
        Order saved = orderRepository.save(new Order("John", tomorrow, List.of(new OrderItem("Apple", 10))));

        mockMvc.perform(get("/orders/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.clientName").value("John"));
    }

    @Test
    @DisplayName("GET /orders/{id} with unknown id → 404 Not Found")
    void findOrderById_unknownId_shouldReturn404() throws Exception {
        mockMvc.perform(get("/orders/nonexistentid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id nonexistentid not found"));
    }

    // PUT /orders/{id}

    @Test
    @DisplayName("PUT /orders/{id} with valid data → 200 OK and DB updated")
    void updateOrder_validRequest_shouldReturn200() throws Exception {
        Order saved = orderRepository.save(new Order("John", tomorrow, List.of(new OrderItem("Apple", 10))));
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "Alice",
                "deliveryDate", tomorrow.plusDays(1).toString(),
                "items", List.of(Map.of("fruitName", "Banana", "quantityInKilos", 5))
        ));

        mockMvc.perform(put("/orders/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientName").value("Alice"))
                .andExpect(jsonPath("$.items[0].fruitName").value("Banana"));
    }

    @Test
    @DisplayName("PUT /orders/{id} with unknown id → 404 Not Found")
    void updateOrder_unknownId_shouldReturn404() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", tomorrow.toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", 10))
        ));

        mockMvc.perform(put("/orders/nonexistentid")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id nonexistentid not found"));
    }

    @Test
    @DisplayName("PUT /orders/{id} with past date → 400 Bad Request")
    void updateOrder_pastDate_shouldReturn400() throws Exception {
        Order saved = orderRepository.save(new Order("John", tomorrow, List.of(new OrderItem("Apple", 10))));
        String body = objectMapper.writeValueAsString(Map.of(
                "clientName", "John",
                "deliveryDate", LocalDate.now().minusDays(1).toString(),
                "items", List.of(Map.of("fruitName", "Apple", "quantityInKilos", 10))
        ));

        mockMvc.perform(put("/orders/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Delivery date must be at least tomorrow"));
    }

    // DELETE /orders/{id}

    @Test
    @DisplayName("DELETE /orders/{id} with existing id → 204 No Content and removed from DB")
    void deleteOrder_existingId_shouldReturn204() throws Exception {
        Order saved = orderRepository.save(new Order("John", tomorrow, List.of(new OrderItem("Apple", 10))));

        mockMvc.perform(delete("/orders/" + saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/orders/" + saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /orders/{id} with unknown id → 404 Not Found")
    void deleteOrder_unknownId_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/orders/nonexistentid"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Order with id nonexistentid not found"));
    }
}
