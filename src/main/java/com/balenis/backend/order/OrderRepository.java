package com.balenis.backend.order;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.balenis.backend.common.OrderStatus;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // Historial del cliente
    List<Order> findByClienteId(Long clienteId);

    // Listar por estado (pendientes, aceptadas, etc.)
    List<Order> findByEstado(OrderStatus estado);

    // Para AdminStats
    long countByEstado(OrderStatus estado);
}
