package com.caferoes.jdbc.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Representa un producto de café que se vende en la tienda Café Roes.
 * Cada objeto corresponde a una fila de la tabla products.
 */
public class Product {

    public static final int MIN_STOCK_ALERT = 5;
    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");

    private Long id;
    private String name;
    private String variety;
    private Integer presentationGrams;
    private GrindType grindType;
    private BigDecimal unitPrice;
    private Integer stockQuantity;
    private boolean isActive = true;
    private LocalDateTime createdAt;

    public Product() {
    }

    public Product(String name, String variety, Integer presentationGrams, GrindType grindType) {
        this.name = name;
        this.variety = variety;
        this.presentationGrams = presentationGrams;
        this.grindType = grindType;
    }

    /**
     * Indica si el inventario del producto está en el mínimo o por debajo.
     *
     * @return true si hay que reabastecer el producto
     */
    public boolean hasLowStock() {
        return stockQuantity != null && stockQuantity <= MIN_STOCK_ALERT;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVariety() {
        return variety;
    }

    public void setVariety(String variety) {
        this.variety = variety;
    }

    public Integer getPresentationGrams() {
        return presentationGrams;
    }

    public void setPresentationGrams(Integer presentationGrams) {
        this.presentationGrams = presentationGrams;
    }

    public GrindType getGrindType() {
        return grindType;
    }

    public void setGrindType(GrindType grindType) {
        this.grindType = grindType;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format(COLOMBIA, "#%d %s | %s | %d g | %s | $%,.0f | stock: %d%s",
                id, name, variety, presentationGrams, grindType.getLabel(),
                unitPrice, stockQuantity, isActive ? "" : " | INACTIVO");
    }
}
