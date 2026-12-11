package com.elcoshop.app.pagos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import com.elcoshop.app.pagos.kafka.PagoKafkaProducer;
import com.elcoshop.app.pagos.model.SolicitudPago;
import com.elcoshop.app.pagos.model.SolicitudPago.Linea;
import com.elcoshop.app.pagos.repositorio.PagoRepositorio;
import com.elcoshop.app.pagos.service.PagoRechazadoException.Motivo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoService {

    private final PagoRepositorio repositorio;
    private final PagoKafkaProducer eventos;

    public PagoService(PagoRepositorio repositorio, PagoKafkaProducer eventos) {
        this.repositorio = repositorio;
        this.eventos = eventos;
    }

    @Transactional
    public BigDecimal realizarPago(UUID pedidoId, SolicitudPago solicitud) {
        if (repositorio.existsById(pedidoId)) {
            throw new PagoRechazadoException(Motivo.PAGO_DUPLICADO, "El pedido ya tiene un pago");
        }
        if (solicitud.tarjetaToken() == null) {
            eventos.cancelarReserva(pedidoId, "SIN_TARJETA");
            throw new PagoRechazadoException(Motivo.SIN_TARJETA, "No hay tarjeta registrada");
        }
        if (solicitud.cliente() == null || solicitud.cliente().isBlank() || solicitud.cliente().length() > 255) {
            throw new PagoRechazadoException(Motivo.SOLICITUD_INVALIDA, "Cliente no valido");
        }

        BigDecimal total = calcularTotal(solicitud.lineas());
        repositorio.registrarPago(pedidoId, solicitud.cliente(), solicitud.tarjetaToken(), total);
        eventos.solicitarEnvio(pedidoId, solicitud.cliente(), total);
        return total;
    }

    @Transactional
    public boolean cancelarPago(UUID pedidoId) {
        if (repositorio.eliminarPago(pedidoId) == 0) {
            return false;
        }
        eventos.cancelarReserva(pedidoId, "PAGO_CANCELADO");
        return true;
    }

    private BigDecimal calcularTotal(List<Linea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new PagoRechazadoException(Motivo.SOLICITUD_INVALIDA, "El pedido debe tener al menos una linea");
        }

        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Linea linea : lineas) {
            if (linea == null || linea.cantidad() <= 0 || linea.precioUnitario() == null
                    || linea.precioUnitario().signum() < 0 || linea.precioUnitario().scale() > 2) {
                throw new PagoRechazadoException(Motivo.SOLICITUD_INVALIDA, "Cantidad o precio unitario no valido");
            }
            total = total.add(linea.precioUnitario().multiply(BigDecimal.valueOf(linea.cantidad())));
        }
        if (total.precision() > 19) {
            throw new PagoRechazadoException(Motivo.SOLICITUD_INVALIDA, "El importe total supera el limite");
        }
        return total.setScale(2, RoundingMode.UNNECESSARY);
    }
}
