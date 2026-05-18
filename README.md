# 🍰 Slatki Kutak — Full-Stack Online Poslastičarnica

**Student:** Milica Milić 5924
**Univerzitet:** Metropolitan | **Predmet:** IT355 — Web sistemi 2
**Tema:** Sistem za upravljanje online poslastičarnicom (Drugi projektni zadatak)

---

## 📝 O Projektu

"Slatki Kutak" je kompletna **full-stack** web aplikacija za online prodaju i upravljanje
poslastičarnicom. Projekat je razvijen kao nadogradnja rada iz prethodnog predmeta — korisnički
interfejs (**React**) je zadržan, dok je mock backend (`json-server`) zamenjen pravim
**Spring Boot REST API** servisom sa relacionom bazom, JWT autentifikacijom i automatizovanim
testovima.

Fokus projekta je na **backend implementaciji**: bezbednost zasnovana na JWT tokenima,
autorizacija po ulogama (RBAC), transakciona konzistentnost podataka i pokrivenost
jediničnim i integracionim testovima.

### Akteri sistema
- **Administrator** — upravlja kolačima i sastojcima, ima uvid u sve narudžbine i statistiku prodaje.
- **Korisnik (Kupac)** — pregleda ponudu, naručuje kolače i prati svoje narudžbine.

---

## 🏛 Arhitektura

```
┌─────────────────────┐         REST / JSON + JWT          ┌──────────────────────────┐
│   React (Vite)      │  ───────────────────────────────▶  │   Spring Boot 3.5        │
│   :5173             │  ◀───────────────────────────────  │   :8080                  │
│   Axios + JWT       │                                     │   Spring Security / JPA  │
└─────────────────────┘                                     └────────────┬─────────────┘
                                                                          │
                                                                  ┌───────▼────────┐
                                                                  │   H2 baza      │
                                                                  └────────────────┘
```

Slojevita organizacija backend-a: `controller` → `service` (`@Transactional`) →
`repository` (Spring Data JPA) → `entity`, uz `security` (JWT filter, RBAC) i `dto` za
razdvajanje internog modela od API ugovora.

---

## 🚀 Ključne Funkcionalnosti

### 1. JWT Autentifikacija i Autorizacija
- `/api/auth/login` vraća potpisani **JWT token** koji se šalje u `Authorization: Bearer` headeru.
- Lozinke se u bazi čuvaju heširane pomoću **BCrypt** enkodera.
- **RBAC** — rute su zaštićene po ulogama: samo `ADMIN` može da dodaje/menja/briše kolače i
  sastojke i da vidi sve narudžbine; obični korisnici dobijaju `403 Forbidden`.

### 2. Pet entiteta i relacioni model
`User`, `Product`, `Ingredient`, `Order`, `OrderItem` — sa `@ManyToMany` vezom proizvod–sastojci
i `@OneToMany` vezom narudžbina–stavke.

### 3. Transakciona logika i integritet podataka
Servisni sloj je obeležen `@Transactional`. Ukupna cena narudžbine se **računa na serveru**
iz cena proizvoda (klijent ne može da je falsifikuje).

### 4. Dinamički Kalkulator Nutrijenata
Kalorije i gramaža svakog kolača se računaju na osnovu povezanih sastojaka.

### 5. Admin Dashboard & CMS
CRUD nad kolačima (URL ili Base64 slika), upravljanje sastojcima i statistika prodaje
(`prodato` agregirano na backendu iz svih narudžbina).

### 6. Custom Modalni Sistem (Context API)
Globalni sistem za obaveštenja, potvrde brisanja i unos količine pri naručivanju.

---

## 📡 Pregled REST API-ja

| Metoda | Putanja | Pristup | Opis |
|---|---|---|---|
| `POST` | `/api/auth/login` | Javno | Prijava — vraća `{ token, user }` |
| `POST` | `/api/auth/register` | Javno | Registracija novog korisnika |
| `GET` | `/api/products` | Javno | Lista kolača (sa `prodato` i sastojcima) |
| `GET` | `/api/ingredients` | Javno | Lista sastojaka |
| `POST/DELETE` | `/api/products/**` | `ADMIN` | Kreiranje / brisanje kolača |
| `POST/PUT/DELETE` | `/api/ingredients/**` | `ADMIN` | Upravljanje sastojcima |
| `POST` | `/api/orders` | Prijavljen | Kreiranje narudžbine |
| `GET` | `/api/orders/my` | Prijavljen | Narudžbine prijavljenog korisnika |
| `GET` | `/api/orders` | `ADMIN` | Sve narudžbine |

---

## 🧪 Testiranje

### Backend (12 testova)
- **Jedinični (JUnit + Mockito):** `AuthServiceTest`, `OrderServiceTest` — testiranje servisnog
  sloja u izolaciji (`@Mock`, `@InjectMocks`).
- **Integracioni (Spring Boot Test + MockMvc):**
  - `AuthIntegrationTest` (`@SpringBootTest`) — pun tok: login → JWT → RBAC zaštita ruta.
  - `ProductControllerWebMvcTest` (`@WebMvcTest`) — testiranje web sloja.

```bash
cd backend && ./mvnw test
```

### Frontend (8 testova — Vitest + React Testing Library)
- Unit logika kalkulatora, render `ProductCard`, simulacija Login/Register toka (mock API).

```bash
npx vitest run
```

---

## 🛠 Tehnologije

**Backend**
- Java 21, Spring Boot 3.5
- Spring Web (`@RestController`), Spring Data JPA (`JpaRepository`, `@Entity`)
- Spring Security + JWT (jjwt), BCrypt
- H2 (relaciona baza), Hibernate
- JUnit 5, Mockito, Spring Boot Test, MockMvc
- Maven (Maven Wrapper uključen)

**Frontend**
- React 19, Vite
- React Router, Context API
- Formik + Yup (validacija), Framer Motion (animacije)
- Axios (centralna instanca sa JWT interceptorom — `src/api.js`)

---

## 📦 Pokretanje

Potrebna su **dva terminala**.

### 1. Backend
```bash
cd backend
./mvnw spring-boot:run
```
Servis se pokreće na **http://localhost:8080**. Pri prvom pokretanju baza se automatski
popunjava početnim podacima (`DataSeeder`).

> H2 konzola: `http://localhost:8080/h2-console`
> JDBC URL: `jdbc:h2:file:./data/poslasticarnica` · korisnik: `sa` · bez lozinke

### 2. Frontend
```bash
npm install
npm run dev
```
Aplikacija je dostupna na **http://localhost:5173**.

### 🔑 Demo nalozi

| Korisničko ime | Lozinka | Uloga |
|---|---|---|
| `admin` | `admin123` | Administrator |
| `kupac` | `user123` | Korisnik |

---

## 📂 Struktura projekta

```
.
├── backend/                         # Spring Boot REST API
│   └── src/main/java/rs/poslasticarnica/
│       ├── controller/              # @RestController endpointi
│       ├── service/                 # poslovna logika (@Transactional)
│       ├── repository/              # Spring Data JPA
│       ├── entity/                  # JPA entiteti
│       ├── dto/                     # zahtevi/odgovori API-ja
│       ├── security/                # JWT, RBAC, Spring Security config
│       └── config/                  # DataSeeder (početni podaci)
│   └── src/test/java/...            # JUnit/Mockito + MockMvc testovi
└── src/                             # React aplikacija
    ├── pages/  components/  context/
    ├── api.js                       # Axios instanca + JWT interceptor
    └── tests/                       # Vitest testovi
```

---

*Projekat urađen kao deo predispitnih obaveza na Univerzitetu Metropolitan — IT355 Web sistemi 2.*
