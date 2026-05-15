package rs.poslasticarnica.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.poslasticarnica.dto.OrderRequest;
import rs.poslasticarnica.dto.OrderResponse;
import rs.poslasticarnica.service.OrderService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAll();
    }

    @GetMapping("/my")
    public List<OrderResponse> getMyOrders(Principal principal) {
        return orderService.getForUser(principal.getName());
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request,
                                                Principal principal) {
        OrderResponse created = orderService.create(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
