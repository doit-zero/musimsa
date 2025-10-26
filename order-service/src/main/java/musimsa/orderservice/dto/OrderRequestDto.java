package musimsa.orderservice.dto;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class OrderRequestDto {
    private Long userId;
    private String address;
    private List<OrderProductRequestDto> orderProductRequestDtoList = new ArrayList<>();
}
