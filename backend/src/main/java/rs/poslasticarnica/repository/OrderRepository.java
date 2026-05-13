package rs.poslasticarnica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.poslasticarnica.entity.Order;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);
}
