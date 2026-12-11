package com.elcoshop.app.pagos.controller;

import java.math.BigDecimal;
import java.util.UUID;

import com.elcoshop.app.pagos.model.SolicitudPago;
import com.elcoshop.app.pagos.service.PagoRechazadoException;
import com.elcoshop.app.pagos.service.PagoService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/pagos")
@ConditionalOnProperty(name = "pagos.api.enabled", havingValue = "true")
public class PagoController {

    private final PagoService servicio;

    public PagoController(PagoService servicio) {
        this.servicio = servicio;
    }

    @PutMapping("/{pedidoId}")
    public ResponseEntity<ImportePagado> realizarPago(
            @PathVariable UUID pedidoId, @RequestBody SolicitudPago solicitud) {
        BigDecimal total;
        try {
            total = servicio.realizarPago(pedidoId, solicitud);
        } catch (PagoRechazadoException e) {
            HttpStatus estado = switch (e.motivo()) {
                case PAGO_DUPLICADO -> HttpStatus.CONFLICT;
                case SIN_TARJETA -> HttpStatus.UNPROCESSABLE_CONTENT;
                case SOLICITUD_INVALIDA -> HttpStatus.BAD_REQUEST;
            };
            throw new ResponseStatusException(estado, e.getMessage(), e);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(new ImportePagado(pedidoId, total));
    }

    @DeleteMapping("/{pedidoId}")
    public ResponseEntity<Void> cancelarPago(@PathVariable UUID pedidoId) {
        return servicio.cancelarPago(pedidoId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    public record ImportePagado(UUID pedidoId, BigDecimal total) {
    }
}
