package rs.poslasticarnica.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.poslasticarnica.entity.Ingredient;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
}
