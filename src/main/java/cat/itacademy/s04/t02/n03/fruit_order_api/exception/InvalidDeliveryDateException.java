package cat.itacademy.s04.t02.n03.fruit_order_api.exception;

public class InvalidDeliveryDateException extends RuntimeException {

    public InvalidDeliveryDateException() {
        super("Delivery date must be at least tomorrow");
    }
}
