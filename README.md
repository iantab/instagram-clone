# Instagram Clone

A full-stack Instagram clone built with Spring Boot and PostgreSQL, deployable to AWS Lambda at zero cost.

## Tech Stack

**Backend** (in `server/`)
- Java 25, Spring Boot 4.0.5
- Spring Data JPA + Hibernate 7
- Spring Security 7 with JWT auth
- PostgreSQL (Neon.tech free tier in production, Docker locally)
- Cloudflare R2 for image storage (S3-compatible, free tier)
- Flyway for database migrations
- AWS Lambda via `aws-serverless-java-container`

## Architecture

```
Client
  |
  |-- POST /api/uploads/presigned-url --> get R2 upload URL
  |-- PUT <presigned-url>             --> upload image directly to R2
  |-- POST /api/posts                 --> create post with image key
  |-- GET  /api/feed                  --> paginated global feed
  |
  v
API Gateway --> Lambda --> Spring Boot
                            |
                            +--> PostgreSQL (Neon.tech)
                            +--> Cloudflare R2 (images)
```

### Request Flow

1. **JWT Filter** extracts and validates the Bearer token, sets the authenticated user
2. **Security Config** checks endpoint authorization (public vs authenticated)
3. **Controller** handles the HTTP request, delegates to a service
4. **Service** contains business logic, manages transactions
5. **Repository** executes database queries via Spring Data JPA

### Database Schema

```
users ---< posts ---< comments
  |          |
  |          +---< likes (unique per user+post)
  |
  +---< follows (self-referential, unique per follower+following)
```

Denormalized counters (`follower_count`, `like_count`, etc.) are updated atomically in the same transaction as inserts/deletes.

### Image Upload Flow

Images are uploaded directly to Cloudflare R2 via presigned URLs, keeping Lambda out of the upload path:

1. Client requests a presigned PUT URL from `POST /api/uploads/presigned-url`
2. Client uploads the file directly to R2
3. Client creates the post with the returned image key

## API Endpoints

### Auth (public)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login, returns JWT |

### Users (public reads, authenticated writes)
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users/{id}` | Get user profile |
| GET | `/api/users/by-username/{username}` | Get user by username |
| PUT | `/api/users/me` | Update own profile |
| GET | `/api/users/{id}/followers` | List followers |
| GET | `/api/users/{id}/following` | List following |

### Posts (public reads, authenticated writes)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/posts` | Create a post |
| GET | `/api/posts/{id}` | Get a post |
| DELETE | `/api/posts/{id}` | Delete own post |
| GET | `/api/users/{id}/posts` | Get user's posts |
| GET | `/api/feed` | Global feed (paginated) |

### Social (authenticated)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/posts/{id}/likes` | Like a post |
| DELETE | `/api/posts/{id}/likes` | Unlike a post |
| POST | `/api/posts/{id}/comments` | Add a comment |
| GET | `/api/posts/{id}/comments` | List comments |
| DELETE | `/api/posts/{id}/comments/{commentId}` | Delete own comment |
| POST | `/api/users/{id}/follow` | Follow a user |
| DELETE | `/api/users/{id}/follow` | Unfollow a user |

### Uploads (authenticated)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/uploads/presigned-url` | Get presigned R2 upload URL |

## Local Development

### Prerequisites

- Java 25
- Docker

### Setup

1. **Start the databases:**

   ```bash
   cd server
   docker compose up -d
   ```

   This starts PostgreSQL 17 on port 5432 and LocalStack (S3-compatible) on port 4566.

2. **Run the application:**

   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=local'
   ```

   Flyway automatically creates all tables on first run.

3. **Test it:**

   ```bash
   # Register
   curl -s -X POST http://localhost:8080/api/auth/register \
     -H 'Content-Type: application/json' \
     -d '{"username":"testuser","email":"test@example.com","password":"password123","displayName":"Test"}'

   # Use the returned token for authenticated requests
   TOKEN="<token from above>"

   # Create a post
   curl -s -X POST http://localhost:8080/api/posts \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer $TOKEN" \
     -d '{"imageKey":"posts/test.jpg","caption":"Hello!"}'

   # Get the feed
   curl -s http://localhost:8080/api/feed
   ```

### Code Formatting

The project uses [Spotless](https://github.com/diffplug/spotless) with Google Java Format. A pre-commit hook auto-formats code on every commit. To run manually:

```bash
./gradlew spotlessApply   # format
./gradlew spotlessCheck   # check without modifying
```

## Production Deployment

### Environment Variables

| Variable | Description |
|----------|-------------|
| `NEON_HOST` | Neon.tech pooler hostname |
| `NEON_DATABASE` | Database name |
| `NEON_USER` | Database user |
| `NEON_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret (min 256 bits) |
| `R2_ENDPOINT` | `https://<account-id>.r2.cloudflarestorage.com` |
| `R2_ACCESS_KEY` | R2 API token access key |
| `R2_SECRET_KEY` | R2 API token secret key |
| `R2_BUCKET` | R2 bucket name |
| `R2_PUBLIC_URL` | Public URL for serving images |

### AWS Lambda

The app deploys as a Docker image to Lambda using `aws-serverless-java-container`. The handler is `ian.insta_clone.StreamLambdaHandler`.

```bash
docker build -t insta-clone server/
```

### Cost

| Service | Free Tier |
|---------|-----------|
| AWS Lambda | 1M requests/month, 400K GB-seconds |
| Neon.tech | 0.5 GB storage, 100 compute hours/month |
| Cloudflare R2 | 10GB storage, 1M writes, 10M reads/month |
| AWS ECR | 500 MB storage |

**Total: $0/month** for a hobby project.

## Project Structure

```
server/src/main/java/ian/insta_clone/
  InstaCloneApplication.java        -- Spring Boot entry point
  StreamLambdaHandler.java          -- AWS Lambda handler
  config/                           -- SecurityConfig, R2Config
  security/                         -- JWT token provider, auth filter
  controller/                       -- REST controllers
  service/                          -- Business logic
  repository/                       -- Spring Data JPA interfaces
  entity/                           -- JPA entities (Lombok)
  dto/request/                      -- Request records with validation
  dto/response/                     -- Response records
  exception/                        -- Global exception handler
```
