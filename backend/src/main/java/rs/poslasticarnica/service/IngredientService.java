package rs.poslasticarnica.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.poslasticarnica.dto.IngredientRequest;
import rs.poslasticarnica.entity.Ingredient;
import rs.poslasticarnica.exception.ResourceNotFoundException;
import rs.poslasticarnica.repository.IngredientRepository;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public List<Ingredient> getAll() {
        return ingredientRepository.findAll();
    }

    @Transactional
    public Ingredient create(IngredientRequest req) {
        return ingredientRepository.save(
                new Ingredient(req.getNaziv(), req.getGramaza(), req.getKalorije()));
    }

    @Transactional
    public Ingredient update(Long id, IngredientRequest req) {
        Ingredient ing = ingredientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sastojak nije pronađen: " + id));
        ing.setNaziv(req.getNaziv());
        ing.setGramaza(req.getGramaza());
        ing.setKalorije(req.getKalorije());
        return ingredientRepository.save(ing);
    }

    @Transactional
    public void delete(Long id) {
        if (!ingredientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Sastojak nije pronađen: " + id);
        }
        ingredientRepository.deleteById(id);
    }
}
