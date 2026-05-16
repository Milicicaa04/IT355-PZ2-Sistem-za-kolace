package rs.poslasticarnica.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import rs.poslasticarnica.dto.RegisterRequest;
import rs.poslasticarnica.dto.UserDto;
import rs.poslasticarnica.entity.Role;
import rs.poslasticarnica.entity.User;
import rs.poslasticarnica.exception.BadRequestException;
import rs.poslasticarnica.repository.UserRepository;
import rs.poslasticarnica.security.JwtService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_kreiraKorisnikaSaHesiranomLozinkom() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("pera");
        req.setPassword("tajna123");
        req.setEmail("pera@test.rs");
        req.setIme("Pera");
        req.setPrezime("Perić");

        when(userRepository.existsByUsernameIgnoreCase("pera")).thenReturn(false);
        when(passwordEncoder.encode("tajna123")).thenReturn("HASH");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDto dto = authService.register(req);

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getRole()).isEqualTo("user");

        verify(passwordEncoder).encode("tajna123");
        verify(userRepository).save(argThat(u ->
                u.getPassword().equals("HASH") && u.getRole() == Role.USER));
    }

    @Test
    void register_bacaGreskuKadaKorisnickoImePostoji() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("admin");

        when(userRepository.existsByUsernameIgnoreCase("admin")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("zauzeto");

        verify(userRepository, never()).save(any());
    }
}
