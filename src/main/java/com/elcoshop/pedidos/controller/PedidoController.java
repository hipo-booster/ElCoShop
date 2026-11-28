package com.elcoshop.pedidos.controller;

import com.elcoshop.pedidos.kafka.PedidoEventPublisher;
import com.elcoshop.pedidos.model.Pedido;
import com.elcoshop.pedidos.repository.PedidoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

	private final PedidoRepository repository;

	private final PedidoEventPublisher publisher;

	public PedidoController(PedidoRepository repository, PedidoEventPublisher publisher) {
		this.repository = repository;
		this.publisher = publisher;
	}

	@GetMapping
	public List<Pedido> listar(@RequestParam(required = false) Long clienteId) {
		return clienteId == null ? repository.findAll() : repository.findByClienteId(clienteId);
	}

	@GetMapping("/{id}")
	public ResponseEntity<Pedido> obtener(@PathVariable Long id) {
		return repository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<Pedido> crear(@RequestBody Pedido pedido) {
		if (pedido.getClienteId() == null || pedido.getProductoId() == null
				|| pedido.getCantidad() == null || pedido.getCantidad() <= 0) {
			publisher.orderKo(pedido, "PEDIDO_INVALIDO");
			return ResponseEntity.badRequest().build();
		}
		pedido.setId(null);
		pedido.setEstado("CREADO");
		pedido.setFecha(LocalDateTime.now());
		Pedido guardado = repository.save(pedido);
		publisher.orderOk(guardado);
		return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
	}

	@PutMapping("/{id}/estado")
	public ResponseEntity<Pedido> cambiarEstado(@PathVariable Long id, @RequestParam String estado) {
		return repository.findById(id).map(p -> {
			p.setEstado(estado);
			return ResponseEntity.ok(repository.save(p));
		}).orElse(ResponseEntity.notFound().build());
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
