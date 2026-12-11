package com.elcoshop.app.pagos.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record SolicitudPago(String cliente, UUID tarjetaToken, List<Linea> lineas) {

    public record Linea(int cantidad, BigDecimal precioUnitario) {
    }
}
