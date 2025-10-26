package musimsa.orderservice.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import musimsa.orderservice.dto.OrderProductRequestDto;
import musimsa.orderservice.dto.OrderProductResponseDto;
import musimsa.orderservice.dto.OrderRequestDto;
import musimsa.orderservice.dto.OrderResponseDto;
import musimsa.orderservice.entity.Order;
import musimsa.orderservice.entity.OrderProduct;
import musimsa.orderservice.entity.OrderStatus;
import musimsa.orderservice.entity.Product;
import musimsa.orderservice.exception.NoSuchException;
import musimsa.orderservice.repository.OrderProductRepository;
import musimsa.orderservice.repository.OrderRepository;
import musimsa.orderservice.repository.ProductRepository;
import musimsa.orderservice.util.snowflake.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderProductRepository orderProductRepository;
    private final ProductRepository productRepository;
    private final SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(2);
    @Transactional
    public void order(OrderRequestDto orderRequestDto) {
        // 1.orderId 생성
        Long orderId = idGenerator.nextId();

        // 2. 주문된 상품들의 합 구하기
        int amount = orderRequestDto.getOrderProductRequestDtoList()
                .stream()
                .mapToInt(op -> op.getPrice() * op.getQuantity())
                .sum();

        Order order = Order.builder()
                .orderId(orderId)
                .userId(orderRequestDto.getUserId())
                .status(OrderStatus.COMPLETED)
                .address(orderRequestDto.getAddress())
                .amount(amount)
                .build();

        List<OrderProductRequestDto> orderProductRequestDtoList = orderRequestDto.getOrderProductRequestDtoList();

        List<OrderProduct> orderProductList = new ArrayList<>();
        for(OrderProductRequestDto orderProductRequestDto : orderProductRequestDtoList){
            OrderProduct orderProduct = OrderProduct.builder()
                    .orderProductId(idGenerator.nextId())
                    .productId(orderProductRequestDto.getProductId())
                    .quantity(orderProductRequestDto.getQuantity())
                    .build();
            order.addOrderProduct(orderProduct);
            orderProductList.add(orderProduct);
        }

        orderRepository.save(order);
        orderProductRepository.saveAll(orderProductList);
    }

    public List<OrderResponseDto> findOrders(Long userId) {

        return orderRepository.findAllByUserId(userId).stream()
                .map(OrderResponseDto::new)
                .collect(Collectors.toList());
    }

    public List<OrderProductResponseDto> findOrder(Long orderId) {
        List<OrderProduct> orderProducts = orderProductRepository.findAllByOrderOrderId(orderId);

        List<Long> productIds = orderProducts.stream()
                .map(OrderProduct::getProductId)
                .toList();

        Map<Long, Product> productMap = productRepository.findAllById(productIds)
                .stream()
                .collect(Collectors.toMap(Product::getProductId, p -> p));

        List<OrderProductResponseDto> orderProductResponseDtos = orderProducts.stream()
                .map(op -> {
                    Product product = productMap.get(op.getProductId());
                    if (product == null) {
                        throw new NoSuchException("상품이 존재하지 않습니다.");
                    }
                    return OrderProductResponseDto.builder()
                            .name(product.getName())
                            .price(product.getPrice())
                            .quantity(op.getQuantity())
                            .build();
                })
                .toList();

        return orderProductResponseDtos;
    }
}
