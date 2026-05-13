package rs.poslasticarnica.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String naziv;

    @Column(length = 1000)
    private String opis;

    @Column(nullable = false)
    private double cena;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String slika;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "product_ingredients",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "ingredient_id")
    )
    private Set<Ingredient> sastojci = new HashSet<>();

    public Product() {
    }

    public Product(String naziv, String opis, double cena, String slika) {
        this.naziv = naziv;
        this.opis = opis;
        this.cena = cena;
        this.slika = slika;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = naziv;
    }

    public String getOpis() {
        return opis;
    }

    public void setOpis(String opis) {
        this.opis = opis;
    }

    public double getCena() {
        return cena;
    }

    public void setCena(double cena) {
        this.cena = cena;
    }

    public String getSlika() {
        return slika;
    }

    public void setSlika(String slika) {
        this.slika = slika;
    }

    public Set<Ingredient> getSastojci() {
        return sastojci;
    }

    public void setSastojci(Set<Ingredient> sastojci) {
        this.sastojci = sastojci;
    }
}
