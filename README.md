# DesperadoBE

Backend untuk belajar: REST API catatan (notes) dengan autentikasi JWT, dibangun dari nol.

## Stack

| Komponen | Versi |
| --- | --- |
| Java | 21 (Temurin) |
| Kotlin | 2.3.x |
| Spring Boot | 4.1.x |
| Gradle | 9.x (wrapper) |
| PostgreSQL | 17 (via Docker) |
| Flyway | migrasi skema |
| jjwt | 0.12.x (token JWT) |
| Testcontainers | integration test |

## Prasyarat

- JDK 21
- Docker (untuk Postgres lokal dan integration test)
- `make` (opsional, tapi disarankan)

## Menjalankan

```bash
make help        # daftar semua target
make db          # nyalakan Postgres lokal
make run         # jalankan app via Gradle (port 8081)
make test        # unit + integration test (butuh Docker)
make psql        # shell psql ke database
```

Lihat [Makefile](Makefile) untuk daftar lengkap.

---

## Konfigurasi: siapa membaca file apa

Bagian ini sering tertukar. Intinya: **file `.yml` dibaca oleh Spring Boot, file `.env` dibaca oleh Docker Compose. Keduanya tidak saling baca.**

### Peta file

| File | Dibaca oleh | Kapan |
| --- | --- | --- |
| `src/main/resources/application.yml` | Spring Boot (di dalam JVM) | setiap aplikasi start |
| `src/main/resources/application-prod.yml` | Spring Boot | start **dan** profile `prod` aktif |
| `infra/.env` | Docker Compose CLI | saat perintah `docker compose ...` dijalankan |
| `infra/docker-compose.yml` | Docker Compose CLI | idem |

- Docker Compose **tidak pernah** membaca `application.yml`. Ia hanya tahu `infra/docker-compose.yml` dan `infra/.env`.
- Spring Boot **tidak pernah** membaca `infra/.env`. Yang membaca `.env` hanya Compose.
- Konsekuensinya: kalau kamu jalankan `make run` (langsung via Gradle, tanpa Docker), `infra/.env` sama sekali tidak terpakai — nilai yang dipakai murni dari `application.yml`.

### Dua pelaku yang sering dianggap satu

Saat `make up`, sebenarnya ada **dua proses berbeda**:

1. **Docker Compose** (jalan di Mac kamu) — baca `docker-compose.yml` + `.env`, build image, bikin container, isi env var, nyalakan container. Setelah container hidup, tugasnya selesai.
2. **Aplikasi Spring** (jalan DI DALAM container) — proses terpisah. Karena jar-nya sudah membungkus `application.yml`, **aplikasi inilah** yang membaca `application.yml` — bukan Compose.

Timeline `make up`:

```
HOST (Mac) — Docker Compose
 1. baca docker-compose.yml
 2. build image dari infra/Dockerfile
      COPY src/ + bootJar  ->  application.yml MASUK KE DALAM jar
 3. baca infra/.env -> substitusi ${...} -> set environment: container
 4. create + start container -> Compose selesai (keluar karena -d)
 ─────────────────────────────────────────────────────
 DI DALAM CONTAINER — proses baru (JVM / Spring Boot)
 5. ENTRYPOINT: java -jar app.jar
 6. Spring start -> baca application.yml DARI DALAM jar
 7. baca env var yang dititipkan Compose
 8. Environment terbentuk -> aplikasi siap
```

Jadi "Compose cuma baca `.env`" dan "`application.yml` dibaca" **dua-duanya benar** — pembacanya beda. Compose tidak pernah menyentuh `application.yml`; yang membacanya adalah aplikasi yang dijalankan *oleh* container.

Buktikan:

```bash
make up
docker compose -f infra/docker-compose.yml exec app sh -c \
  'unzip -p app.jar BOOT-INF/classes/application.yml'
```

### `application.yml` kapan jalannya?

Dibaca Spring Boot **saat aplikasi start**, tepat sebelum bean-spring dibuat (bagian dari penyiapan *Environment*). Urutannya kira-kira: start JVM → Spring baca file config → bikin Environment → Flyway jalan → Hibernate init → bean siap → Tomcat listen.

### Urutan prioritas properti (tertinggi → terendah)

1. Command-line argument (`--server.port=9090`)
2. Environment variable (mis. `SPRING_DATASOURCE_URL`)
3. System property JVM (`-D...`)
4. `application-{profile}.yml`
5. `application.yml`
6. Nilai default di kode

Jadi env var **menimpa** isi `.yml`. Itulah cara Docker/cloud mengubah konfigurasi tanpa menyentuh kode.

### Alur di Docker

```
infra/.env ──(substitusi ${...})──> docker-compose.yml ──(environment:)──> env var container ──(relaxed binding)──> Spring
```

Contoh di [infra/docker-compose.yml](infra/docker-compose.yml):

```yaml
environment:
  - SPRING_DATASOURCE_URL=jdbc:postgresql://db:5432/${POSTGRES_DB:-desperadobe}
  - SPRING_DATASOURCE_PASSWORD=${POSTGRES_PASSWORD:-postgres}
```

Poin penting:

- `${POSTGRES_DB:-desperadobe}` = ambil var `POSTGRES_DB` dari `.env`; kalau kosong pakai `desperadobe`.
- **Relaxed binding**: env var `SPRING_DATASOURCE_PASSWORD` otomatis dipetakan Spring ke properti `spring.datasource.password`. Jadi `.yml` tidak perlu diubah.
- `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` adalah env var milik **image `postgres`**, bukan properti Spring. Spring hanya tahu `SPRING_DATASOURCE_*`.
- Nama database di sisi Spring mengalir lewat **URL JDBC**, bukan properti terpisah.

### Kenapa nama DB / username / password ada di `.env` DAN `application.yml`

Karena keduanya melayani **dua konsumen berbeda**:

| Nilai | Konsumen | Untuk apa |
| --- | --- | --- |
| `POSTGRES_DB/USER/PASSWORD` di `infra/.env` | image `postgres` (service `db`) | menyiapkan database: bikin DB + user saat container pertama kali jalan |
| `SPRING_DATASOURCE_*` (merujuk `${POSTGRES_*}`) di `app.environment` | aplikasi **di dalam container** | memberi tahu app cara connect ke service `db` |
| `spring.datasource.*` di `application.yml` | aplikasi yang jalan **di host** (`make run`) | memberi tahu app cara connect ke Postgres lokal |

Alasannya dipisah: **mode jalan berbeda, host DB berbeda.**

- `make run` (di host, tanpa Docker): DB ada di `localhost:5432`, tidak ada env var yang disuntik siapa pun -> nilai dipakai dari `application.yml`.
- `make up` (di container): DB ada di `db:5432` (nama service di jaringan Compose), bukan `localhost` -> URL harus berbeda, jadi Compose **menimpa** nilai `application.yml` lewat `SPRING_DATASOURCE_URL`.

Ingat aturan prioritas: env var > `application.yml`. Jadi di mode Docker, nilai dari Compose yang menang; nilai di `application.yml` "ter-shadow" (tidak terpakai) di mode itu.

Implikasinya: kredensial di dua tempat itu **harus sama** kalau kamu ingin `make run` dan `make up` menunjuk database yang sama. Ini duplikasi — trade-off dari mendukung dua mode jalan. Kalau mau satu sumber, opsinya mis. taruh kredensial hanya di env var dan jalankan `make run` dengan env inline, atau buat profile khusus per mode.

### Di lokal

| Perintah | Profile | Datasource | Port |
| --- | --- | --- | --- |
| `make run` | default | dari `application.yml` | 8081 |
| `make run-prod` | `prod` | `application-prod.yml` + override env URL | 8080 |

`SPRING_PROFILES_ACTIVE` memilih profile mana yang aktif.

### Deploy ke cloud (mis. Heroku / platform lain)

Pola: **secret (password, URL, token) lewat environment variable platform; config non-secret per-environment (port, log level) lewat profile `.yml`.**

Platform menyuntikkan env var, Spring membacanya via relaxed binding. Contoh pengecualian: Heroku memberi `DATABASE_URL` dengan skema `postgres://`, sedangkan JDBC butuh `jdbc:postgresql://` — jadi tidak bisa langsung dipakai, perlu dipetakan/ditransformasi.

### Ringkasan .env

- `infra/.env` — nilai asli, **tidak di-commit** (ada di [.gitignore](.gitignore)).
- `infra/.env.example` — template kosong, **di-commit** sebagai contoh. Copy jadi `.env` lalu isi.

---

## Database & Flyway

Migrasi ada di [src/main/resources/db/migration](src/main/resources/db/migration), nama berpola `V<versi>__<deskripsi>.sql`.

**Kapan jalan:** otomatis setiap aplikasi start. Spring Boot (autoconfigure Flyway) membaca folder itu, membandingkan dengan tabel `flyway_schema_history`, lalu hanya menjalankan file yang belum pernah dijalankan. Baru setelah itu Hibernate init dengan `ddl-auto: validate`.

**Default (dari Spring Boot, bisa di-override lewat `spring.flyway.*`):**

| Hal | Default |
| --- | --- |
| Lokasi | `classpath:db/migration` |
| Prefix versi | `V` |
| Pemisah | `__` (dua garis bawah) |
| Ekstensi | `.sql` |
| Tabel riwayat | `flyway_schema_history` |

**Aturan:**

- File yang **sudah dijalankan tidak boleh diubah atau di-rename** — Flyway menyimpan checksum dan akan gagal validasi (aplikasi tidak start).
- Migrasi bersifat satu arah (forward-only). Untuk membalikkan, buat migrasi baru.
- Nama file yang tidak cocok pola di atas akan **diabaikan** tanpa peringatan.
- `ddl-auto: validate` hanya **memeriksa** entity cocok dengan skema; ia tidak pernah mengubah DB.

---

## Auth

Skema: **JWT stateless**. Password disimpan sebagai hash BCrypt (`$2a$...`), tidak pernah plaintext.

- `POST /api/auth/register` — daftar user baru → 201
- `POST /api/auth/login` — verifikasi kredensial, terbitkan token → 200
- `GET /api/auth/me` — identitas dari token (butuh header `Authorization`)

Endpoint `/api/notes/**` wajib menyertakan header:

```
Authorization: Bearer <token>
```

Token ditandatangani dengan secret dari properti `app.jwt.secret` (diisi env var `JWT_SECRET` di produksi; di lokal ada default untuk dev). Karena `HS256` butuh kunci minimal 32 byte, secret default di lokal pun panjangnya ≥ 32 karakter.

### Alur JWT

**A. Login — dapat token**

```
POST /api/auth/login
  -> AuthorizationFilter   : permitAll (tidak butuh token)
  -> AuthController.login  -> LoginUseCase
       1. userRepository.findByEmail(email)      # satu-satunya SELECT di alur ini
       2. passwordEncoder.matches(raw, hash)     # verifikasi bcrypt
       3. jwtService.generateToken(id, email)    # payload: sub, email, iat, exp; signWith(key)
  -> LoginResponse { accessToken, tokenType }
```

**B. Request ber-token**

```
GET /api/notes    Authorization: Bearer <token>
  -> SecurityContextHolderFilter  : siapkan SecurityContext kosong (stateless)
  -> JwtAuthenticationFilter      : parse token -> set SecurityContext.authentication
  -> AuthorizationFilter          : cek aturan authorizeHttpRequests
         gagal  -> 401 (authenticationEntryPoint) / 403 (accessDeniedHandler)
         lolos  -> DispatcherServlet -> Controller
  -> @AuthenticationPrincipal principal: AuthenticatedUser
```

Rantai filter di atas dirakit **sekali saat startup** oleh bean `SecurityFilterChain` di `SecurityConfig`, lalu dijalankan **tiap request** oleh `FilterChainProxy` (didaftarkan Spring Boot sebagai filter servlet bernama `springSecurityFilterChain`).

Verifikasi token (signature + `exp`) **dilakukan lokal, tanpa DB dan tanpa network**, di `JwtService.parse()` — yaitu pada tiap request ber-token, bukan sekali saat login. Token kedaluwarsa melempar `ExpiredJwtException` (subclass `JwtException`) -> authentication tidak dipasang -> 401.

Setelah login server tidak menyimpan apa pun (tidak ada session). Itu inti **stateless**: identitas dibawa ulang oleh client di tiap request dan diverifikasi dari tanda tangannya. Database hanya disentuh saat login dan saat benar-benar butuh data user.

Respons 401/403 memakai bentuk yang sama dengan error lain (`ErrorResponse`), supaya client cukup punya satu cara parsing error.

---

## Struktur paket

```
com.isas.desperadobe
├── api              # ErrorResponse, GlobalExceptionHandler (lintas fitur)
├── config           # SecurityConfig
├── auth
│   ├── api          # AuthController, request/response DTO
│   ├── application  # JwtService, LoginUseCase
│   ├── domain       # AuthenticatedUser, InvalidCredentialsException
│   └── security     # JwtAuthenticationFilter
├── note
│   ├── api          # NoteController, DTO
│   ├── application  # Create/List/Update/DeleteNoteUseCase
│   ├── domain       # Note, NoteNotFoundException
│   └── repository   # NoteRepository
└── user
    ├── api          # UserResponse
    ├── application  # CreateUserUseCase
    ├── domain       # User, EmailAlreadyExistsException
    └── repository   # UserRepository
```

Pola tiap fitur: `api` (HTTP) → `application` (use case) → `domain` (model + aturan) → `repository` (akses data).
