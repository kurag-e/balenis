package com.balenis.backend.order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.balenis.backend.common.OrderStatus;
import com.balenis.backend.product.Product;
import com.balenis.backend.product.ProductRepository;
import com.balenis.backend.security.CustomUserDetails;
import com.balenis.backend.user.User;
import com.balenis.backend.user.UserRepository;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderController(OrderRepository orderRepository,
                           OrderItemRepository orderItemRepository,
                           ProductRepository productRepository,
                           UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    // 🧾 Crear orden (pago simulado)
    @PostMapping
    public Order createOrder(@AuthenticationPrincipal CustomUserDetails currentUser,
                             @RequestBody CreateOrderRequest req) {

        User cliente = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));

        Order order = new Order();
        order.setCliente(cliente);
        order.setDireccionEnvio(req.getDireccionEnvio());
        order.setComentarioCliente(req.getComentarioCliente());
        order.setEstado(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();

        for (CreateOrderRequest.ItemDTO dto : req.getItems()) {
            Product product = productRepository.findById(dto.getProductId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(dto.getQuantity());

            // 💰 BigDecimal en todas partes
            BigDecimal unitPrice = product.getPrecio(); // ya es BigDecimal
            item.setUnitPrice(unitPrice);

            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(dto.getQuantity()));
            item.setSubtotal(subtotal);

            total = total.add(subtotal);
            items.add(item);
        }

        order.setTotal(total);
        order.setItems(items);

        // gracias a cascade = ALL en Order.items, guarda order + items
        return orderRepository.save(order);
    }

    // 👤 Historial del cliente logueado
    @GetMapping("/me")
    public List<Order> myOrders(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return orderRepository.findByClienteId(currentUser.getId());
    }

    // Ver una orden concreta (cliente sólo la suya; admin cualquiera)
    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id,
                          @AuthenticationPrincipal CustomUserDetails currentUser) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Orden no encontrada"));

        boolean isOwner = order.getCliente().getId().equals(currentUser.getId());
        boolean isAdmin = "ADMIN".equals(currentUser.getRol());

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes ver esta orden");
        }

        return order;
    }
}
