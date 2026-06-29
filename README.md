# AI Image Generator

Production-ready full-stack AI image generator with Spring Boot, JWT authentication, role-based authorization, React, MySQL support, Docker, a real OpenAI image provider, and a prompt-aware local renderer for offline development.

## Tech Stack

- Backend: Java 17, Spring Boot 3, Spring Security, JWT, Spring Data JPA, Bean Validation
- Frontend: React, Vite, Axios, responsive CSS
- Database: MySQL in production, H2 for local smoke tests
- AI provider: prompt-aware local renderer by default, OpenAI image generation when `AI_PROVIDER=openai`

## Quick Start

### Backend

```bash
cd backend
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The UI starts at `http://localhost:5173`.

## Environment

Backend variables:

| Variable | Default | Description |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` | Use `mysql` for MySQL configuration |
| `DB_URL` | MySQL URL in docker compose | JDBC URL |
| `DB_USERNAME` | `ai_image_user` | Database username |
| `DB_PASSWORD` | `ai_image_password` | Database password |
| `JWT_SECRET` | dev secret | Set a long random secret in production |
| `JWT_EXPIRATION_MS` | `86400000` | Token lifetime |
| `AI_PROVIDER` | `local` | `local` or `openai` |
| `OPENAI_API_KEY` | empty | Required when `AI_PROVIDER=openai` |
| `OPENAI_IMAGE_MODEL` | `gpt-image-1` | OpenAI image model used by the real provider |
| `APP_BASE_URL` | `http://localhost:8080` | Used to build image URLs |
| `APP_ADMIN_EMAIL` | empty | Optional admin bootstrap email |
| `APP_ADMIN_PASSWORD` | empty | Optional admin bootstrap password |
| `APP_ADMIN_NAME` | `Admin` | Optional admin bootstrap display name |

Frontend variables:

| Variable | Default | Description |
| --- | --- | --- |
| `VITE_API_BASE_URL` | `http://localhost:8080/api` | Backend API URL |

## Docker

```bash
docker compose up --build
```

Frontend: `http://localhost:5173`
Backend: `http://localhost:8080`
MySQL: `localhost:3306`

## API Documentation

See [docs/API.md](docs/API.md).

## Database Schema

See [docs/DATABASE_SCHEMA.md](docs/DATABASE_SCHEMA.md).

## User Flow

Register -> Login -> Enter prompt -> Generate image -> Download -> View history -> Delete image.

## Real Image Generation

For production text-to-image generation, start the backend with:

```bash
cd backend
$env:AI_PROVIDER="openai"
$env:OPENAI_API_KEY="your_api_key"
mvn spring-boot:run
```

The OpenAI provider sends the positive prompt, negative prompt, selected style, resolution, and quality to the image model, then stores the generated PNG under the configured upload directory so gallery history and downloads remain stable. Without `AI_PROVIDER=openai`, the app uses the local renderer for development and automated tests.
