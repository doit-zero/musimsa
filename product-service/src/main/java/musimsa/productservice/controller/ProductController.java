package musimsa.productservice.controller;

import lombok.RequiredArgsConstructor;

import lombok.extern.slf4j.Slf4j;
import musimsa.productservice.dto.ProductRegistRequestDto;
import musimsa.productservice.dto.ProductResponseDto;
import musimsa.productservice.service.ProductService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {
    private final ProductService productService;

    // 상품 등록 (HTML 내용 포함)
    @PostMapping
    public ResponseEntity<Void> regist(@RequestBody ProductRegistRequestDto productRegistRequestDto) {
        log.info("상품 등록 요청 : {}", productRegistRequestDto);
        productService.regist(productRegistRequestDto);
        return ResponseEntity.ok().build();
    }

    // 상품 상세 보기 (HTML 읽어서 반환)
    @GetMapping("/{productId}")
    public ResponseEntity<String> getProductDetail(@PathVariable Long productId) {
        String html = productService.getProductDetail(productId);
        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDto>> getAllProducts() {
        return ResponseEntity.ok().body(productService.getAllProducts());
    }

    // sgs 적용된 추천 상품 불러오기
    @GetMapping("/sgs/{topN}")
    public ResponseEntity<List<ProductResponseDto>> getSgsRecommend(@PathVariable int topN){
        List<ProductResponseDto> productByProductIdIs = productService.getProductBySgs(topN);
        return ResponseEntity.ok(productByProductIdIs);
    }

    // 상세페이지에 진입 후 추천 상품 불러오기
    @GetMapping("/ibcf/{productId}/{topN}")
    public ResponseEntity<List<ProductResponseDto>> getIbcfRecommend(@PathVariable Long productId, @PathVariable int topN){
        List<ProductResponseDto> productByProductIdIs = productService.getProductByIbcf(productId,topN);
        return ResponseEntity.ok(productByProductIdIs);
    }

    // 로그인한 유저에 맞는 상품 추천
    @GetMapping("/lightFM/{topN}")
    public ResponseEntity<List<ProductResponseDto>> getLightFMRecommend(@PathVariable int topN,@RequestHeader("X-User-Id") Long userId){
        List<ProductResponseDto> productByLightFM = productService.getProductByLightFM(topN, userId);
        return ResponseEntity.ok(productByLightFM);
    }

}
