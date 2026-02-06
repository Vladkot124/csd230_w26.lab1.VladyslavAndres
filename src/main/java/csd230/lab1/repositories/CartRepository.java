package csd230.lab1.repositories;

import csd230.lab1.entities.CartEntity;
import csd230.lab1.entities.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CartRepository extends JpaRepository<CartEntity, Long> {
    CartEntity findByUser(UserEntity user);

    List<CartEntity> findByCustomerName(String customerName);


    @Modifying
    @Transactional
    @Query(value = "DELETE FROM cart_products WHERE product_id = :productId", nativeQuery = true)
    void deleteLinksForProduct(@Param("productId") Long productId);
}
