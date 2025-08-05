package com.sam.flipcart.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.sam.flipcart.dao.NotificationRequestRepository;
import com.sam.flipcart.entities.NotificationRequest;

import java.util.List;

@Service
public class NotificationRequestService {

    @Autowired
    private NotificationRequestRepository repository;

    public void saveNotifyRequest(String email, Long variantId) {
        NotificationRequest req = new NotificationRequest(email, variantId);
        repository.save(req);
    }

    public void markAsNotified(Long variantId) {
        List<NotificationRequest> requests = repository.findByVariantIdAndNotifiedFalse(variantId);
        for (NotificationRequest req : requests) {
            req.setNotified(true);
        }
        repository.saveAll(requests);
    }

    public List<NotificationRequest> getUserNotifications(String email) {
        return repository.findByEmailAndNotifiedTrue(email);
    }

	public boolean existsByVariantIdAndEmail(Long variantId, String emailAdress) {
		
		 return repository.existsByVariantIdAndEmail(variantId, emailAdress);
	}

	public List<NotificationRequest> getPendingRequestsByVariantId(Long variantId) {
	    return repository.findByVariantIdAndNotifiedFalse(variantId);
	}

}
