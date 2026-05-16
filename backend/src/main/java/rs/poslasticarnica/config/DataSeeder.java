package rs.poslasticarnica.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import rs.poslasticarnica.entity.*;
import rs.poslasticarnica.repository.*;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      IngredientRepository ingredientRepository,
                      ProductRepository productRepository,
                      OrderRepository orderRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ingredientRepository = ingredientRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = new User("admin", passwordEncoder.encode("admin123"),
                "milica@poslasticarnica.rs", Role.ADMIN, "Milica", "Milić");
        User kupac = new User("kupac", passwordEncoder.encode("user123"),
                "kupac@gmail.com", Role.USER, "Marko", "Marković");
        User micka = new User("micka", passwordEncoder.encode("mickamicka"),
                "micka@gmail.com", Role.USER, "Micka", "Mickanovic");
        userRepository.save(admin);
        userRepository.save(kupac);
        userRepository.save(micka);

        Ingredient cokolada = ingredientRepository.save(new Ingredient("Crna čokolada", "50g", 270));
        Ingredient puter = ingredientRepository.save(new Ingredient("Puter", "20g", 140));
        Ingredient jaja = ingredientRepository.save(new Ingredient("Jaja", "1 kom", 70));
        Ingredient brasno = ingredientRepository.save(new Ingredient("Brašno", "40g", 145));
        Ingredient susam = ingredientRepository.save(new Ingredient("Susam", "30", 20));

        Map<String, Product> products = new LinkedHashMap<>();

        Product p1 = new Product("Čokoladna Fantazija",
                "Intenzivan ukus crne čokolade sa mekanim središtem.", 450,
                "https://images.unsplash.com/photo-1624353365286-3f8d62daad51?q=80&w=500");
        p1.setSastojci(Set.of(cokolada, puter, jaja, brasno));
        products.put("Čokoladna Fantazija", productRepository.save(p1));

        Product p2 = new Product("Susam Brownie",
                "Spoj tradicionalnog brownie-a i krckavog pečenog susama.", 380,
                "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?q=80&w=500");
        p2.setSastojci(Set.of(cokolada, puter, brasno, susam));
        products.put("Susam Brownie", productRepository.save(p2));

        Product p3 = new Product("Domaći Keks",
                "Hrskavi keks sa maslacem, idealan uz kafu.", 250,
                "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?q=80&w=500");
        p3.setSastojci(Set.of(puter, jaja, brasno));
        products.put("Domaći Keks", productRepository.save(p3));

        Product p4 = new Product("Tart sa Čokoladom",
                "Prhko testo punjeno kremastim ganašom od crne čokolade.", 550,
                "https://images.unsplash.com/photo-1519915028121-7d3463d20b13?q=80&w=500");
        p4.setSastojci(Set.of(cokolada, puter, brasno));
        products.put("Tart sa Čokoladom", productRepository.save(p4));

        Product p5 = new Product("Slatki Susam Štapić",
                "Lagani desert od lisnatog testa bogato posut susamom.", 180,
                "https://images.unsplash.com/photo-1555507036-ab1f4038808a?q=80&w=500");
        p5.setSastojci(Set.of(brasno, susam));
        products.put("Slatki Susam Štapić", productRepository.save(p5));

        seedOrder(kupac, LocalDate.of(2026, 2, 2), products.get("Čokoladna Fantazija"), 5);
        seedOrder(kupac, LocalDate.of(2026, 2, 2), products.get("Tart sa Čokoladom"), 2);
        seedOrder(admin, LocalDate.of(2026, 2, 2), products.get("Tart sa Čokoladom"), 5);
        seedOrder(kupac, LocalDate.of(2026, 2, 3), products.get("Domaći Keks"), 4);
        seedOrder(micka, LocalDate.of(2026, 2, 3), products.get("Susam Brownie"), 3);
        seedOrder(kupac, LocalDate.of(2026, 2, 7), products.get("Čokoladna Fantazija"), 1);
    }

    private void seedOrder(User user, LocalDate datum, Product product, int kolicina) {
        Order order = new Order();
        order.setUser(user);
        order.setDatum(datum);
        order.setStatus("U obradi");
        order.addStavka(new OrderItem(product.getId(), product.getNaziv(), kolicina));
        order.setUkupnaCena(product.getCena() * kolicina);
        orderRepository.save(order);
    }
}
