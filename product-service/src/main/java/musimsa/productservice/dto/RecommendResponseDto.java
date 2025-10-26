package musimsa.productservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@Getter
@ToString
public class RecommendResponseDto {
    @JsonProperty("top_product_ids")
    private List<Long> topProductIds;
}
