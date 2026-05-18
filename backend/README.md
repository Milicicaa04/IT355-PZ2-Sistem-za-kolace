# 🍰 Slatki Kutak — Spring Boot Backend (IT355 PZ2)

REST API backend za aplikaciju "Slatki Kutak", razvijen u **Spring Boot 3.5** (Java 21).

## Tehnologije i koncepti

| Zahtev | Implementacija |
|---|---|
| Spring Web `@RestController` | [`controller/`](src/main/java/rs/poslasticarnica/controller) — Auth, Product, Ingredient, Order |
| Spring Data JPA `@Entity` / `JpaRepository` | 5 entiteta: `User`, `Product`, `Ingredient`, `Order`, `OrderItem` + `repository/` |
| Relaciona baza | **H2** (file-based: `./data/poslasticarnica.mv.db`) |
| Spring Security + JWT | `/api/auth/login` vraća JWT; `JwtAuthenticationFilter` validira token |
| BCrypt | `BCryptPasswordEncoder` bean u `SecurityConfig` |
| RBAC | Uloge `ADMIN` / `USER`; zaštita ruta po metodi i putanji |
| `@Transactional` | Servisni sloj (`service/`) |
| JUnit + Mockito | `AuthServiceTest`, `OrderServiceTest` (unit testovi servisa) |
| Spring Boot Test + MockMvc | `ProductControllerWebMvcTest` (`@WebMvcTest`), `AuthIntegrationTest` (`@SpringBootTest`) |

## Pokretanje

```bash
cd backend
./mvnw spring-boot:run
```

Backend sluša na **http://localhost:8080**.
Pri prvom pokretanju baza se automatski popunjava (`DataSeeder`).

- H2 konzola: http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:file:./data/poslasticarnica`, korisnik `sa`, bez lozinke

## Testovi

```bash
cd backend
./mvnw test
```

(12 testova: 4 unit + 8 integracionih/web)

## Demo nalozi (seed)

| Korisničko ime | Lozinka | Uloga |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `kupac` | `user123` | USER |
| `micka` | `mickamicka` | USER |

## Pregled API-ja

| Metoda | Putanja | Pristup |
|---|---|---|
| POST | `/api/auth/login` | javno — vraća `{ token, user }` |
| POST | `/api/auth/register` | javno |
| GET | `/api/products`, `/api/ingredients` | javno |
| POST/PUT/DELETE | `/api/products/**`, `/api/ingredients/**` | ADMIN |
| POST | `/api/orders` | prijavljen korisnik |
| GET | `/api/orders/my` | prijavljen korisnik |
| GET | `/api/orders` | ADMIN |
