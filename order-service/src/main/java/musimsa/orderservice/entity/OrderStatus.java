package musimsa.orderservice.entity;

public enum OrderStatus {
    PENDING,      // 결제 대기
    COMPLETED,    // 주문 완료
    SHIPPED,      // 배송 중
    DELIVERED,    // 배송 완료
    CANCELED      // 주문 취소
}
