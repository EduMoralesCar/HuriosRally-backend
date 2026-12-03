package com.hurios.huriosbackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Parte de una venta que provino de un enlace de carrito enviado por el bot de WhatsApp. */
@Entity
@Table(name = "chat_sales")
public class ChatSale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sale_id", nullable = false)
    private Long saleId;

    @Column(nullable = false, length = 40)
    private String ref;

    /** Solo los productos del enlace, sin envío. */
    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private Integer units;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected ChatSale() {
    }

    public ChatSale(Long saleId, String ref, Double amount, Integer units) {
        this.saleId = saleId;
        this.ref = ref;
        this.amount = amount;
        this.units = units;
    }

    public Long getId() { return id; }
    public Long getSaleId() { return saleId; }
    public String getRef() { return ref; }
    public Double getAmount() { return amount; }
    public Integer getUnits() { return units; }
    public Instant getCreatedAt() { return createdAt; }
}
