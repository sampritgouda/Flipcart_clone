package com.sam.flipcart.entities;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notify_requests")
public class NotificationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String email;

    @Column(name = "variant_id", nullable = false)
    private Long variantId;

    @Column(name = "notified", nullable = false)
    private boolean notified = false;

    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Long getVariantId() {
		return variantId;
	}

	public void setVariantId(Long variantId) {
		this.variantId = variantId;
	}

	public boolean isNotified() {
		return notified;
	}

	public void setNotified(boolean notified) {
		this.notified = notified;
	}

	public LocalDateTime getRequestedAt() {
		return requestedAt;
	}

	public void setRequestedAt(LocalDateTime requestedAt) {
		this.requestedAt = requestedAt;
	}

	@Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    public NotificationRequest() {
        this.requestedAt = LocalDateTime.now();
    }

    public NotificationRequest(String email, Long variantId) {
        this.email = email;
        this.variantId = variantId;
        this.requestedAt = LocalDateTime.now();
    }

    // Getters and Setters
    // ...
}
