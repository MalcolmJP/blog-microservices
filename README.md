# Blogging Platform – Microservices (CSF 302 CA3, Question 2)

A blogging application where users create posts and other users comment on them,
split into **three Spring Boot microservices**, each with its **own PostgreSQL database**,
running in **Docker** and talking to each other with **REST (synchronous)** and
**RabbitMQ events (asynchronous)**.

| Service | Port | Database (own PostgreSQL instance) | Manages |
|---|---|---|---|
| `user-service` | 8081 | `user_db` on `user-db` (host port 5433) | User (id, username, email, bio) |
| `post-service` | 8082 | `post_db` on `post-db` (host port 5434) | Post (id, title, content, publishDate, authorId) |
| `comment-service` | 8083 | `comment_db` on `comment-db` (host port 5435) | Comment (id, text, commentDate, postId, userId) |
| RabbitMQ | 5672 / UI 15672 | – | Event bus (`blog.exchange`) |
| pgAdmin | 5050 | – | GUI for the 3 databases |

Tech: Java 17, Spring Boot 3.3 (Web, Data JPA, Validation, AMQP, Actuator), PostgreSQL 16, RabbitMQ 3.13, Docker Compose.

---

## 1. Architecture

```
                       Postman / client
          ┌────────────────────┼─────────────────────┐
          ▼                    ▼                     ▼
   ┌─────────────┐      ┌─────────────┐      ┌────────────────┐
   │ UserService │      │ PostService │      │ CommentService │
   │    :8081    │      │    :8082    │      │     :8083      │
   └──────┬──────┘      └──────┬──────┘      └───────┬────────┘
          ▼                    ▼                     ▼
       user_db              post_db              comment_db
     (PostgreSQL)         (PostgreSQL)          (PostgreSQL)

   REST (sync):    PostService    -> UserService
                   CommentService -> UserService, PostService
                   PostService    -> CommentService   (post details)
   Events (async): all three publish / consume on RabbitMQ "blog.exchange"
```

### Synchronous communication (REST, Spring `RestClient`)

| Caller | Calls | Why |
|---|---|---|
| PostService | `GET user-service/users/{id}` | Validate the author before creating a post |
| CommentService | `GET user-service/users/{id}` | Validate the user before adding a comment |
| CommentService | `GET post-service/posts/{id}` | Validate the post before adding a comment |
| PostService | `GET user-service/users/{id}` + `GET comment-service/comments/{postId}` | `GET /posts/{id}/details` builds post + author + comments |

If a called service is down, the caller returns **503 Service Unavailable**
(`/posts/{id}/details` still returns the post, with `author = null` / `comments = []`).

### Asynchronous communication (RabbitMQ topic exchange `blog.exchange`)

| Event (routing key) | Published by | Consumed by | Reaction |
|---|---|---|---|
| `user.deleted` | UserService | PostService | Deletes all posts of that user (and publishes `post.deleted` for each) |
| `user.deleted` | UserService | CommentService | Deletes all comments of that user (and publishes `comment.deleted`) |
| `post.deleted` | PostService | CommentService | Deletes all comments on that post |
| `comment.created` | CommentService | PostService | `commentCount + 1` on the post |
| `comment.deleted` | CommentService | PostService | `commentCount - 1` on the post |

Events are JSON, and are only sent **after the database transaction commits**.
Listeners retry 3 times and then drop the message (no infinite requeue loop).

### Comment moderation
A comment containing a banned word (`spam, scam, fake, offensive, idiot` – configurable in
`comment-service/application.properties`) is saved as **FLAGGED** and hidden.
A moderator can **approve** (→ visible) or **reject** (→ hidden) it.
`GET /comments/{postId}` only returns **APPROVED** comments.

---

## 2. How to run

Requirements: **Docker Desktop** (nothing else – Maven and Java run inside Docker).

```bash
cd blog-microservices
docker compose up --build
```

The first build downloads Maven dependencies and takes a few minutes. When you see
`Started UserServiceApplication`, `Started PostServiceApplication` and
`Started CommentServiceApplication` in the logs, everything is ready.

Check that the services are up:

- http://localhost:8081/actuator/health
- http://localhost:8082/actuator/health
- http://localhost:8083/actuator/health

Stop: `Ctrl + C`, then `docker compose down` (add `-v` to also delete the database data).

**Run one service from the IDE (optional):** start only the infrastructure with
`docker compose up user-db post-db comment-db rabbitmq pgadmin`, then run the
`...Application` class. The default `application.properties` already point to
`localhost:5433/5434/5435` and RabbitMQ on `localhost:5672`.

---

## 3. PostgreSQL with pgAdmin

1. Open **http://localhost:5050** and log in with `admin@blog.com` / `admin`.
2. On the left, open **Servers → Blog Microservices**. The three servers
   (`user-db`, `post-db`, `comment-db`) are already registered (from `pgadmin/servers.json`).
3. Click a server and enter the password **`postgres`**.
4. Go to **Databases → user_db / post_db / comment_db → Schemas → public → Tables**.
   The tables (`users`, `posts`, `comments`) are created by Hibernate when the services start.
   Right-click a table → **View/Edit Data → All Rows** to see the data you created in Postman.

The databases are created automatically by Docker (`POSTGRES_DB`). To create one by hand in
pgAdmin instead: right-click **Databases → Create → Database…**, or open the **Query Tool** and run
`CREATE DATABASE user_db;` (same for `post_db` and `comment_db`).

If you add a server manually: Host = `user-db` / `post-db` / `comment-db`, Port = `5432`,
Username = `postgres`, Password = `postgres`.

---

## 4. Testing with Postman

Import `postman/Blog-Microservices.postman_collection.json` and run it with the
**Collection Runner** (folders in order). Ids (`aliceId`, `postId`, …) are saved automatically
and every request has tests.

| Folder | What it shows |
|---|---|
| 0. Actuator | Health, info and metrics of all three services |
| 1. User Service | CRUD, duplicate username → 409, invalid data → 400, unknown → 404 |
| 2. Post Service | CRUD, search, author validated via UserService (unknown author → 404), only the author can edit (403) |
| 3. Comment Service | Add comments (user + post validated via REST), moderation: FLAGGED → approve / reject |
| 4. Sync + Async | `commentCount` updated by events, `/posts/{id}/details` aggregation |
| 5. Delete cascades | Deleting a user removes their posts and comments in the other services via events |

---

## 5. API reference

### User Service – `http://localhost:8081`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/users` | Register a user `{ "username", "email", "bio" }` |
| GET | `/users` | All users |
| GET | `/users/{id}` | One user |
| PUT | `/users/{id}` | Update username / email / bio |
| DELETE | `/users/{id}` | Delete user → publishes `user.deleted` |

### Post Service – `http://localhost:8082`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/posts` | Create a post `{ "title", "content", "authorId" }` (author checked in UserService) |
| GET | `/posts` | All posts, newest first |
| GET | `/posts/{id}` | One post (includes `commentCount`) |
| GET | `/posts/{id}/details` | Post + author (UserService) + comments (CommentService) |
| GET | `/posts/user/{authorId}` | Posts of one author |
| GET | `/posts/search?keyword=spring` | Search posts by title |
| PUT | `/posts/{id}` | Edit a post (`authorId` must be the post's author, else 403) |
| DELETE | `/posts/{id}` | Delete a post → publishes `post.deleted` |

### Comment Service – `http://localhost:8083`
| Method | Endpoint | Description |
|---|---|---|
| POST | `/comments` | Add a comment `{ "text", "postId", "userId" }` (user and post checked via REST) |
| GET | `/comments/{postId}` | Visible (APPROVED) comments of a post |
| GET | `/comments/flagged` | Moderation queue |
| PUT | `/comments/{id}/approve` | Approve a comment |
| PUT | `/comments/{id}/reject` | Reject (hide) a comment |
| DELETE | `/comments/{id}` | Delete a comment → publishes `comment.deleted` |

### Actuator (every service)
`/actuator/health`, `/actuator/info`, `/actuator/metrics`, `/actuator/metrics/http.server.requests`, `/actuator/mappings`

### Errors
Every error has the same JSON shape, e.g.
```json
{
  "timestamp": "2026-12-07T11:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 99",
  "path": "/posts"
}
```
Validation errors (400) also include a `validationErrors` map with each invalid field.

---

## 6. Project structure

```
blog-microservices/
├── docker-compose.yml          # 3 services + 3 PostgreSQL + RabbitMQ + pgAdmin, one Docker network
├── pgadmin/servers.json        # pre-registers the 3 databases in pgAdmin
├── postman/Blog-Microservices.postman_collection.json
├── user-service/
│   ├── Dockerfile              # multi-stage: Maven build -> JRE image
│   ├── pom.xml
│   └── src/main/java/com/blog/userservice/
│       ├── entity/       User
│       ├── repository/   UserRepository (JpaRepository)
│       ├── dto/          UserDTO, ErrorResponse
│       ├── service/      UserService
│       ├── controller/   UserController
│       ├── event/        UserDeletedEvent, UserEventPublisher
│       ├── config/       RabbitMQConfig
│       └── exception/    GlobalExceptionHandler, ...
├── post-service/             (same layers + client/UserClient, client/CommentClient, event/PostEventListener)
└── comment-service/          (same layers + client/UserClient, client/PostClient, event/CommentEventListener)
```

---

## 7. Requirement checklist (Microservices Phase)

| Requirement | Where |
|---|---|
| Split into PostService, UserService, CommentService | `post-service/`, `user-service/`, `comment-service/` |
| Each manages its entity independently | Each service has its own entity, repository, service, controller and DB; other entities are referenced by id only |
| API calls between services (e.g. CommentService validates user via UserService) | `comment-service/.../client/UserClient.java`, `PostClient.java`; `post-service/.../client/UserClient.java` |
| Distinct PostgreSQL database per microservice | `user-db`, `post-db`, `comment-db` in `docker-compose.yml` |
| Dockerize each service and database | `*/Dockerfile` + PostgreSQL containers |
| docker-compose.yml with Docker networking | `docker-compose.yml` (`blog-network`; services reach each other by name, e.g. `http://user-service:8081`) |
| PostgreSQL set up via pgAdmin, end-to-end testing | Section 3 + Postman collection (Section 4) |
| Actuator endpoints in each service | `management.*` in each `application.properties` |
| Synchronous and asynchronous communication | REST via `RestClient` + RabbitMQ events (Section 1) |
