package com.balenis.backend.config;

import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.balenis.backend.common.OrderStatus;
import com.balenis.backend.order.OrderRepository;
import com.balenis.backend.product.ProductRepository;
import com.balenis.backend.user.UserRepository;

@RestController
@RequestMapping("/api/admin/stats")
public class AdminStatsController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public AdminStatsController(UserRepository userRepository,
                                ProductRepository productRepository,
                                OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public Map<String, Object> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsuarios", userRepository.count());
        data.put("totalProductos", productRepository.count());
        data.put("totalOrdenes", orderRepository.count());
        data.put("ordenesPendientes", orderRepository.countByEstado(OrderStatus.PENDING));
        return data;
    }
}
