package rs.poslasticarnica.dto;

import rs.poslasticarnica.entity.Ingredient;
import rs.poslasticarnica.entity.Product;

import java.util.List;

public class ProductResponse {

    private Long id;
    private String naziv;
    private String opis;
    private double cena;
    private String slika;
    private List<Long> sastojciIds;
    private int prodato;

    public static ProductResponse from(Product p, int prodato) {
        ProductResponse r = new ProductResponse();
        r.id = p.getId();
        r.naziv = p.getNaziv();
        r.opis = p.getOpis();
        r.cena = p.getCena();
        r.slika = p.getSlika();
        r.sastojciIds = p.getSastojci().stream().map(Ingredient::getId).toList();
        r.prodato = prodato;
        return r;
    }

    public Long getId() {
        return id;
    }

    public String getNaziv() {
        return naziv;
    }

    public String getOpis() {
        return opis;
    }

    public double getCena() {
        return cena;
    }

    public String getSlika() {
        return slika;
    }

    public List<Long> getSastojciIds() {
        return sastojciIds;
    }

    public int getProdato() {
        return prodato;
    }
}
