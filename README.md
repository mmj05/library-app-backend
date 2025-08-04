# Library Management System - Backend API

A comprehensive **Spring Boot REST API** for a digital library management system with user authentication, book checkout functionality, and administrative features.

## 🚀 Features

### Core Functionality
- **User Authentication & Authorization** - JWT-based authentication with role-based access (USER/ADMIN)
- **Book Management** - Search, checkout, return, and renew books with availability tracking
- **Review System** - Users can rate and review books they've read
- **Payment Integration** - Handle late fees and fines through secure payment processing
- **Administrative Panel** - Book inventory management, user message handling, and quantity adjustments
- **Messaging System** - User-admin communication for support and inquiries

### Security Features
- JWT token-based authentication
- Role-based authorization (USER/ADMIN)
- Password encryption using BCrypt
- Protected endpoints for sensitive operations

## 🛠 Tech Stack

- **Java 17**
- **Spring Boot 3.3.12**
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database abstraction layer
- **Spring Data REST** - Automatic REST API generation
- **PostgreSQL** - Primary database
- **JWT (JSON Web Tokens)** - Stateless authentication
- **Maven** - Dependency management
- **Lombok** - Reduce boilerplate code
- **Docker** - Containerization support

## 📋 API Endpoints

### Authentication (`/api/auth`)
- `POST /login` - User login
- `POST /register` - User registration
- `POST /register/admin` - Admin registration
- `GET /me` - Get current user info

### Books (`/api/books`)
- `GET /secure/currentloans` - Get user's current loans
- `GET /secure/currentloans/count` - Get loan count
- `GET /secure/ischeckedout/byuser` - Check if book is checked out by user
- `PUT /secure/checkout` - Checkout a book
- `PUT /secure/return` - Return a book
- `PUT /secure/renew/loan` - Renew a book loan

### Reviews (`/api/reviews`)
- `GET /secure/user/book` - Check if user reviewed a book
- `POST /secure` - Submit a book review

### Messages (`/api/messages`)
- `POST /secure/add/message` - Send message to admin
- `PUT /secure/admin/message` - Admin response to message

### Payments (`/api/payment/secure`)
- `POST /payment-intent` - Create payment intent
- `PUT /payment-complete` - Complete payment

### Admin (`/api/admin`)
- `POST /secure/add/book` - Add new book
- `PUT /secure/increase/book/quantity` - Increase book quantity
- `PUT /secure/decrease/book/quantity` - Decrease book quantity

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+
- Docker (optional, for containerized setup)

### Option 1: Local Development Setup

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd library-app-backend
   ```

2. **Set up PostgreSQL database**
   ```bash
   # Create database
   createdb library_db
   ```

3. **Set environment variables**
   ```bash
   export DB_URL=jdbc:postgresql://localhost:5432/library_db
   export DB_USERNAME=your_username
   export DB_PASSWORD=your_password
   export JWT_SECRET=your-very-long-and-secure-jwt-secret-key-here-change-this-in-production-minimum-256-bits
   export JWT_EXPIRATION=86400000
   export SERVER_PORT=8080
   ```

4. **Run the application**
   ```bash
   # Using Maven wrapper
   ./mvnw spring-boot:run
   
   # Or using installed Maven
   mvn spring-boot:run
   ```

### Option 2: Docker Setup (Recommended)

1. **Quick start with Docker Compose**
   ```bash
   # Create environment file
   cp env.example .env
   
   # Edit .env with your preferred values
   nano .env
   
   # Start all services
   docker-compose up -d
   ```

2. **Services included:**
   - **Application**: `http://localhost:8080`
   - **PostgreSQL**: `localhost:5432`

For detailed Docker setup instructions, see [README-Docker.md](README-Docker.md).

## 🔧 Configuration

### Required Environment Variables

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `DB_URL` | PostgreSQL connection URL | - | ✅ |
| `DB_USERNAME` | Database username | - | ✅ |
| `DB_PASSWORD` | Database password | - | ✅ |
| `JWT_SECRET` | JWT signing secret (min 256 bits) | - | ✅ |
| `JWT_EXPIRATION` | JWT expiration time (ms) | `86400000` | ✅ |
| `SERVER_PORT` | Application port | `8080` | ✅ |

### Database Configuration

The application uses PostgreSQL with Hibernate for ORM. Database schema is automatically created/updated using `spring.jpa.hibernate.ddl-auto=update`.

## 🧪 Testing

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## 📦 Building

```bash
# Build JAR file
./mvnw clean package

# Skip tests during build
./mvnw clean package -DskipTests

# Build Docker image
docker build -t library-app-backend .
```

## 🔍 Health Checks

The application includes Spring Boot Actuator for monitoring:

- **Health Check**: `GET /actuator/health`
- **Application Info**: `GET /actuator/info`

## 🛡 Security

### Authentication Flow
1. User registers/logs in with email and password
2. Server validates credentials and returns JWT token
3. Client includes token in `Authorization` header for protected endpoints
4. Server validates token and extracts user information

### Authorization Levels
- **PUBLIC**: Registration, login endpoints
- **USER**: Book operations, reviews, messages
- **ADMIN**: User management, book inventory, message responses

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/jobayer/springbootlibrary/
│   │   ├── config/          # Security, CORS, and app configuration
│   │   ├── controller/      # REST endpoints
│   │   ├── dao/            # Repository interfaces
│   │   ├── entity/         # JPA entities
│   │   ├── exception/      # Custom exceptions
│   │   ├── requestmodels/  # Request DTOs
│   │   ├── responsemodels/ # Response DTOs
│   │   ├── service/        # Business logic
│   │   └── utils/          # Utility classes
│   └── resources/
│       └── application.properties
└── test/                   # Unit and integration tests
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request



## 🔗 Related Projects

- **Frontend**: [Library App Frontend](https://github.com/mmj05/library-app-frontend) - React TypeScript frontend

---

**Happy Coding!** 🚀📚