package com.sam.flipcart.dao;

import com.sam.flipcart.entities.Wishlist;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    List<Wishlist> findByUser(User user);

    Optional<Wishlist> findByUserAndProduct(User user, Product product);

    @Transactional
    @Modifying
    @Query("DELETE FROM Wishlist w WHERE w.user = :user AND w.product = :product")
    void deleteByUserAndProduct(@Param("user") User user, @Param("product") Product product);

    boolean existsByUserAndProduct(User user, Product product);
    
    @Query("SELECT COUNT(w) FROM Wishlist w WHERE w.user.id = :userId")
    int countByUserId(int userId);
}
