package rs.poslasticarnica.dto;

import rs.poslasticarnica.entity.User;

public class UserDto {

    private Long id;
    private String username;
    private String email;
    private String role;
    private String ime;
    private String prezime;

    public static UserDto from(User u) {
        UserDto dto = new UserDto();
        dto.id = u.getId();
        dto.username = u.getUsername();
        dto.email = u.getEmail();
        dto.role = u.getRole().name().toLowerCase();
        dto.ime = u.getIme();
        dto.prezime = u.getPrezime();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getIme() {
        return ime;
    }

    public String getPrezime() {
        return prezime;
    }
}
