package rs.poslasticarnica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.poslasticarnica.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
