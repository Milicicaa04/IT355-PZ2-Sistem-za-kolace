package rs.poslasticarnica.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class IngredientRequest {

    @NotBlank(message = "Naziv je obavezan")
    private String naziv;

    private String gramaza;

    @NotNull(message = "Kalorije su obavezne")
    @PositiveOrZero(message = "Kalorije ne mogu biti negativne")
    private Integer kalorije;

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

    public Integer getKalorije() {
        return kalorije;
    }

    public void setKalorije(Integer kalorije) {
        this.kalorije = kalorije;
    }
}
