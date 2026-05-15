package rs.poslasticarnica.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.poslasticarnica.dto.ProductRequest;
import rs.poslasticarnica.dto.ProductResponse;
import rs.poslasticarnica.entity.Ingredient;
import rs.poslasticarnica.entity.Product;
import rs.poslasticarnica.exception.ResourceNotFoundException;
import rs.poslasticarnica.repository.IngredientRepository;
import rs.poslasticarnica.repository.OrderItemRepository;
import rs.poslasticarnica.repository.ProductRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository,
                           IngredientRepository ingredientRepository,
                           OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.ingredientRepository = ingredientRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream()
                .map(p -> ProductResponse.from(p, orderItemRepository.sumProdato(p.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kolač nije pronađen: " + id));
        return ProductResponse.from(p, orderItemRepository.sumProdato(p.getId()));
    }

    @Transactional
    public ProductResponse create(ProductRequest req) {
        Product p = new Product(req.getNaziv(), req.getOpis(), req.getCena(), req.getSlika());

        Set<Ingredient> sastojci = new HashSet<>();
        for (Long ingId : req.getSastojciIds()) {
            Ingredient ing = ingredientRepository.findById(ingId)
                    .orElseThrow(() -> new ResourceNotFoundException("Sastojak nije pronađen: " + ingId));
            sastojci.add(ing);
        }
        p.setSastojci(sastojci);

        Product saved = productRepository.save(p);
        return ProductResponse.from(saved, 0);
    }

    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Kolač nije pronađen: " + id);
        }
        productRepository.deleteById(id);
    }
}
