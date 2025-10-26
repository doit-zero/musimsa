package musimsa.orderservice.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderProductRequestDto {
    private Long productId;
    private int price;
    private int quantity;
}
