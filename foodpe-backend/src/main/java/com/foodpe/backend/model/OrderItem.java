package com.foodpe.backend.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    private int quantity;

    // Store internally as BigDecimal but expose as Double (for compatibility)
    @Column(precision = 10, scale = 2)
    private BigDecimal price = BigDecimal.ZERO; 

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public Menu getMenu() { return menu; }
    public void setMenu(Menu menu) { this.menu = menu; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // ✅ Getter returns Double for compatibility
    public Double getPrice() { 
        return price != null ? price.doubleValue() : null; 
    }

    // ✅ Setter accepts Double but stores safely as BigDecimal
    public void setPrice(Double price) { 
        this.price = price != null ? BigDecimal.valueOf(price) : BigDecimal.ZERO; 
    }

    // Optional: add BigDecimal accessors (no harm, but useful for future finance logic)
    public BigDecimal getPriceAsBigDecimal() { return price; }
    public void setPriceAsBigDecimal(BigDecimal price) { this.price = price; }
}
