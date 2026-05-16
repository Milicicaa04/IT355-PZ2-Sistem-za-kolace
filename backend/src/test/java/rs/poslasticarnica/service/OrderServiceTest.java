package rs.poslasticarnica.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rs.poslasticarnica.dto.OrderItemRequest;
import rs.poslasticarnica.dto.OrderRequest;
import rs.poslasticarnica.dto.OrderResponse;
import rs.poslasticarnica.entity.Order;
import rs.poslasticarnica.entity.Product;
import rs.poslasticarnica.entity.Role;
import rs.poslasticarnica.entity.User;
import rs.poslasticarnica.exception.ResourceNotFoundException;
import rs.poslasticarnica.repository.OrderRepository;
import rs.poslasticarnica.repository.ProductRepository;
import rs.poslasticarnica.repository.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void create_racunaUkupnuCenuNaServeru() {
        User user = new User("kupac", "h", "k@t.rs", Role.USER, "Marko", "M");
        user.setId(1L);
        Product product = new Product("Tart", "opis", 500, "img");
        product.setId(7L);

        OrderItemRequest item = new OrderItemRequest();
        item.setProizvodId(7L);
        item.setKolicina(3);
        OrderRequest req = new OrderRequest();
        req.setStavke(List.of(item));

        when(userRepository.findByUsername("kupac")).thenReturn(Optional.of(user));
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(99L);
            return o;
        });

        OrderResponse res = orderService.create("kupac", req);

        assertThat(res.getUkupnaCena()).isEqualTo(1500.0);
        assertThat(res.getStavke()).hasSize(1);
        assertThat(res.getStavke().get(0).getNaziv()).isEqualTo("Tart");
        assertThat(res.getStatus()).isEqualTo("U obradi");
    }

    @Test
    void create_bacaGreskuKadaProizvodNePostoji() {
        User user = new User("kupac", "h", "k@t.rs", Role.USER, "Marko", "M");
        OrderItemRequest item = new OrderItemRequest();
        item.setProizvodId(404L);
        item.setKolicina(1);
        OrderRequest req = new OrderRequest();
        req.setStavke(List.of(item));

        when(userRepository.findByUsername("kupac")).thenReturn(Optional.of(user));
        when(productRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.create("kupac", req))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
