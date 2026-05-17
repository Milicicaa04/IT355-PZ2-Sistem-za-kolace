package rs.poslasticarnica.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String login(String username, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();
        JsonNode node = objectMapper.readTree(res.getResponse().getContentAsString());
        return node.get("token").asText();
    }

    @Test
    void login_pogresnaLozinka_vraca401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"pogresno\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void javniGet_ponuda_dostupanBezTokena() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void zasticenaRuta_bezTokena_odbijena() throws Exception {
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"X\",\"cena\":100,\"slika\":\"img\"}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void adminMozeDaKreiraProizvod() throws Exception {
        String token = login("admin", "admin123");
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"Novi Kolač\",\"opis\":\"test\",\"cena\":300,\"slika\":\"img\",\"sastojciIds\":[]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.naziv").value("Novi Kolač"));
    }

    @Test
    void obicanKorisnik_nemaPravoDaKreiraProizvod_403() throws Exception {
        String token = login("kupac", "user123");
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"naziv\":\"Hack\",\"cena\":1,\"slika\":\"img\",\"sastojciIds\":[]}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void korisnikMozeDaNaruci_iVidiSvojeNarudzbine() throws Exception {
        String token = login("kupac", "user123");
        mockMvc.perform(get("/api/orders/my")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
