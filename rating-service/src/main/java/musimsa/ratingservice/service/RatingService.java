package musimsa.ratingservice.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import musimsa.ratingservice.dto.RatingRequestDto;
import musimsa.ratingservice.entity.Rating;
import musimsa.ratingservice.exception.NoSuchException;
import musimsa.ratingservice.repository.RatingRepository;
import musimsa.ratingservice.util.JwtParser;
import musimsa.ratingservice.util.snowflake.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingRepository ratingRepository;
    private final JwtParser jwtParser = new JwtParser();
    private final SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1);

    @Transactional
    public void saveOrUpdate(RatingRequestDto ratingRequestDto,Long userId) {

        validateScore(ratingRequestDto.getScore());

        ratingRepository.findByUserIdAndProductId(userId,ratingRequestDto.getProductId())
                .map(rating -> {
                    rating.updateScore(ratingRequestDto.getScore());
                    return rating;
                })
                .orElseGet(() -> {
                    Rating rating = Rating.builder()
                            .ratingId(idGenerator.nextId())
                            .userId(userId)
                            .productId(ratingRequestDto.getProductId())
                            .score(ratingRequestDto.getScore())
                            .build();
                    return ratingRepository.save(rating);
                });
    }

    private void validateScore(int score){
        if(score < 0 || score > 5){
            throw new IllegalArgumentException("평점은 0~5사이여야 합니다.");
        }
    }
}
