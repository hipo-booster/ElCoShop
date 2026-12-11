package com.elcoshop.app.pagos.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @Column(name = "uuid", nullable = false, updatable = false)
    private UUID uuid;

    @Column(nullable = false)
    private String cliente;

    @Column(nullable = false)
    private UUID tarjeta;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    protected Pago() {
    }

    public Pago(UUID uuid, String cliente, UUID tarjeta, BigDecimal total) {
        this.uuid = uuid;
        this.cliente = cliente;
        this.tarjeta = tarjeta;
        this.total = total;
    }
}
