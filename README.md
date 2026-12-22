# Art Gallery API

**[Live site](https://www.solomiia-art.me)** ·
**[API docs](https://art-gallery-api-production-683f.up.railway.app/swagger-ui/index.html)** ·
**[Frontend code](https://github.com/Kostia20034/art-gallery-frontend)**

Backend REST API for the Art Gallery web application. Built with Spring Boot, it handles artwork management, admin login, and contact form submissions, backed by a PostgreSQL database.


## Features

- 🔐 JWT login for the admin; visitors browse and write without an account
- 🖼️ Full CRUD for artworks (create, read, update, delete)
- 📄 The whole collection in one list for the gallery, pages for the admin list
- 📬 Contact form submission and storage
- ✏️ About page text and photo that the admin edits, with no code change
- ☁️ Image upload to AWS S3
- 🛡️ Spring Security with stateless session management
- 🗄️ PostgreSQL persistence via Spring Data JPA / Hibernate

## Tech Stack

- **Java 21**
- **Spring Boot 3.5**
- Spring Security
- Spring Data JPA / Hibernate
- PostgreSQL
- JWT (jjwt library)
- AWS S3
- Maven

## Getting Started

### Prerequisites

- Java 21+
- PostgreSQL, unless you use the quick start below

### Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Kostia20034/art-gallery-api.git
   cd art-gallery-api
   ```

2. Set the environment variables below.

3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```

The API will start on `http://localhost:8080`.

### Quick start without a database

```bash
./mvnw spring-boot:test-run
```

This uses an in-memory database that is empty on every start. Log in as
`admin@example.com` with the password `test-only-password`. Image upload does not work in this mode;
paste an image address instead.

### Tests

```bash
./mvnw test
```

The tests use the same in-memory database. GitHub runs them on every push.

### Environment Variables

| Variable | Description |
|---|---|
| `DATABASE_URL` | JDBC connection string, e.g. `jdbc:postgresql://host:port/dbname` |
| `DATABASE_USERNAME` | Database username |
| `DATABASE_PASSWORD` | Database password |
| `JWT_SECRET` | Secret key used to sign JWT tokens, at least 32 characters |
| `ADMIN_EMAIL` | The admin's email. Optional, see `ADMIN_PASSWORD` |
| `ADMIN_PASSWORD` | Optional. With `ADMIN_EMAIL`, creates that admin account at startup if it does not exist yet. Never changes an existing account |
| `AWS_ACCESS_KEY_ID` | AWS key for image uploads |
| `AWS_SECRET_ACCESS_KEY` | AWS secret for image uploads |

## API Endpoints

### Auth

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/auth/login` | Public | Admin login; returns a JWT |

There is no sign-up. Only admin accounts can log in.

### Artworks

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/artworks/all` | Public | List every artwork, newest first. Optional `?category=PORTRAIT` |
| GET | `/api/v1/artworks` | Public | List artworks (paginated) |
| GET | `/api/v1/artworks/{id}` | Public | Get a single artwork |
| GET | `/api/v1/artworks/featured` | Public | List featured artworks |
| GET | `/api/v1/artworks/category/{category}` | Public | List one category (paginated) |
| POST | `/api/v1/artworks` | Admin only | Create a new artwork |
| PUT | `/api/v1/artworks/{id}` | Admin only | Update an artwork |
| DELETE | `/api/v1/artworks/{id}` | Admin only | Delete an artwork |

### Contact

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/contact` | Public | Submit a contact form message |
| GET | `/api/v1/contact` | Admin only | Read contact messages |

### About page

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/v1/about` | Public | Get the About page text and photo |
| PUT | `/api/v1/about` | Admin only | Save the About page text and photo |

### Images

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/v1/images/upload` | Admin only | Upload an image of up to 10 MB |

## Authentication

Protected endpoints require a JWT in the `Authorization` header:

```
Authorization: Bearer <your-token-here>
```

Tokens are obtained via `/api/v1/auth/login` and are valid for 24 hours.

## Deployment

This service is deployed on [Railway](https://railway.app), connected to a managed PostgreSQL instance in the same project. Environment variables are configured in the Railway service settings.


## License

This project is for portfolio/educational purposes.
