package rs.poslasticarnica.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.poslasticarnica.dto.OrderItemRequest;
import rs.poslasticarnica.dto.OrderRequest;
import rs.poslasticarnica.dto.OrderResponse;
import rs.poslasticarnica.entity.Order;
import rs.poslasticarnica.entity.OrderItem;
import rs.poslasticarnica.entity.Product;
import rs.poslasticarnica.entity.User;
import rs.poslasticarnica.exception.ResourceNotFoundException;
import rs.poslasticarnica.repository.OrderRepository;
import rs.poslasticarnica.repository.ProductRepository;
import rs.poslasticarnica.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                         UserRepository userRepository,
                         ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderResponse create(String username, OrderRequest req) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Korisnik nije pronađen"));

        Order order = new Order();
        order.setUser(user);
        order.setDatum(LocalDate.now());
        order.setStatus("U obradi");

        double ukupno = 0;
        for (OrderItemRequest s : req.getStavke()) {
            Product product = productRepository.findById(s.getProizvodId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Kolač nije pronađen: " + s.getProizvodId()));
            OrderItem item = new OrderItem(product.getId(), product.getNaziv(), s.getKolicina());
            order.addStavka(item);
            ukupno += product.getCena() * s.getKolicina();
        }
        order.setUkupnaCena(ukupno);

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAll() {
        return orderRepository.findAll().stream().map(OrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getForUser(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Korisnik nije pronađen"));
        return orderRepository.findByUserId(user.getId()).stream()
                .map(OrderResponse::from).toList();
    }
}
