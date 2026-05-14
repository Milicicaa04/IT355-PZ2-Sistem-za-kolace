package rs.poslasticarnica.dto;

import rs.poslasticarnica.entity.Order;
import rs.poslasticarnica.entity.OrderItem;

import java.time.LocalDate;
import java.util.List;

public class OrderResponse {

    public static class Stavka {
        private Long proizvodId;
        private String naziv;
        private int kolicina;

        public Stavka(OrderItem i) {
            this.proizvodId = i.getProizvodId();
            this.naziv = i.getNaziv();
            this.kolicina = i.getKolicina();
        }

        public Long getProizvodId() {
            return proizvodId;
        }

        public String getNaziv() {
            return naziv;
        }

        public int getKolicina() {
            return kolicina;
        }
    }

    private Long id;
    private Long userId;
    private LocalDate datum;
    private List<Stavka> stavke;
    private double ukupnaCena;
    private String status;

    public static OrderResponse from(Order o) {
        OrderResponse r = new OrderResponse();
        r.id = o.getId();
        r.userId = o.getUser().getId();
        r.datum = o.getDatum();
        r.stavke = o.getStavke().stream().map(Stavka::new).toList();
        r.ukupnaCena = o.getUkupnaCena();
        r.status = o.getStatus();
        return r;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public List<Stavka> getStavke() {
        return stavke;
    }

    public double getUkupnaCena() {
        return ukupnaCena;
    }

    public String getStatus() {
        return status;
    }
}
