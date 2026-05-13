package rs.poslasticarnica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import rs.poslasticarnica.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("select coalesce(sum(oi.kolicina), 0) from OrderItem oi where oi.proizvodId = :proizvodId")
    int sumProdato(@Param("proizvodId") Long proizvodId);
}
