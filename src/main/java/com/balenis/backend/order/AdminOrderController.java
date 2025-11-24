package com.balenis.backend.order;

import java.util.List;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.balenis.backend.common.OrderStatus;

@RestController
@RequestMapping("/api/admin/orders")
@CrossOrigin
public class AdminOrderController {

    private final OrderRepository orderRepository;

    public AdminOrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // 🔎 Listar todas o filtrar por estado: /api/admin/orders?estado=pending
    @GetMapping
    public List<Order> list(@RequestParam(required = false) String estado) {
        if (estado == null || estado.isBlank()) {
            return orderRepository.findAll();
        }
        OrderStatus st = OrderStatus.valueOf(estado.toUpperCase());
        return orderRepository.findByEstado(st);
    }

    // 🔎 Conveniencia: sólo pendientes /api/admin/orders/pending
    @GetMapping("/pending")
    public List<Order> listPending() {
        return orderRepository.findByEstado(OrderStatus.PENDING);
    }

    // 🔎 Ver una orden específica /api/admin/orders/{id}
    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return orderRepository.findById(id).orElseThrow();
    }

    // ✅ Aceptar: PENDING -> ACCEPTED
    // PATCH /api/admin/orders/{id}/accept  (opcionalmente puedes mandar un comentario en el body)
    @PatchMapping("/{id}/accept")
    public Order accept(@PathVariable Long id,
                        @RequestBody(required = false) String comentario) {
        Order o = orderRepository.findById(id).orElseThrow();
        o.setEstado(OrderStatus.ACCEPTED);
        if (comentario != null && !comentario.isBlank()) {
            o.setComentarioAdmin(comentario);
        }
        return orderRepository.save(o);
    }

    // ❌ Rechazar: PENDING -> REJECTED
    // PATCH /api/admin/orders/{id}/reject  (body = comentario opcional)
    @PatchMapping("/{id}/reject")
    public Order reject(@PathVariable Long id,
                        @RequestBody(required = false) String comentario) {
        Order o = orderRepository.findById(id).orElseThrow();
        o.setEstado(OrderStatus.REJECTED);
        o.setComentarioAdmin(comentario);
        return orderRepository.save(o);
    }

    // 📦 Marcar como enviada: ACCEPTED -> SHIPPED
    // PATCH /api/admin/orders/{id}/send
    @PatchMapping("/{id}/send")
    public Order send(@PathVariable Long id) {
        Order o = orderRepository.findById(id).orElseThrow();
        o.setEstado(OrderStatus.SHIPPED);
        return orderRepository.save(o);
    }
}
