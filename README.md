# Grand Egyptian Museum Full Stack Desktop Application

<div align="center">

**A Java Swing visitor application backed by a Spring Boot REST API and MySQL.**

![Java 17](https://img.shields.io/badge/Java-17-17324D?logo=openjdk&logoColor=white)
![Spring Boot 3.5](https://img.shields.io/badge/Spring%20Boot-3.5.16-6DB33F?logo=springboot&logoColor=white)
![Swing](https://img.shields.io/badge/Desktop-Java%20Swing-C79C53)
![MySQL](https://img.shields.io/badge/Database-MySQL%208-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)
<img width="1375" height="932" alt="image" src="https://github.com/user-attachments/assets/12a2d32b-3b67-48e2-8e6b-1b1408cf3b15" />

</div>

---

## Contents

- [Project overview](#project-overview)
- [Architecture and modules](#architecture-and-modules)
- [Features](#features)
- [REST API](#rest-api)
- [Engineering practices](#engineering-practices-applied)
- [Requirements and database setup](#requirements)
- [Configuration](#configuration)
- [Build, run, and verify](#build-run-and-verify)
- [Project layout](#project-layout)
- [Security and deployment notes](#security-and-deployment-notes)
- [Credits and license](#credits-and-license)

## Project overview

This project is a **Full Stack Java Desktop Application**. The visitor-facing interface remains a Java Swing desktop client. A separate Spring Boot service handles authentication, museum information, and chat APIs. Only the backend connects to MySQL.

## Architecture and modules

```mermaid
flowchart LR
    V[Visitor] --> D[Java Swing desktop client]
    D -->|HTTP / JSON| API[Spring Boot REST API]
    API --> SEC[Spring Security + signed JWT]
    API --> DATA[Spring Data JPA]
    DATA --> DB[(MySQL)]
    API -->|Museum guide + experiences| D
    API -->|Persistent room messages| D
```

The client and backend are separate Maven modules and separate processes. They communicate over HTTP. The desktop module no longer declares or uses JDBC; only the backend connects to MySQL.

| Module | Responsibility |
| --- | --- |
| `Final v2.0` (`museum-desktop`) | Swing screens, shared UI components, HTTP client, and visitor interactions. |
| `museum-api` | REST endpoints, authentication, validation, museum content, chat, and persistence. |
| `museum-api/src/main/resources/db/schema.sql` | Initial MySQL schema for accounts and chat messages. |

## Features

### Desktop client

- GEM-inspired landing page and shared visual design system.
- Visitor information and experiences loaded from the API.
- FAQ helper with links to official museum pages.
- Account registration and sign-in through REST endpoints.
- Authenticated `general` and `workshops` chat rooms.
- Chat history stored centrally in MySQL and refreshed by the client through REST polling.
- User-selected export of visible chat history to a local text file.

### Backend API

- Spring Boot 3.5 REST service.
- Stateless bearer-token authentication with signed HS256 JWTs.
- BCrypt password hashing for new and upgraded accounts.
- Compatibility verification and automatic upgrade for old SHA-256 and PBKDF2 password records.
- Request validation for usernames, passwords, profiles, room names, and message lengths.
- MySQL persistence through Spring Data JPA.
- Health endpoint at `/actuator/health`.

### Museum photography

The desktop client bundles free Pexels photographs of the Grand Egyptian Museum facade and a pyramid view from the museum. The images are packaged as application resources and cropped proportionally to fit the UI panels. Photographer credits and license details are in [`Final v2.0/src/main/resources/images/IMAGE_CREDITS.md`](Final%20v2.0/src/main/resources/images/IMAGE_CREDITS.md).

## REST API

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a visitor account. |
| `POST` | `/api/auth/login` | Public | Verify credentials and return an access token. |
| `GET` | `/api/museum/visitor-guide` | Public | Return museum visitor guide content. |
| `GET` | `/api/museum/experiences` | Public | Return tour and workshop information. |
| `GET` | `/api/chat/{room}?after={id}` | Authenticated | Fetch up to 100 messages after a message ID. |
| `POST` | `/api/chat/{room}` | Authenticated | Persist a message as the authenticated user. |
| `GET` | `/actuator/health` | Public | Check backend health. |

Authentication uses `Authorization: Bearer <token>`. The server derives the chat username from the verified token; clients cannot select another account's sender name.

### Request flow

```mermaid
sequenceDiagram
    actor Visitor
    participant UI as Swing client
    participant API as Spring Boot API
    participant Auth as Spring Security
    participant DB as MySQL
    Visitor->>UI: Submit an action
    UI->>API: HTTP request with JSON
    API->>Auth: Validate bearer token when required
    Auth-->>API: Authenticated principal
    API->>DB: Read or persist data through JPA
    DB-->>API: Result
    API-->>UI: HTTP response with JSON
    UI-->>Visitor: Update the screen
```

## Engineering practices applied

- **Separation of concerns:** Swing presentation, HTTP transport, REST controllers, authentication, persistence entities, and repositories live in distinct classes and modules.
- **Client/server boundary:** MySQL access is restricted to the backend. The desktop client uses JSON over HTTP.
- **Dependency inversion:** Desktop screens call the `MuseumApiClient` abstraction instead of opening database connections.
- **Encapsulation:** API clients, repositories, security filters, and UI state expose focused operations rather than internal state.
- **Input validation:** Jakarta Bean Validation and backend service checks validate incoming requests before persistence.
- **Parameterized persistence:** Spring Data repository methods are used instead of SQL assembled from user input.
- **Password security:** BCrypt is used for new credentials; legacy hashes are upgraded after a successful login.
- **Stateless authentication:** Signed JWT access tokens expire after 12 hours; the API does not keep server-side HTTP sessions.
- **Thread-safe UI work:** Database-backed HTTP operations run off the Swing event thread; UI updates return through `SwingWorker` or `SwingUtilities.invokeLater`.
- **Persistent chat:** Message ordering uses generated database IDs; room polling passes a cursor so the client requests only newer messages.
- **Configuration by environment:** API URL, database settings, server port, and JWT signing secret are configurable without editing Java source.
- **Build consistency:** A Maven parent manages the Java and Spring Boot versions for both modules.

## Requirements

- JDK 17 or newer
- Apache Maven 3.6.3 or newer
- MySQL Server 8.0 or newer

Spring Boot 3.5 supports Java 17 and later. See the [Spring Boot system requirements](https://docs.spring.io/spring-boot/3.5/system-requirements.html).

## Database setup

From the repository root, run the schema script in MySQL Workbench, or use PowerShell:

```powershell
Get-Content .\museum-api\src\main\resources\db\schema.sql | mysql -u root -p
```

The script creates `ChatApp`, `users`, and `chat_messages`. The API has `spring.jpa.hibernate.ddl-auto=update` for local development. Set `GEM_DDL_AUTO=validate` after applying schema changes in a managed environment.

Use a dedicated MySQL account for the application instead of the root account. Example grants:

```sql
CREATE USER 'gem_app'@'localhost' IDENTIFIED BY 'replace-this-password';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX ON ChatApp.* TO 'gem_app'@'localhost';
```

## Configuration

The backend reads its configuration from environment variables. The desktop client only needs the API URL.

| Variable | Default | Used by | Purpose |
| --- | --- | --- | --- |
| `GEM_API_URL` | `http://localhost:8081` | Desktop | Base URL for the Spring Boot API. |
| `GEM_API_PORT` | `8081` | API | HTTP server port. |
| `GEM_DB_URL` | `jdbc:mysql://localhost:3306/ChatApp?serverTimezone=UTC` | API | MySQL JDBC URL. |
| `GEM_DB_USER` | `root` | API | MySQL username. |
| `GEM_DB_PASSWORD` | empty | API | MySQL password. |
| `GEM_TOKEN_SECRET` | Required (no default) | API | At least 32 random UTF-8 bytes for HS256 signing. |
| `GEM_DDL_AUTO` | `update` | API | Hibernate schema mode. Use `validate` with a managed schema. |

[`Final v2.0/.env.example`](Final%20v2.0/.env.example) lists the variables. It is a reference file; Spring Boot does not automatically load `.env` files.

For PowerShell, configure the API terminal:

```powershell
$env:GEM_DB_URL = "jdbc:mysql://localhost:3306/ChatApp?serverTimezone=UTC"
$env:GEM_DB_USER = "gem_app"
$env:GEM_DB_PASSWORD = "your-local-password"
$env:GEM_TOKEN_SECRET = "replace-with-at-least-32-random-characters"
$env:GEM_API_PORT = "8081"
```

In the desktop terminal, point to the API if it is not on the local default:

```powershell
$env:GEM_API_URL = "http://localhost:8081"
```

## Build, run, and verify

Run commands from the repository root, where the parent `pom.xml` is located.

Build both modules:

```powershell
mvn clean package
```

Start the backend in one terminal:

```powershell
mvn -pl museum-api spring-boot:run
```

Start the visitor desktop client in a second terminal:

```powershell
mvn -pl "Final v2.0" exec:java "-Dexec.mainClass=org.gem.desktop.Main"
```

The backend must be running before account registration, sign-in, chat, or API-backed museum content can load. The desktop window shows API connection problems in context.

### Verify the API

After starting the backend, check its health endpoint:

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
```

The project currently has no automated test classes. `mvn clean package` verifies that both modules compile and package successfully.

## Project layout

```text
.
├── pom.xml
├── README.md
├── museum-api/
│   ├── pom.xml
│   └── src/main/
│       ├── java/org/gem/api/
│       │   ├── auth/
│       │   ├── chat/
│       │   ├── config/
│       │   ├── museum/
│       │   └── user/
│       └── resources/
│           ├── application.properties
│           └── db/schema.sql
└── Final v2.0/                         # Maven artifact: museum-desktop
    ├── pom.xml
    ├── .env.example
    ├── src/main/java/org/gem/desktop/
    │   ├── Main.java
    │   ├── MuseumApiClient.java
    │   ├── UiKit.java
    │   ├── VisitorHomeFrame.java
    │   ├── MuseumInfoFrame.java
    │   ├── SignInFrame.java
    │   ├── RegistrationFrame.java
    │   ├── ChatRoomFrame.java
    │   └── ... other Swing screens
    └── src/main/resources/images/
        ├── gem-facade.jpg
        ├── gem-pyramid-view.jpg
        └── IMAGE_CREDITS.md
```

## Security and deployment notes

- The default API URL is plain HTTP for local development. Use HTTPS and a trusted certificate when the API is accessed over a network.
- Set `GEM_TOKEN_SECRET` to at least 32 random UTF-8 bytes before starting the API. No fallback signing secret is configured.
- Passwords are hashed on the API server. Database credentials are not part of the desktop module.
- Access tokens expire after 12 hours. The client currently requires a new sign-in after expiry; refresh tokens and server-side revocation are not implemented.
- The desktop client currently polls chat every second. WebSocket delivery and message moderation are not implemented.
- The museum guide and experience content are demonstration data. Verify live schedules, ticketing, and availability through official GEM channels.
- No administrator role or moderation dashboard is included yet.

## Credits and license

The bundled museum photographs and their attribution are documented in [`Final v2.0/src/main/resources/images/IMAGE_CREDITS.md`](Final%20v2.0/src/main/resources/images/IMAGE_CREDITS.md).

No license has been selected. Contact the repository owner before reusing or redistributing this project.
