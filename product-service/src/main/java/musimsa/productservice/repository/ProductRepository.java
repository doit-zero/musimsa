package musimsa.productservice.repository;

import musimsa.productservice.dto.ProductResponseDto;
import musimsa.productservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product,Long> {
    @Query("select new musimsa.productservice.dto.ProductResponseDto(p.productId,p.name,p.price,p.thumbnailUrl) from Product p where p.productId in :productIds")
    List<ProductResponseDto> getProductByProductIdIs(@Param("productIds") List<Long> productIds);
}
