# ConnectEd — Spring Boot, JSP, OAuth 2.0, Neon PostgreSQL & Google Workspace Integration

ConnectEd is a role-based academic mentoring, class scheduling, and virtual meeting platform built with **Spring Boot 3.4.1**, **Java 17**, **JSP/JSTL (Tomcat Embed Jasper)**, **Spring Security (Google OAuth 2.0 + JWT)**, **Neon PostgreSQL**, **JavaMail**, and **Google Workspace APIs** (Google Meet v2, Google Calendar v3, Google Workspace Events, Google Drive, and Cloud Pub/Sub).

---

## Key Features

- **Dual Authentication (Google OAuth 2.0 + Email/Password JWT)**:
  - Supports Google OAuth 2.0 sign-in (`/oauth2/authorization/google`) and credential login (`/api/auth/login` & `/UniversalLoginServlet`).
  - Issues signed **JWT** tokens (`Authorization: Bearer <token>` and `CONNECTED_TOKEN` HttpOnly cookie) with role-based access control (`ADMIN`, `TEACHER`, `STUDENT`).
  - Stores and refreshes Google OAuth 2.0 access/refresh tokens in Neon PostgreSQL (`GoogleAuthService`).
- **Responsive Client-Side JSP UI**:
  - Modern, mobile-responsive dashboards and pages in `src/main/webapp/`:
    - Landing & Login (`Index.jsp`, `UniversalLogin.jsp`)
    - Admin Dashboard (`Admin/Dashboard.jsp`)
    - Teacher Dashboard & Meet Creator (`Teacher/TeacherDashBoard.jsp`, `Teacher/CreateMeeting.jsp`)
    - Student Dashboard & Doubt Booking (`Students/StudentDashboard.jsp`, `Students/Appointment.jsp`, `Students/Teachers.jsp`)
- **Class Subjects & Role Management**:
  - Manage academic subjects (`CS301`, `MA201`, `AI401`, etc.) mapped to departments, courses, study years, and teachers via `/api/subjects`.
  - Pre-seeded sample teachers, students, appointments, and subjects via `DataSeeder`.
- **Class Meetings vs. Student Doubt Requests**:
  - **Teachers** can schedule **Class Meetings** (notifying all students in the subject/department) or **Doubt Sessions**, and accept incoming student doubt requests.
  - **Students** can browse teachers/subjects and request **Doubt Meetings** (`DOUBT`).
  - **Admins** can manage teachers, students, approvals, subjects, and meetings.
- **Automated Google Meet, Calendar Invites & Email Notifications**:
  - `GoogleCalendarService` creates a Google Meet space (Meet API v2) and a Google Calendar event (Calendar API v3) inviting all resolved members.
  - `EmailService` asynchronously sends formatted meeting notifications with Meet links to all scheduled participants via SMTP (`spring-boot-starter-mail`).
- **Real-Time Meet Attendance via Google Workspace Events & Cloud Pub/Sub**:
  - Subscribes Meet spaces to Google Workspace Events (`conference.v2.started`, `conference.v2.ended`, `participant.v2.joined`, `participant.v2.left`) using a configurable dedicated Pub/Sub user (`app.pubsub.user-email`).
  - Supports **Push** webhooks (`POST /api/pubsub/webhook`) and **Pull** subscriptions (`MeetPubSubService`), plus post-meeting participant sync via Meet API v2 and recording lookup via Google Drive API.

---

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.4.1 (`war` packaging), Spring Security 6, Spring Data JPA, Hibernate, Spring Mail
- **Frontend**: JSP, JSTL, HTML5, CSS3 (`Plus Jakarta Sans`), Vanilla JavaScript
- **Database**: Neon Serverless PostgreSQL (`sslmode=require`)
- **Auth & Security**: Google OAuth 2.0 Client, JJWT 0.12.6, BCrypt
- **Cloud & APIs**: Google Meet REST API v2, Google Calendar API v3, Google Workspace Events API v1, Google Drive API v3, Google Cloud Pub/Sub
- **Testing**: JUnit 5, Spring Boot Test, MockMvc (`12` unit/controller tests)

---

## Google Cloud Console Setup

1. Open **Google Cloud Console → APIs & Services → Library** and enable:
   - **Google Calendar API**
   - **Google Meet REST API**
   - **Google Workspace Events API**
   - **Google Drive API**
   - **Cloud Pub/Sub API**
2. Under **APIs & Services → Credentials**, create an **OAuth 2.0 Client ID (Web application)**:
   - **Authorised JavaScript origins**: `http://localhost:8080`
   - **Authorised redirect URIs**: `http://localhost:8080/login/oauth2/code/google`
3. Under **Pub/Sub → Topics**, create your topic (e.g., `projects/connected-503719/topics/Connected`) and subscription (e.g., `projects/connected-503719/subscriptions/Connect`):
   - Grant **Pub/Sub Publisher** (`roles/pubsub.publisher`) on the topic to `meet-api-event-push@system.gserviceaccount.com`.
   - For **Push** mode (e.g., via ngrok), set the push endpoint to `https://<your-public-host>/api/pubsub/webhook`.

---

## Environment Variables

Create a `.env` file in the project root (already ignored by `.gitignore` — **never commit `.env` or credential JSON files**):

| Variable | Description |
| :--- | :--- |
| `NEON_DB_URL` | Neon JDBC URL (`jdbc:postgresql://<host>/<db>?sslmode=require`) |
| `NEON_DB_USERNAME` | Neon database username |
| `NEON_DB_PASSWORD` | Neon database password |
| `GOOGLE_CLIENT_ID` | Google OAuth 2.0 Client ID |
| `GOOGLE_CLIENT_SECRET` | Google OAuth 2.0 Client Secret |
| `JWT_SECRET` | HMAC-SHA256 secret key (minimum 32 characters) |
| `GOOGLE_CALENDAR_ID` | Target calendar ID (default: `primary`) |
| `GOOGLE_TIMEZONE` | Default timezone (e.g., `Asia/Kolkata`) |
| `GCP_PROJECT_ID` | Google Cloud Project ID (e.g., `connected-503719`) |
| `PUBSUB_ENABLED` | `true` for Pull subscriber, `false` for Push webhook mode |
| `PUBSUB_TOPIC_ID` | Full Pub/Sub topic resource name |
| `PUBSUB_SUBSCRIPTION_ID` | Full Pub/Sub subscription resource name |
| `PUBSUB_USER_EMAIL` | Dedicated Google-connected user for Meet Space & Pub/Sub subscriptions |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | Optional SMTP credentials for outgoing email notifications |

---

## Running Locally

Requires **JDK 17+** and **Maven 3.9+** (or IntelliJ IDEA):

```bash
# Run unit & MockMvc tests
mvn test

# Start the application (loads .env via Spring Boot / IntelliJ Run Config)
mvn spring-boot:run
```

Open `http://localhost:8080` to access the ConnectEd home page, sign in via `UniversalLogin.jsp` or Google OAuth 2.0, and manage subjects, meetings, and attendance.

---

## Core API Endpoints

- **Auth**: `/oauth2/authorization/google`, `POST /api/auth/login`, `GET /api/auth/me`, `POST /api/auth/logout`
- **Subjects**: `GET /api/subjects`, `POST /api/subjects`, `DELETE /api/subjects/{id}`
- **Meetings & Legacy JSP Routes**: `POST /create-meeting`, `POST /ScheduleAppointment`, `GET/POST /AppointmentApi`
- **Admin**: `/api/admin/dashboard`, `/api/admin/teachers`, `/api/admin/students`, `/api/admin/appointments`
- **Teacher**: `/api/teacher/profile`, `/api/teacher/appointments`, `POST /api/teacher/appointments/{id}/schedule`
- **Student**: `/api/student/profile`, `/api/student/teachers`, `GET/POST /api/student/appointments`
- **Pub/Sub & Attendance**: `POST /api/pubsub/webhook`, `POST /api/pubsub/appointments/{id}/subscribe`, `POST /api/pubsub/appointments/{id}/sync`, `GET /api/pubsub/appointments/{id}/attendance`, `GET /api/pubsub/appointments/{id}/recordings`
