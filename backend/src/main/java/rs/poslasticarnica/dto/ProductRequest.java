package rs.poslasticarnica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.ArrayList;
import java.util.List;

public class ProductRequest {

    @NotBlank(message = "Naziv je obavezan")
    private String naziv;

    private String opis;

    @NotNull(message = "Cena je obavezna")
    @Positive(message = "Cena mora biti pozitivna")
    private Double cena;

    @NotBlank(message = "Slika je obavezna")
    private String slika;

    private List<Long> sastojciIds = new ArrayList<>();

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

    public Double getCena() {
        return cena;
    }

    public void setCena(Double cena) {
        this.cena = cena;
    }

    public String getSlika() {
        return slika;
    }

    public void setSlika(String slika) {
        this.slika = slika;
    }

    public List<Long> getSastojciIds() {
        return sastojciIds;
    }

    public void setSastojciIds(List<Long> sastojciIds) {
        this.sastojciIds = sastojciIds;
    }
}
