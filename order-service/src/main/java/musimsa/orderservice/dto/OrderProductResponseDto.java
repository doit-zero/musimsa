package musimsa.orderservice.dto;

import lombok.Builder;
import lombok.Getter;

@Builder
@Getter
public class OrderProductResponseDto {
    private String name;
    private int price;
    private int quantity;

}
