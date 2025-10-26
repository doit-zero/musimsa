package musimsa.orderservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import musimsa.orderservice.dto.OrderProductResponseDto;
import musimsa.orderservice.dto.OrderRequestDto;
import musimsa.orderservice.dto.OrderResponseDto;
import musimsa.orderservice.entity.OrderProduct;
import musimsa.orderservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping()
    public ResponseEntity<Void> order(@RequestBody OrderRequestDto orderRequestDto){
        orderService.order(orderRequestDto);
        return ResponseEntity.ok().build();
    }

    @GetMapping()
    public ResponseEntity<List<OrderResponseDto>> findOrders(@RequestHeader("X-User-Id") Long userId){
        List<OrderResponseDto> orderResponseDtos = orderService.findOrders(userId);
        return ResponseEntity.ok().body(orderResponseDtos);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<List<OrderProductResponseDto>> findOrder(@PathVariable Long orderId){
        List<OrderProductResponseDto> orderProductResponseDto = orderService.findOrder(orderId);
        return ResponseEntity.ok().body(orderProductResponseDto);
    }
}
