package musimsa.orderservice.dto;

import lombok.Getter;
import musimsa.orderservice.entity.Order;
import musimsa.orderservice.entity.OrderStatus;

import java.time.LocalDateTime;

@Getter
public class OrderResponseDto {
    private Long orderId;
    private String address;
    private int amount;
    private LocalDateTime orderedAt;
    private OrderStatus status;

    public OrderResponseDto(Order order) {
        this.orderId = order.getOrderId();
        this.address = order.getAddress();
        this.amount = order.getAmount();
        this.orderedAt = order.getOrderedAt();
        this.status = order.getStatus();
    }
}
