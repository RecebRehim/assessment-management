# Assessment Management System

Kiçik, strukturlaşdırılmış Spring Boot backend: istifadəçi müəyyən obyekt üçün qiymətləndirmə yaradır, nəticəni saxlayır və (istəyə bağlı) LLM ilə qısa mətn xülasəsi alır.

LLM **score-u dəyişmir** və **business qərarı vermir**. `FAIL` / `PASS` / `EXCELLENT` statusu yalnız server tərəfində, `0–100` bal əsasında hesablanır.

## Texnologiyalar

- Java 21
- Spring Boot 4.1
- Spring Web MVC, Spring Data JPA, Spring Validation, Spring Security
- PostgreSQL 16
- JUnit 5, Mockito, MockMvc
- Docker / Docker Compose
- GitHub Actions (build + tests)

## Arxitektura

```
Client
  → Controller
    → Service (business logic)
      → Repository
        → PostgreSQL
```

- Controller yalnız HTTP-ni qəbul edir və DTO qaytarır.
- Service qatında validation-dan sonrakı qaydalar yaşayır: unikal email, bir assessment üçün bir nəticə, score-dan `resultStatus` hesablanması.
- Repository yalnız data access-dir.
- Security HTTP Basic ilə `ADMIN` və `ANALYST` rollarını ayırır.

### Rollar

| Əməliyyat | ADMIN | ANALYST |
| --- | --- | --- |
| `POST /users` | bəli | xeyr |
| `POST /assessments`, `PUT /assessments/{id}` | bəli | xeyr |
| `POST /assessments/{id}/result` | bəli | xeyr |
| `GET /assessments`, `GET /assessments/{id}` | bəli | bəli |
| `GET /assessments/{id}/result` | bəli | bəli |
| `POST /assessments/{id}/ai-summary` | bəli | bəli |

Nəticə statusu:

- `0–49` → `FAIL`
- `50–79` → `PASS`
- `80–100` → `EXCELLENT`

## Necə işə salınır

### Docker (tövsiyə olunur)

```bash
docker compose up --build
```

API: `http://localhost:8080`

Default istifadəçilər (yalnız local/demo):

- ADMIN: `admin@assessment.local` / `Admin123!`
- ANALYST: `analyst@assessment.local` / `Analyst123!`

### Local (PostgreSQL ayrıca)

1. PostgreSQL-də `assessment` bazası yaradın.
2. Lazım olsa env dəyişənlərini qoyun:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/assessment
SPRING_DATASOURCE_USERNAME=assessment
SPRING_DATASOURCE_PASSWORD=assessment
```

3. Tətbiqi işə salın:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## API endpoint-lər

Bütün endpoint-lər HTTP Basic tələb edir.

### Users

`POST /users`

```json
{
  "name": "Leyla",
  "email": "leyla@example.com",
  "password": "password1",
  "role": "ANALYST"
}
```

### Assessments

`POST /assessments`

```json
{
  "title": "Access review",
  "description": "Quarterly access review"
}
```

`GET /assessments`

`GET /assessments/{id}`

`PUT /assessments/{id}`

```json
{
  "title": "Access review",
  "description": "Updated description",
  "status": "ACTIVE"
}
```

`POST /assessments/{id}/result`

```json
{
  "score": 81
}
```

`GET /assessments/{id}/result`

`POST /assessments/{id}/ai-summary`

AI xülasəsi üçün lokal Ollama lazımdır (`http://localhost:11434`, default model: `llama3.2`). Ollama yoxdursa endpoint `503` qaytarır; mövcud score və `resultStatus` dəyişmir.

Nümunə:

```bash
curl -u admin@assessment.local:Admin123! ^
  -H "Content-Type: application/json" ^
  -d "{\"title\":\"Access review\",\"description\":\"Q1\"}" ^
  http://localhost:8080/assessments
```

Yanlış input zamanı API `application/problem+json` formatında error qaytarır (`400`, `401`, `403`, `404`, `409`, `503`).

## Testləri necə işə salmaq olar

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

Test dəsti:

- Service testləri (JUnit + Mockito)
- Bean validation testləri
- Security slice testləri (`ADMIN` / `ANALYST`)
- API integration test (`@SpringBootTest` + MockMvc)

CI hər `push` və `pull request` zamanı eyni `./mvnw -B verify` əmrini işlədir. Test uğursuz olsa pipeline FAIL olur.
