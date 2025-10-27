# 🚀 URL Shortener Service (Spring Boot + H2 Database)

A simple, efficient, and developer-friendly Spring Boot application that shortens long URLs into concise short codes and redirects users to their original destinations.

This project demonstrates clean architecture, modular service design, and real-world Spring Boot best practices — all backed by an in-memory H2 database.

---

## 🧠 Project Overview

| Feature | Description |
|----------|-------------|
| **Purpose** | To generate short, shareable URLs and handle redirection efficiently |
| **Architecture** | RESTful API with layered Spring Boot structure |
| **Database** | H2 (In-memory for testing and dev) |
| **Persistence** | Spring Data JPA |
| **Logging** | SLF4J with Lombok annotations |
| **Build Tool** | Maven |
| **Language** | Java 17+ |

---

## 🧩 Project Structure

```
com.smart.url
│
├── controller
│   └── UrlMappingController.java        # Handles REST endpoints
│
├── service
│   └── UrlMappingService.java           # Core business logic
│
├── entity
│   └── UrlMapping.java                  # Entity class representing DB record
│
├── repository
│   └── UrlMappingRepository.java        # Interface for DB operations
│
└── payload
    └── UrlResponse.java                 # Response payload for shortened URL
```

---

## ⚙️ H2 Database Configuration

**File:** `application.properties`

```properties
spring.datasource.url=jdbc:h2:mem:url_shortener_db
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.jpa.show-sql=true
```

**Access H2 Console:**  
🔗 [http://localhost:8080/h2-console](http://localhost:8080/h2-console)  
➡️ **JDBC URL:** `jdbc:h2:mem:url_shortener_db`  
➡️ **Username:** `sa`  
➡️ **Password:** (leave blank)

---

## 🧱 Dependencies (in `pom.xml`)

```xml
    <dependencies>

        <!-- Core: Spring Web (for REST APIs) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Data JPA (ORM + DB access) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- In-memory Database (for local dev & testing) -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>

        <!-- Lombok (for @Builder, @Getter, @Slf4j, etc.) -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- Bean Validation (for @NotBlank, @Valid, etc.) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Hashids (for generating short unique codes) -->
        <dependency>
            <groupId>org.hashids</groupId>
            <artifactId>hashids</artifactId>
            <version>1.0.3</version>
        </dependency>

        <!-- DevTools (auto reload during development) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- Unit & Integration Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>org.springdoc</groupId>
            <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
            <version>2.0.2</version>
        </dependency>
    </dependencies>
```

---

## 🧩 Controller: `UrlMappingController`

**Package:** `com.smart.url.controller`  
**Description:** Handles API endpoints for shortening and redirecting URLs.

### 🔹 Class Definition

```java
@Slf4j
@RestController
@RequiredArgsConstructor
public class UrlMappingController {

    private final UrlMappingService urlMappingService;

    private static final String MSG_REQUEST_RECEIVED = "Incoming request to shorten URL: {}";
    private static final String MSG_REDIRECT_REQUEST = "Incoming request for redirect with shortCode: {}";

    @PostMapping("/shorten")
    public ResponseEntity<UrlResponse> createShortUrl(@RequestParam String url) {
        log.info(MSG_REQUEST_RECEIVED, url);
        return urlMappingService.generateShortCode(url);
    }

    @GetMapping("/shortUrl")
    public ResponseEntity<?> redirect(@RequestParam String url) {
        log.info(MSG_REDIRECT_REQUEST, url);
        return urlMappingService.redirectToOriginalUrl(url);
    }
}
```

---

## 🧠 Endpoints Documentation

### 1️⃣ **POST /shorten** — Create a Short URL

#### Description
Generate a shortened version of a long URL.

#### Request Parameters
| Name | Type | Required | Description |
|------|------|-----------|-------------|
| `url` | String | ✅ Yes | The original long URL |

#### Example Request
```bash
curl -X POST "http://localhost:8080/shorten?url=https://github.com/java-suraj"
```

#### Example Response
```json
{
  "originalUrl": "https://github.com/java-suraj",
  "shortUrl": "http://localhost:8080/shortUrl?url=WD43Lr",
  "shortCode": "WD43Lr",
  "createdAt": "2025-10-27T21:00:00"
}
```

---

### 2️⃣ **GET /shortUrl** — Redirect to Original URL

#### Description
Redirect to the original long URL using the short code.

#### Request Parameters
| Name | Type | Required | Description |
|------|------|-----------|-------------|
| `url` | String | ✅ Yes | The short code created earlier |

#### Example Request
```bash
curl -X GET "http://localhost:8080/shortUrl?url=WD43Lr"
```

#### Example Response
Redirects to:  
👉 `https://github.com/java-suraj`

---

## 🧪 Testing Procedure

1. **Run Application**
   ```bash
   mvn spring-boot:run
   ```

2. **Open H2 Console**
   - URL: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
   - JDBC URL: `jdbc:h2:mem:url_shortener_db`

3. **Test via CURL / Postman**
   - Create short URL: `POST /shorten?url=https://github.com/java-suraj`
   - Redirect: `GET /shortUrl?url=<shortCode>`

---

## 🧩 Response Object: `UrlResponse.java`

```java
public class UrlResponse {
    private String originalUrl;
    private String shortUrl;
    private String shortCode;
    private LocalDateTime createdAt;
}
```

---

## 🧠 How It Works

1. User sends a **POST request** with a long URL.  
2. The service generates a **unique short code**.  
3. The short URL is stored in H2 and returned.  
4. On accessing the short URL, the app looks up the original URL and redirects.

---

## 💡 Future Enhancements

- Add **expiry date** for short URLs  
- Track **usage analytics** (clicks, source, timestamps)  
- Allow **custom short codes**  
- Integrate with **PostgreSQL** for persistence  
- Add **Swagger UI** for endpoint testing

---

## 👨‍💻 Author

**Suraj Kumar Singh**  
*Spring Boot Developer | Security & Performance Enthusiast*  
🔗 GitHub: [github.com/java-suraj](https://github.com/java-suraj)
