package com.sam.flipcart.entities;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    private boolean unread = true;

    private LocalDateTime timestamp;

    private String redirectUrl;
    
    private int userId; // to link with the logged-in user

    public Notification() {
        this.timestamp = LocalDateTime.now();
    }

    public String getRedirectUrl() {
		return redirectUrl;
	}

	public void setRedirectUrl(String redirectUrl) {
		this.redirectUrl = redirectUrl;
	}

	public Notification(String message, int userId,String redirectUrl ) {
        this.message = message;
        this.userId = userId;
        this.redirectUrl = redirectUrl;
        this.timestamp = LocalDateTime.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public boolean isUnread() {
        return unread;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getUserId() {
        return userId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setUnread(boolean unread) {
        this.unread = unread;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
