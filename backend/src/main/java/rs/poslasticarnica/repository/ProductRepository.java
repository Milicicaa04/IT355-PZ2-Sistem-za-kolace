package rs.poslasticarnica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.poslasticarnica.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
