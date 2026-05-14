package rs.poslasticarnica.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class OrderRequest {

    @NotEmpty(message = "Narudžbina mora imati bar jednu stavku")
    @Valid
    private List<OrderItemRequest> stavke = new ArrayList<>();

    public List<OrderItemRequest> getStavke() {
        return stavke;
    }

    public void setStavke(List<OrderItemRequest> stavke) {
        this.stavke = stavke;
    }
}
