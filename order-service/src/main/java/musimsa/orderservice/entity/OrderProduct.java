package musimsa.orderservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_product")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class OrderProduct {
    @Id
    @Column(name = "order_product_id")
    private Long orderProductId;

    @Column(nullable = false)
    private Long productId;

    private int quantity;

    @ManyToOne
    @JoinColumn(name = "order_id",nullable = false)
    private Order order;

    @CreationTimestamp
    @Column(name = "created_at",nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at",nullable = false)
    private LocalDateTime updatedAt;

    protected void setOrder(Order order){
        this.order = order;
    }
}
