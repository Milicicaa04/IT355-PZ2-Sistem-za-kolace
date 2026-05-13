package rs.poslasticarnica.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ingredients")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String naziv;

    private String gramaza;

    private int kalorije;

    public Ingredient() {
    }

    public Ingredient(String naziv, String gramaza, int kalorije) {
        this.naziv = naziv;
        this.gramaza = gramaza;
        this.kalorije = kalorije;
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

    public String getGramaza() {
        return gramaza;
    }

    public void setGramaza(String gramaza) {
        this.gramaza = gramaza;
    }

    public int getKalorije() {
        return kalorije;
    }

    public void setKalorije(int kalorije) {
        this.kalorije = kalorije;
    }
}
