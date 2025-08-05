package com.sam.flipcart.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "product_variants")
public class Variant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long variantId;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore
    private Product product;

    private String color;
    private String size;
    private int stock;

    @Column(name = "variant_price")
    private double variantPrice;
    
    @Transient
    private long discountedPrice;

    @Column(name = "discount")
    private double discount; // percentage (e.g., 10 for 10%)

    // Constructors
    public Variant() {}

    public Variant(Long variantId, Product product, String color, String size,
                   int stock, double variantPrice, double discount) {
        this.variantId = variantId;
        this.product = product;
        this.color = color;
        this.size = size;
        this.stock = stock;
        this.variantPrice = variantPrice;
        this.discount = discount;
    }
    
    public long getDiscountedPrice() {
        return (long) Math.floor(variantPrice- (variantPrice * discount / 100));
    }

    // Getters and Setters
    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public double getVariantPrice() {
        return variantPrice;
    }

    public void setVariantPrice(double variantPrice) {
        this.variantPrice = variantPrice;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    @Override
    public String toString() {
        return "Variant{" +
                "variantId=" + variantId +
                ", color='" + color + '\'' +
                ", size='" + size + '\'' +
                ", stock=" + stock +
                ", variantPrice=" + variantPrice +
                ", discount=" + discount +
                '}';
    }
}
