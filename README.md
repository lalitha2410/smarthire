# SmartHire — Job Application Pipeline Tracker

A full-stack job application tracking system built with **Java 17**, **Spring Boot 3**, **MySQL**, and **JWT authentication**.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| Security | Spring Security + JWT |
| Database | MySQL 8 |
| ORM | Spring Data JPA + Hibernate |
| Build | Maven |
| Frontend | Vanilla HTML/CSS/JS |

---

## Features

- Track job applications through a full pipeline: Applied → Screening → Interview → Technical → Offer → Accepted/Rejected
- Full stage history — every stage change is recorded with timestamp and notes
- Analytics dashboard — response rate, offer rate, breakdown by stage and priority
- Priority levels (High/Medium/Low) per application
- Follow-up date tracking with overdue highlighting
- Contact management per application
- Search, filter by stage, priority, and sort
- JWT-based authentication

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+

### 1. Create database
```sql
CREATE DATABASE smarthire;
```

### 2. Update credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Run
```bash
mvn spring-boot:run
```

API runs on `http://localhost:8081`

### 4. Frontend
Open `frontend/index.html` in browser.

---

## API Endpoints

### Auth
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register |
| POST | `/api/auth/login` | Login, returns JWT |

### Applications
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/applications` | Create application |
| GET | `/api/applications` | List (paginated, filterable) |
| GET | `/api/applications/{id}` | Get by ID |
| PUT | `/api/applications/{id}` | Update |
| PATCH | `/api/applications/{id}/stage` | Update stage only |
| DELETE | `/api/applications/{id}` | Delete |

### Analytics
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/analytics` | Get user analytics |

---

## Query Parameters — GET /api/applications

| Param | Example |
|---|---|
| `stage` | `?stage=INTERVIEW` |
| `priority` | `?priority=HIGH` |
| `search` | `?search=google` |
| `page` | `?page=0` |
| `size` | `?size=10` |
| `sortBy` | `?sortBy=createdAt` |

---

## Deploying to Railway

1. Push to GitHub
2. railway.app → New Project → Deploy from GitHub
3. Add MySQL plugin
4. Set env vars: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
