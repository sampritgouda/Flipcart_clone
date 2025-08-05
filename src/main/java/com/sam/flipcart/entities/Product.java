package com.sam.flipcart.entities;

import java.util.List;

import jakarta.persistence.*;


@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private double price;

    @Column(name = "image_url")
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "rating")
    private double rating;

    @Column(name = "is_available")
    private boolean available;

    @Column(length = 2000)
    private String highlights; // New field for key features

    @Column(name="discount")
    private int discount;
    
    @Transient
    private long discountedPrice;
    
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Variant> variants;
    
    // Getters and Setters for variants
    public List<Variant> getVariants() {
        return variants;
    }

    public void setVariants(List<Variant> variants) {
        this.variants = variants;
    }
    
    // Constructors
    public Product() {}

    



	public Product(Long id, String name, String description, double price, String imageUrl, Category category,
			String brand, double rating, boolean available, String highlights, int discount) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.price = price;
		this.imageUrl = imageUrl;
		this.category = category;
		this.brand = brand;
		this.rating = rating;
		this.available = available;
		this.highlights = highlights;
		this.discount = discount;
	}



	public long getDiscountedPrice() {
        return (long) Math.floor(price- (price * discount / 100));
    }
	
    public int getDiscount() {
		return discount;
	}



	@Override
	public String toString() {
		return "Product [id=" + id + ", name=" + name + ", description=" + description + ", price=" + price
				+ ", imageUrl=" + imageUrl + ", category=" + category + ", brand=" + brand + ", rating=" + rating
				+ ", available=" + available + ", highlights=" + highlights + ", discount=" + discount
				+ ", discountedPrice=" + discountedPrice + "]";
	}





	public void setDiscount(int discount) {
		this.discount = discount;
	}

	// Getters and Setters
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }

    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }

    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Category getCategory() { return category; }

    public void setCategory(Category category) { this.category = category; }

    public String getBrand() { return brand; }

    public void setBrand(String brand) { this.brand = brand; }

    public double getRating() { return rating; }

    public void setRating(double rating) { this.rating = rating; }

    public boolean isAvailable() { return available; }

    public void setAvailable(boolean available) { this.available = available; }

    public String getHighlights() { return highlights; }

    public void setHighlights(String highlights) { this.highlights = highlights; }
}
