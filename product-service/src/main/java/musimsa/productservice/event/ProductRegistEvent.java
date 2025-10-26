package musimsa.productservice.event;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductRegistEvent {
    private Long productId;
    private String name;
    private int price;
}
