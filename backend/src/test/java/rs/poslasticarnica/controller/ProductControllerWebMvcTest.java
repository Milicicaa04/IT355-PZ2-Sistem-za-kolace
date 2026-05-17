package rs.poslasticarnica.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import rs.poslasticarnica.dto.ProductResponse;
import rs.poslasticarnica.entity.Product;
import rs.poslasticarnica.security.CustomUserDetailsService;
import rs.poslasticarnica.security.JwtService;
import rs.poslasticarnica.service.ProductService;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getAll_vracaListuProizvoda() throws Exception {
        Product p = new Product("Tart", "opis", 500, "img");
        p.setId(1L);
        when(productService.getAll()).thenReturn(List.of(ProductResponse.from(p, 12)));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].naziv").value("Tart"))
                .andExpect(jsonPath("$[0].cena").value(500.0))
                .andExpect(jsonPath("$[0].prodato").value(12));
    }
}
