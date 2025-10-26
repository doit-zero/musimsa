package musimsa.productservice.client;

import lombok.extern.slf4j.Slf4j;
import musimsa.productservice.dto.RecommendResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
@Slf4j
public class RecommendClient {
    private final RestClient restClient;

    public RecommendClient(@Value("${client.recommend-service.url}") String recommendServiceUrl){
        this.restClient = RestClient.builder()
                .baseUrl(recommendServiceUrl)
                .build();
    }

    public RecommendResponseDto getSgsRecommend(int topN){
        return restClient.get()
                .uri("/sgs/{top_n}",topN)
                .retrieve()
                .body(RecommendResponseDto.class);
    }

    public RecommendResponseDto getIbcfRecommend(Long productId,int topN){
        return restClient.get()
                .uri("/ibcf/{product_id}/{top_n}",productId,topN)
                .retrieve()
                .body(RecommendResponseDto.class);
    }

    public RecommendResponseDto getLightFMRecommend(Long userId,int topN){
        return restClient.get()
                .uri("/lightFM/{user_id}/{top_n}",userId,topN)
                .retrieve()
                .body(RecommendResponseDto.class);
    }
}
