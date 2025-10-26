package musimsa.productservice.dto;

import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class ProductRegistRequestDto {
    private String name;
    private int price;
    private int stock;
    private String categoryName;
    private String thumbnailUrl;
    private String htmlContent;
}
