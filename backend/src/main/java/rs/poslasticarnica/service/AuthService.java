package rs.poslasticarnica.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rs.poslasticarnica.dto.AuthResponse;
import rs.poslasticarnica.dto.LoginRequest;
import rs.poslasticarnica.dto.RegisterRequest;
import rs.poslasticarnica.dto.UserDto;
import rs.poslasticarnica.entity.Role;
import rs.poslasticarnica.entity.User;
import rs.poslasticarnica.exception.BadRequestException;
import rs.poslasticarnica.exception.ResourceNotFoundException;
import rs.poslasticarnica.repository.UserRepository;
import rs.poslasticarnica.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserDto register(RegisterRequest req) {
        if (userRepository.existsByUsernameIgnoreCase(req.getUsername())) {
            throw new BadRequestException("Korisničko ime je već zauzeto!");
        }
        User user = new User(
                req.getUsername(),
                passwordEncoder.encode(req.getPassword()),
                req.getEmail(),
                Role.USER,
                req.getIme(),
                req.getPrezime()
        );
        return UserDto.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Korisnik nije pronađen"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, UserDto.from(user));
    }
}
