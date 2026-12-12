package com.elcoshop.recibos.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.elcoshop.recibos.kafka.ReciboEventPublisher;
import com.elcoshop.recibos.model.Recibo;
import com.elcoshop.recibos.repository.ReciboRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/recibos")
public class ReciboController {

	private final ReciboRepository repository;
	private final ReciboEventPublisher publisher;

	public ReciboController(ReciboRepository repository, ReciboEventPublisher publisher) {
		this.repository = repository;
		this.publisher = publisher;
	}

	@GetMapping
	public List<Recibo> listar(@RequestParam(required = false) Long clienteId) {
		return clienteId == null
				? repository.findAll()
				: repository.findByClienteId(clienteId);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Recibo> obtener(@PathVariable Long id) {
		return repository.findById(id)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@GetMapping("/pedido/{pedidoId}")
	public ResponseEntity<Recibo> obtenerPorPedido(@PathVariable UUID pedidoId) {
		return repository.findByPedidoId(pedidoId)
				.map(ResponseEntity::ok)
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Recibo> crear(@RequestBody Recibo recibo) {
		if (recibo.getPedidoId() == null || recibo.getTotal() == null) {
			return ResponseEntity.badRequest().build();
		}
		if (repository.findByPedidoId(recibo.getPedidoId()).isPresent()) {
			return ResponseEntity.status(HttpStatus.CONFLICT).build();
		}
		recibo.setId(null);
		recibo.setEstado("EMITIDO");
		recibo.setFecha(LocalDateTime.now());
		Recibo guardado = repository.save(recibo);
		publisher.receiptCreated(guardado);
		return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
