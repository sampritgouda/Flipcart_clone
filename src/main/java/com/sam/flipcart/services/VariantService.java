package com.sam.flipcart.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.NotificationRepository;
import com.sam.flipcart.dao.NotificationRequestRepository;
import com.sam.flipcart.dao.ProductVariantRepository;
import com.sam.flipcart.dao.UserRepository;
import com.sam.flipcart.entities.Notification;
import com.sam.flipcart.entities.NotificationRequest;
import com.sam.flipcart.entities.User;
import com.sam.flipcart.entities.Variant;

@Service
public class VariantService {

	@Autowired
    private final NotificationRequestRepository notificationRequestRepository;

	@Autowired
	private ProductVariantRepository variantRepository;

	@Autowired
	private NotificationRequestService notificationRequestService;

	@Autowired
	private NotificationRepository notificationRepository;

	@Autowired
	private UserRepository userRepository;

    VariantService(NotificationRequestRepository notificationRequestRepository) {
        this.notificationRequestRepository = notificationRequestRepository;
    }

	public void updatevariant(Variant updatedVariant,int oldstock) {
	    // Fetch the existing variant from the DB
	    Variant existingVariant = variantRepository.findById(updatedVariant.getVariantId()).orElse(null);
	    System.out.println(existingVariant);
	    if (existingVariant == null) return;

	    // Check if stock is moving from 0 to >0
	    boolean stockBecameAvailable = oldstock == 0 && updatedVariant.getStock() > 0;
System.out.println(oldstock+"  "+ updatedVariant.getStock());
	    System.out.println(stockBecameAvailable);
	    // Update the variant details
	    existingVariant.setColor(updatedVariant.getColor());
	    existingVariant.setSize(updatedVariant.getSize());
	    existingVariant.setVariantPrice(updatedVariant.getVariantPrice());
	    existingVariant.setDiscount(updatedVariant.getDiscount());
	    existingVariant.setStock(updatedVariant.getStock());
	    existingVariant.setProduct(updatedVariant.getProduct());

	    variantRepository.save(existingVariant);

	    // If stock has just become available, trigger notifications
	    if (stockBecameAvailable) {
	        // Get all pending notification requests
	        List<NotificationRequest> pendingRequests =
	            notificationRequestService.getPendingRequestsByVariantId(existingVariant.getVariantId());

	        // Mark them as notified
	        notificationRequestService.markAsNotified(existingVariant.getVariantId());

	        // Create user-friendly notifications
	        for (NotificationRequest req : pendingRequests) {
	            User user = userRepository.findByEmailAdress(req.getEmail());
	            if (user != null) {
	                Notification notification = new Notification(
	                    "The product variant (" + existingVariant.getColor() + ", " + existingVariant.getSize() + 
	                    ") is now back in stock!", user.getId(),"/product/"+existingVariant.getProduct().getId());
	                notificationRepository.save(notification);
	                notificationRequestRepository.delete(req);
	            }
	        }
	    }
	}


}
