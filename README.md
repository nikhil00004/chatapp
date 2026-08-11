# Chat Messenger — Full-Stack Java + Vanilla JS Web App

A mobile-friendly chat messenger with a built-in AI Assistant.

**Stack:** HTML5 / CSS3 / Vanilla JavaScript (no frameworks) → Spring Boot (REST API, JDBC) → MySQL. AI calls go server-side only — the API key never reaches the browser.

## Project layout

```
chatapp/
├── pom.xml
├── src/main/java/com/example/chatapp/
│   ├── ChatApplication.java
│   ├── controller/   AuthController, UserController, ChatController, MessageController, AiController
│   ├── service/       AuthService, UserService, ChatService, MessageService, AiService
│   ├── repository/    UserRepository, ChatRepository, MessageRepository, AiMessageRepository (raw JDBC)
│   ├── model/          User, Chat, Message, AiMessage
│   └── config/         PasswordConfig (BCrypt), SessionAuthFilter (session-based auth gate)
└── src/main/resources/
    ├── application.properties
    ├── schema.sql               (auto-run on startup)
    └── static/                  ← the "frontend" — served directly by Spring Boot
        ├── index.html, login.html, register.html, chat.html, profile.html
        ├── css/ style.css, login.css, chat.css
        └── js/  api.js, login.js, register.js, chat.js, profile.js
```

Static frontend files live under `src/main/resources/static/` so Spring Boot serves them automatically at `http://localhost:8080/` — no separate web server needed, and no CORS to configure.

## 1. Create the database

```sql
CREATE DATABASE chatapp;
```

The tables (`users`, `chats`, `messages`, `ai_messages`) are created automatically on startup from `schema.sql`.

## 2. Set environment variables

Never hard-code credentials. Set these before running:

```bash
export DB_URL="jdbc:mysql://localhost:3306/chatapp?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
export AI_API_KEY="your_ai_api_key"
# Optional overrides:
# export AI_API_URL="https://api.anthropic.com/v1/messages"
# export AI_MODEL="claude-sonnet-5"
```

The AI integration in `AiService.java` is written for the Anthropic Messages API format (`x-api-key` header, `messages` array, `content` blocks in the response). If you use a different AI provider, adjust the request/response handling in that one file — nothing else needs to change, and the key still never leaves the backend.

## 3. Run it

```bash
mvn spring-boot:run
```

Then open **http://localhost:8080** — it redirects to the login page. Register a couple of accounts (e.g. in two different browser profiles) to test messaging between users, and try the pinned **AI Assistant** chat for the chatbot feature.

## 4. Build a deployable JAR

```bash
mvn clean package
java -jar target/chatapp-1.0.0.jar
```

## How the pieces fit together

- **Auth**: `POST /api/auth/register` and `/login` hash passwords with BCrypt and start an `HttpSession`. `SessionAuthFilter` blocks every other `/api/**` request unless that session exists — simple, no JWT needed for a project this size.
- **Messaging**: `chats` links two user IDs; `messages` belongs to a chat. Opening a chat marks the other person's messages as read. Users can only delete their own messages (enforced server-side, not just hidden in the UI).
- **AI Assistant**: appears as a pinned contact in the chat list. Sending a message calls `POST /api/ai/chat`, which is the *only* place the AI API key is used — `AiService.java` reads it from `${AI_API_KEY}` and attaches it server-side. Every exchange is saved to `ai_messages` so `GET /api/ai/history` can restore the conversation on reload, and it can be wiped with `DELETE /api/ai/history`.
- **Responsive layout**: `chat.css` is mobile-first — under 760px only one of the chat list / active chat panel is visible at a time (with a back button), and a `min-width: 760px` media query switches to the classic two-column desktop layout. No CSS framework is used, just Flexbox and media queries.
- **Live-ish updates**: the frontend polls (`GET /api/chats`, `GET /api/messages/{chatId}`) every few seconds rather than using WebSockets, keeping the stack to plain REST as requested.

## Notes / things you may want to extend

- Profile picture upload isn't wired up (the `profile_image` column exists, but there's no upload endpoint yet) — the current UI shows initials instead.
- Polling is simple but not real-time; swapping in WebSocket/STOMP later would be a natural next step if needed.
- Password reset / email verification aren't included, per the scope of the request.
