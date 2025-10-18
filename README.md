# 🧩 Captcha Service (No-Redis) — with Frontend

A self-contained **Spring Boot CAPTCHA microservice** with an integrated **HTML frontend**.  
It generates and validates text-based and image-based CAPTCHAs using an in-memory **Caffeine cache** (no Redis dependency).

---

## 🚀 Overview

This project provides a simple, lightweight CAPTCHA generator and validator suitable for form verification and bot-prevention in web applications.

It is intentionally **stateful (single-instance)** — designed for demos, POCs, or small-scale use cases.  
For production, Redis or another distributed cache can be added easily.

---

## 🏗️ Features

✅ Generate CAPTCHA challenges (math/text questions)  
✅ Optionally render CAPTCHA as Base64 PNG images  
✅ Store correct answers in memory (Caffeine) for limited TTL  
✅ Validate user answers and expire CAPTCHAs after use  
✅ Simple static frontend for demo and testing  
✅ Spring Boot REST API with clear DTO contracts  

---

## 📂 Project Structure

```
captcha-service-noredis-image-with-frontend/
│
├── pom.xml                                 # Maven build config
├── src/
│   ├── main/
│   │   ├── java/com/example/captcha/
│   │   │   ├── CaptchaServiceApplication.java     # Main entry point
│   │   │   ├── controller/CaptchaController.java  # REST endpoints
│   │   │   ├── service/CaptchaService.java        # Core CAPTCHA logic
│   │   │   └── dto/                              # Request/Response DTOs
│   │   └── resources/
│   │       ├── application.yml                   # Config file
│   │       └── static/index.html                 # Frontend demo page
│   └── test/ (empty)
```

---

## ⚙️ Configuration

`src/main/resources/application.yml`
```yaml
server:
  port: 5000

spring:
  cache:
    type: caffeine

captcha:
  ttl-seconds: 180
```

**Configurable settings:**
| Property | Description | Default |
|-----------|--------------|----------|
| `server.port` | HTTP port the app runs on | 5000 |
| `spring.cache.type` | Cache provider | caffeine |
| `captcha.ttl-seconds` | CAPTCHA expiration time (seconds) | 180 |

---

## 🧠 API Reference

### 1️⃣ `POST /captcha/generate`

**Description:** Generate a new CAPTCHA challenge.

**Request Body:**
```json
{
  "asImage": false,
  "difficulty": "L1"
}
```

**Response:**
```json
{
  "captchaId": "uuid-string",
  "question": "8 + 3 = ?",
  "imageBase64": "iVBORw0K...",  // only if asImage=true
  "expiresIn": 180
}
```

**Example cURL:**
```bash
curl -X POST http://localhost:5000/captcha/generate   -H "Content-Type: application/json"   -d '{"asImage":false,"difficulty":"L1"}'
```

---

### 2️⃣ `POST /captcha/validate`

**Description:** Validate a user's answer for a given CAPTCHA ID.

**Request Body:**
```json
{
  "captchaId": "uuid-string",
  "answer": "11"
}
```

**Response (Success):**
```json
{
  "success": true,
  "message": "CAPTCHA validated successfully."
}
```

**Response (Failure):**
```json
{
  "success": false,
  "message": "Incorrect answer or expired CAPTCHA."
}
```

---

## 💻 Frontend (Demo UI)

A minimal demo is included in `src/main/resources/static/index.html`.

To test:
1. Run the backend.
2. Open a browser at [http://localhost:5000/](http://localhost:5000/).
3. Generate a CAPTCHA and submit your answer via the form.

---

## 🧩 How to Run

### 🪶 Prerequisites
- **Java 17+**
- **Maven 3.x**

### 🧱 Build & Run
```bash
mvn clean package
java -jar target/captcha-service-noredis-0.0.1-SNAPSHOT.jar
```

or directly via Maven:

```bash
mvn spring-boot:run
```

The service starts at:  
👉 `http://localhost:5000/`

---

## 🧰 Example Workflow

1. `POST /captcha/generate` → Receive a challenge and `captchaId`
2. Display question or image to user
3. User submits answer → `POST /captcha/validate`
4. If correct → success message, else → invalid/expired

---

## 🧱 Technical Stack

| Component | Description |
|------------|--------------|
| **Java 17+** | Base language |
| **Spring Boot 3.x** | Application framework |
| **Caffeine Cache** | Local cache for CAPTCHA storage |
| **Base64 Image Rendering** | For image-based CAPTCHAs |
| **HTML/CSS/JS** | Frontend demo |

---

## 🔒 Security & Limitations

⚠️ **Current Implementation:**
- Uses in-memory cache → Not distributed-safe (single-instance only)
- CAPTCHA valid for `180s`
- No brute-force / IP rate limiting

🔐 **Recommendations:**
- Replace Caffeine with Redis for clustered deployments
- Add rate-limiting and logging for suspicious validation attempts
- Implement audio CAPTCHA for accessibility
- Serve over HTTPS in production

---

## 🧾 Future Improvements

✅ Add Redis-backed storage for scalability  
✅ Containerize with Docker + add docker-compose  
✅ Integrate rate limiting and monitoring  
✅ Add noise/distortion in CAPTCHA image generation  
✅ Provide audio CAPTCHA support  
✅ Add CI/CD & automated tests  

---

## 🐳 Example Dockerfile (Optional)

```dockerfile
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/captcha-service.jar .
EXPOSE 5000
CMD ["java", "-jar", "captcha-service.jar"]
```

Build and run:
```bash
docker build -t captcha-service .
docker run -p 5000:5000 captcha-service
```

---

## 🧪 Testing

### Generate CAPTCHA:
```bash
curl -X POST http://localhost:5000/captcha/generate   -H "Content-Type: application/json"   -d '{"asImage":true,"difficulty":"L1"}'
```

### Validate CAPTCHA:
```bash
curl -X POST http://localhost:5000/captcha/validate   -H "Content-Type: application/json"   -d '{"captchaId":"uuid-here","answer":"11"}'
```

---

## 🧩 License

This project is open for demonstration and internal evaluation purposes.  
For production deployment or commercial use, integrate with Redis and review compliance and security requirements.

---

**Maintainer:** `Team Captcha`  
📧 *support@example.com*  
🌐 *https://example.com*

---

> “Simple. Fast. Secure. CAPTCHA for everyone.”
