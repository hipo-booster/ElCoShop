package com.elcoshop.app.pagos.repositorio;

import java.math.BigDecimal;
import java.util.UUID;

import com.elcoshop.app.pagos.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface PagoRepositorio extends JpaRepository<Pago, UUID> {

    @Transactional
    @Modifying
    @Query(value = """
            insert into pagos (uuid, cliente, tarjeta, total)
            values (:uuid, :cliente, :tarjeta, :total)
            """, nativeQuery = true)
    void registrarPago(@Param("uuid") UUID uuid, @Param("cliente") String cliente,
            @Param("tarjeta") UUID tarjeta, @Param("total") BigDecimal total);

    @Modifying
    @Query("delete from Pago p where p.uuid = :uuid")
    int eliminarPago(@Param("uuid") UUID uuid);
}
