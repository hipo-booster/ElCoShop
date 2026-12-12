package com.elcoshop.recibos.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.elcoshop.recibos.model.Recibo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReciboRepository extends JpaRepository<Recibo, Long> {

	Optional<Recibo> findByPedidoId(UUID pedidoId);

	List<Recibo> findByClienteId(Long clienteId);
}
