# Spring Boot Microservices with RabbitMQ

A demo project showcasing microservices architecture using Spring Boot and RabbitMQ message broker for event-driven communication.

---

## 📋 Overview

This project demonstrates a microservices-based application with three independent services that communicate through RabbitMQ using a **Fanout Exchange** pattern. When a user registers, the UserService publishes an event that is consumed by both the EmailService and LogService simultaneously.

**Main Features:**

- User Registration with password encryption (BCrypt)
- Event-driven architecture using RabbitMQ
- Fanout Exchange pattern for broadcasting messages to multiple consumers
- Independent microservices with separate databases and ports

---

## 🏗️ Architecture

```
┌─────────────────┐         ┌──────────────────────────────────┐
│                 │         │           RabbitMQ               │
│   UserService   │────────▶│        (Fanout Exchange)         │
│   (Port 8080)   │ publish │         "user_exchange"          │
│                 │         └──────────────┬───────────────────┘
└─────────────────┘                        │
                                          │ broadcast
                         ┌─────────────────┼─────────────────┐
                         │                 │                 │
                         ▼                 ▼                 │
              ┌──────────────────┐ ┌──────────────────┐      │
              │   email_queue    │ │    log_queue     │      │
              └────────┬─────────┘ └────────┬─────────┘      │
                       │                    │                │
                       ▼                    ▼                │
              ┌──────────────────┐ ┌──────────────────┐      │
              │  EmailService    │ │   LogService     │      │
              │   (Port 8082)    │ │   (Port 8081)    │      │
              └──────────────────┘ └──────────────────┘      │
```

### Message Flow

1. **User Registration Request** → `POST /api/auth/register`
2. **UserService** saves user to database with encrypted password
3. **UserService** publishes `RegisterEvent` to `user_exchange`
4. **RabbitMQ** broadcasts the message to all bound queues
5. **EmailService** receives event from `email_queue` → Sends welcome email
6. **LogService** receives event from `log_queue` → Creates audit log

---

## 🛠️ Technologies

| Technology          | Version | Description                        |
| ------------------- | ------- | ---------------------------------- |
| **Spring Boot**     | 4.x     | Application framework              |
| **Spring Data JPA** | -       | Database ORM                       |
| **Spring Security** | -       | Authentication & password encoding |
| **Spring AMQP**     | -       | RabbitMQ integration               |
| **RabbitMQ**        | 4.x     | Message broker                     |
| **MySQL**           | 8.x     | Relational database                |
| **Lombok**          | -       | Reduce boilerplate code            |
| **Java**            | 17      | Programming language               |
| **Maven**           | -       | Build tool                         |

---

## 📦 Prerequisites

Before running the project, ensure you have the following installed:

- ☕ **Java 17** or higher
- 📦 **Maven 3.8+**
- 🐬 **MySQL 8.0+**
- 🐳 **Docker** (for running RabbitMQ)

---

## 🐰 Running RabbitMQ with Docker

Start RabbitMQ with the management plugin:

```bash
docker run -it --rm --name rabbitmq \
  -p 5672:5672 \
  -p 15672:15672 \
  rabbitmq:4-management
```

| Port    | Description                            |
| ------- | -------------------------------------- |
| `5672`  | AMQP protocol (application connection) |
| `15672` | Management UI (web interface)          |

**Access RabbitMQ Management UI:**

- URL: http://localhost:15672
- Username: `guest`
- Password: `guest`

---

## ⚙️ Configuration

### Database Setup

Create a MySQL database:

```sql
CREATE DATABASE spring_demo;
```

### Application Properties

Each service has its own configuration file in `src/main/resources/application.properties`:

#### UserService (Port 8080)

```properties
spring.application.name=demo

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/spring_demo?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

#### EmailService (Port 8082)

```properties
spring.application.name=demo
server.port=8082

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

#### LogService (Port 8081)

```properties
spring.application.name=demo
server.port=8081

# RabbitMQ
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

---

## 📁 Project Structure

```
Spring_Demo/
├── README.md
│
├── UserService/                          # Main service - handles user registration
│   ├── pom.xml
│   └── src/main/java/com/firstapp/demo/
│       ├── DemoApplication.java          # Main application class
│       ├── config/
│       │   ├── RabbitMQConfig.java       # RabbitMQ exchange & queue setup
│       │   └── SecurityConfig.java       # Spring Security configuration
│       ├── controller/
│       │   └── AuthController.java       # REST API endpoints
│       ├── dto/
│       │   ├── RegisterRequest.java      # Registration request DTO
│       │   ├── LoginRequest.java         # Login request DTO
│       │   └── LoginResponse.java        # Login response DTO
│       ├── entity/
│       │   └── User.java                 # User entity (JPA)
│       ├── event/
│       │   └── RegisterEvent.java        # Event published to RabbitMQ
│       ├── payload/response/
│       │   ├── ApiResponse.java          # Generic API response wrapper
│       │   └── RegisterResponse.java     # Registration response
│       ├── repository/
│       │   └── UserRepository.java       # JPA repository
│       └── service/
│           ├── AuthService.java          # Service interface
│           └── impl/
│               └── AuthServiceImpl.java  # Service implementation
│
├── EmailService/                         # Consumes events to send emails
│   ├── pom.xml
│   └── src/main/java/email/serive/demo/
│       ├── DemoApplication.java
│       ├── config/
│       │   └── RabbitMQConfig.java       # Queue binding configuration
│       ├── consumer/
│       │   └── EmailConsumer.java        # Listens to email_queue
│       └── event/
│           └── RegisterEvent.java        # Event DTO
│
└── LogService/                           # Consumes events to create logs
    ├── pom.xml
    └── src/main/java/com/example/demo/
        ├── DemoApplication.java
        ├── config/
        │   └── RabbitMQConfig.java        # Queue binding configuration
        ├── consumer/
        │   └── LogConsumer.java           # Listens to log_queue
        └── event/
            └── RegisterEvent.java         # Event DTO
```

---

## 🔄 How It Works

### 1. User Registration Flow

```
Client                UserService              RabbitMQ            EmailService    LogService
  │                        │                      │                     │              │
  │  POST /api/auth/register                      │                     │              │
  │  {email, password, name}                      │                     │              │
  │───────────────────────▶│                      │                     │              │
  │                        │                      │                     │              │
  │                        │ 1. Validate request  │                     │              │
  │                        │ 2. Check email exists│                     │              │
  │                        │ 3. Hash password     │                     │              │
  │                        │ 4. Save to DB        │                     │              │
  │                        │                      │                     │              │
  │                        │  Publish RegisterEvent                     │              │
  │                        │─────────────────────▶│                     │              │
  │                        │                      │                     │              │
  │                        │                      │ Fanout to queues    │              │
  │                        │                      │────────────────────▶│              │
  │                        │                      │─────────────────────│─────────────▶│
  │                        │                      │                     │              │
  │                        │                      │               Send email     Create log
  │◀───────────────────────│                      │                     │              │
  │   Response: success    │                      │                     │              │
```

### 2. RabbitMQ Configuration

**Exchange Type: Fanout**

- Exchange name: `user_exchange`
- Queues: `email_queue`, `log_queue`
- Binding: All queues receive all messages (broadcast)

```java
@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE = "user_exchange";
    public static final String EMAIL_QUEUE = "email_queue";
    public static final String LOG_QUEUE = "log_queue";

    @Bean
    public FanoutExchange exchange() {
        return new FanoutExchange(EXCHANGE);
    }

    @Bean
    public Queue emailQueue() {
        return new Queue(EMAIL_QUEUE);
    }

    @Bean
    public Binding emailBinding(Queue emailQueue, FanoutExchange exchange) {
        return BindingBuilder.bind(emailQueue).to(exchange);
    }
}
```

### 3. Publishing Events (UserService)

```java
@Service
public class AuthServiceImpl implements AuthService {

    private final RabbitTemplate rabbitTemplate;

    @Override
    public RegisterResponse register(RegisterRequest request) {
        // 1. Save user to database
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        userRepository.save(user);

        // 2. Publish event to RabbitMQ
        RegisterEvent event = new RegisterEvent(
            user.getId(),
            user.getEmail(),
            user.getName()
        );

        rabbitTemplate.convertAndSend("user_exchange", "", event);

        return new RegisterResponse(user.getId(), user.getName(), user.getEmail());
    }
}
```

### 4. Consuming Events

**EmailService:**

```java
@Service
public class EmailConsumer {
    @RabbitListener(queues = "email_queue")
    public void receive(RegisterEvent event) {
        System.out.println("Send email to: " + event.getEmail());
        // Send welcome email logic
    }
}
```

**LogService:**

```java
public class LogConsumer {
    @RabbitListener(queues = "log_queue")
    public void receive(RegisterEvent event) {
        System.out.println("Create log for: " + event.getName());
        // Save log to database
    }
}
```

---

## 🚀 Running the Application

### 1. Start RabbitMQ

```bash
docker run -it --rm --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management
```

### 2. Start MySQL

Ensure MySQL is running and the `spring_demo` database exists.

### 3. Start Services

**Terminal 1 - UserService:**

```bash
cd UserService
./mvnw spring-boot:run
```

**Terminal 2 - EmailService:**

```bash
cd EmailService
./mvnw spring-boot:run
```

**Terminal 3 - LogService:**

```bash
cd LogService
./mvnw spring-boot:run
```

### 4. Test Registration API

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123",
    "name": "John Doe"
  }'
```

**Expected Response:**

```json
{
  "success": true,
  "message": "Register success",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "test@example.com"
  }
}
```

**Console Output:**

_EmailService:_

```
Send email to: test@example.com
```

_LogService:_

```
Create log for: John Doe
```

---

## 📝 API Endpoints

### UserService (Port 8080)

| Method | Endpoint             | Description       | Request Body      |
| ------ | -------------------- | ----------------- | ----------------- |
| POST   | `/api/auth/register` | Register new user | `RegisterRequest` |
| POST   | `/api/auth/login`    | User login        | `LoginRequest`    |

#### RegisterRequest

```json
{
  "email": "string",
  "password": "string",
  "name": "string"
}
```

---

## 🔗 Useful Links

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring AMQP Reference](https://docs.spring.io/spring-amqp/docs/current/reference/html/)
- [RabbitMQ Tutorials](https://www.rabbitmq.com/tutorials)
- [RabbitMQ Management Plugin](https://www.rabbitmq.com/management.html)


