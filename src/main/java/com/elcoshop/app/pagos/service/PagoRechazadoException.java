package com.elcoshop.app.pagos.service;

public class PagoRechazadoException extends RuntimeException {

    private final Motivo motivo;

    public PagoRechazadoException(Motivo motivo, String mensaje) {
        super(mensaje);
        this.motivo = motivo;
    }

    public Motivo motivo() {
        return motivo;
    }

    public enum Motivo {
        PAGO_DUPLICADO,
        SIN_TARJETA,
        SOLICITUD_INVALIDA
    }
}
