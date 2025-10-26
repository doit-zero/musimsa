package musimsa.ratingservice.dto;

import lombok.Getter;

@Getter
public class RatingRequestDto {
    private Long productId;
    private int score;
}
