package musimsa.orderservice.consumer;

import lombok.RequiredArgsConstructor;
import musimsa.orderservice.entity.Product;
import musimsa.orderservice.event.ProductRegistEvent;
import musimsa.orderservice.repository.ProductRepository;
import musimsa.orderservice.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class ProductRegistEventConsumer {
    private final OrderService orderService;
    private final ProductRepository productRepository;

    @KafkaListener(topics = "product.regist",groupId = "order-service")
    public void consume(String message) {
        ProductRegistEvent productRegistEvent = ProductRegistEvent.fromJson(message);
        Product product = Product.builder()
                .productId(productRegistEvent.getProductId())
                .name(productRegistEvent.getName())
                .price(productRegistEvent.getPrice())
                .build();
        // 상품 등록시 상품 id,이름,가격을 비동기로 받을 수 있음
        productRepository.save(product);
    }
}
