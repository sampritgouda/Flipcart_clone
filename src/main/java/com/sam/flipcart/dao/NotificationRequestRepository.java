package com.sam.flipcart.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sam.flipcart.entities.NotificationRequest;

import java.util.List;

public interface NotificationRequestRepository extends JpaRepository<NotificationRequest, Long> {
    List<NotificationRequest> findByVariantIdAndNotifiedFalse(Long variantId);
    List<NotificationRequest> findByEmailAndNotifiedTrue(String email);
	boolean existsByVariantIdAndEmail(Long variantId, String emailAdress);
}
