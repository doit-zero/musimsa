package musimsa.productservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import musimsa.productservice.client.RecommendClient;
import musimsa.productservice.dto.ProductRegistRequestDto;
import musimsa.productservice.dto.ProductResponseDto;
import musimsa.productservice.dto.RecommendResponseDto;
import musimsa.productservice.entity.Category;
import musimsa.productservice.entity.Product;
import musimsa.productservice.event.ProductRegistEvent;
import musimsa.productservice.exception.CustomIOException;
import musimsa.productservice.exception.NoSuchException;
import musimsa.productservice.repository.CategoryRepository;
import musimsa.productservice.repository.ProductRepository;
import musimsa.productservice.util.snowflake.SnowflakeIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1);
    private final KafkaTemplate<String,String> kafkaTemplate;
    private final RecommendClient recommendClient;

    @Value("${file.html-dir}")
    private String htmlDir;

    @Transactional
    public void regist(ProductRegistRequestDto productRegistRequestDto) {
        // 1. HTML 저장 디렉토리 생성
        File dir = new File(htmlDir);
        if (!dir.exists()) dir.mkdirs();

        // 2. snowflake를 통한 상품 Id 생성
        Long productId = idGenerator.nextId();
        System.out.println("productId : " + productId);

        // 3. 카테고리 찾아오기
        Category category = categoryRepository.findByName(productRegistRequestDto.getCategoryName())
                .orElseThrow(() -> new NoSuchException("해당 카테고리가 없습니다."));

        Product product = Product.builder()
                .productId(productId)
                .name(productRegistRequestDto.getName())
                .price(productRegistRequestDto.getPrice())
                .stock(productRegistRequestDto.getStock())
                .category(category)
                .thumbnailUrl(productRegistRequestDto.getThumbnailUrl())
                .build();

        // 3. 상품 Id를 가진 html문서 생성
        String fileName = product.getProductId() + ".html";
        Path filePath = Paths.get(htmlDir, fileName);

        try {
            Files.write(filePath, productRegistRequestDto.getHtmlContent().getBytes());
            // 상품 상세페이지 html이 저장된 경로를 저장
            product.setHtmlPath(filePath.toString());
        } catch (IOException e) {
            throw new CustomIOException("상품 상세페이지 HTML 저장 실패",e);
        }

        ProductRegistEvent productRegistEvent = ProductRegistEvent.builder()
                .productId(productId)
                .name(product.getName())
                .price(product.getPrice())
                .build();
        this.kafkaTemplate.send("product.regist",toJsonString(productRegistEvent));

        productRepository.save(product);
    }

    public List<ProductResponseDto> getAllProducts() {
        List<Product> products = productRepository.findAll();
        List<ProductResponseDto> productResponseDtos = products.stream()
                .map(product -> ProductResponseDto.builder()
                        .productId(product.getProductId())
                        .name(product.getName())
                        .price(product.getPrice())
                        .thumbnailUrl(product.getThumbnailUrl())
                        .build())
                .collect(Collectors.toList());
        return productResponseDtos;
    }

    public String getProductDetail(Long id) {
        String html = null;

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NoSuchException("상품을 찾을 수 없습니다."));

        Path path = Paths.get(product.getHtmlPath());
        if (!Files.exists(path)) {
            throw new NoSuchException("Html 파일을 찾을 수 없습니다.");
        }

        try {
            html = Files.readString(path);
        } catch (IOException e){
            throw new CustomIOException("상품 상세페이지 HTML 가져오기 실패",e);
        }
        return html;
    }

    public List<ProductResponseDto> getProductBySgs(int topN) {
        RecommendResponseDto sgsRecommend = recommendClient.getSgsRecommend(topN);
        List<Long> productIds = sgsRecommend.getTopProductIds();
        log.info("sgsRecommend : {}", productIds);
        return getProductByProductIdIs(productIds);
    }

    public List<ProductResponseDto> getProductByIbcf(Long productId, int topN) {
        RecommendResponseDto ibcfRecommend = recommendClient.getIbcfRecommend(productId, topN);
        log.info("ibcfRecommend : {}", ibcfRecommend);
        List<Long> productIds = ibcfRecommend.getTopProductIds();
        return getProductByProductIdIs(productIds);
    }
    public List<ProductResponseDto> getProductByLightFM(int topN,Long userId) {
        RecommendResponseDto lightFMRecommend = recommendClient.getLightFMRecommend(userId,topN);
        List<Long> productIds = lightFMRecommend.getTopProductIds();
        log.info("lightFMRecommend : {}", productIds);
        return getProductByProductIdIs(productIds);
    }

    public List<ProductResponseDto> getProductByProductIdIs(List<Long> productIds) {
        return productRepository.getProductByProductIdIs(productIds);
    }
    private String toJsonString(Object object) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            String message = objectMapper.writeValueAsString(object);
            return message;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Json 직렬화 실패");
        }
    }

}
