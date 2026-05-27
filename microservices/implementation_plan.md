# Frontend ↔ Microservices Integration with JWT Auth

Connect the existing React (Vite + TailwindCSS) frontend to the Spring Boot microservices backend. The frontend currently hits a monolith at `/api/*`; the microservices expose endpoints at `/patients/**`, `/doctors/**`, `/auth/**` through the API Gateway on port `8080`. JWT authentication is required for protected routes.

## User Review Required

> [!IMPORTANT]
> **API Gateway is the single entry point**. The frontend will talk **only** to `http://localhost:8080` (the API Gateway). The gateway routes to individual services via Eureka. No direct service-to-service calls from the frontend.

> [!WARNING]
> **Appointment & Department endpoints are missing from microservices.** The monolith has `AppointmentController` and `DepartmentController` under `/api/appointments` and `/api/departments`, but there are **no** appointment-service or department-service microservices. We need to create an **appointment-service** to handle appointments. For departments, we will create a simple embedded endpoint within the doctor-service since departments are closely tied to doctors.

> [!IMPORTANT]
> **Dashboard endpoint** — The monolith's `/api/dashboard/metrics` aggregates data from patients, doctors, appointments, and departments. In a microservices world, this must be handled by a **composite/aggregator** approach. We will build a dashboard endpoint in the **API Gateway** that calls downstream services using WebClient, OR we create a simple **dashboard-service**. **Recommended approach**: Add a `/dashboard/metrics` endpoint to the API Gateway itself (since it already has access to all services via Eureka), using `WebClient` to aggregate data.

> [!WARNING]
> **Spring Boot version mismatch**: The API Gateway uses Spring Boot `3.2.5` while all other services use `4.0.6`. The gateway uses `spring-cloud-starter-gateway` (reactive). We will keep this as-is since `spring-cloud-gateway` on `3.2.5` is stable and tested. The JWT secret is already shared between auth-service and api-gateway.

## Open Questions

> [!IMPORTANT]
> **Q1**: The auth service uses `name` field for login (not email). The register endpoint accepts `name`, `email`, `password`, `role`. Should login continue using `name` (username), or should we switch to email-based login? **Current plan assumes username-based login to match the existing backend.**

> [!IMPORTANT]
> **Q2**: The Dashboard in the monolith queries across all tables (patients, doctors, appointments, departments). In microservices, we need to aggregate. **Proposed: A `/dashboard/metrics` endpoint in the API Gateway that makes parallel REST calls to patient-service, doctor-service, and appointment-service.** Do you want this, or would you prefer a separate dashboard-service?

> [!IMPORTANT]
> **Q3**: The frontend currently has no appointment-service in the microservices backend. **We will create one** (`appointment-service` on port `8084`). It will need a way to resolve patient/doctor names — it can store patientId/doctorId and use OpenFeign to get names, or the frontend can resolve names client-side. **Proposed: Store IDs + cache patient/doctor names in the appointment.** Let us know your preference.

---

## Proposed Changes

### Component 1 — Backend Startup Script

#### [NEW] [start-backend.bat](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/start-backend.bat)

A Windows batch file that starts all backend services in the correct order with appropriate delays:

1. **Eureka Server** (port 8761) — starts first, waits 15s for it to boot
2. **Auth Service** (port 8081) — registers with Eureka
3. **Patient Service** (port 8082) — registers with Eureka
4. **Doctor Service** (port 8083) — registers with Eureka
5. **Appointment Service** (port 8084) — registers with Eureka *(NEW)*
6. **API Gateway** (port 8080) — starts last, discovers all services

Each service starts in its own `cmd` window via `start "ServiceName" cmd /k "cd <dir> && mvnw.cmd spring-boot:run"`. A `timeout` between launches gives Eureka time to register services before the gateway starts.

---

### Component 2 — API Gateway Enhancements

#### [MODIFY] [application.yml](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/microservices/api-gateway/src/main/resources/application.yml)

Add:
- **CORS configuration** — Allow `http://localhost:5173` (Vite dev server) with all methods and the `Authorization` header
- **Appointment service route** — `Path=/appointments/**` with `Authentication` filter
- **Department route** — `Path=/departments/**` with `Authentication` filter (routes to doctor-service)
- **Dashboard route** — `Path=/dashboard/**` with `Authentication` filter (routes to a new dashboard aggregator)

```yaml
server:
  port: 8080

spring:
  application:
    name: api-gateway
  config:
    import: optional:file:.env[.properties]
  cloud:
    gateway:
      globalcors:
        cors-configurations:
          '[/**]':
            allowedOrigins: "http://localhost:5173"
            allowedMethods: "*"
            allowedHeaders: "*"
            exposedHeaders: "Authorization"
            allowCredentials: true
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/auth/**
        - id: patient-service
          uri: lb://patient-service
          predicates:
            - Path=/patients/**
          filters:
            - Authentication
        - id: doctor-service
          uri: lb://doctor-service
          predicates:
            - Path=/doctors/**
          filters:
            - Authentication
        - id: department-service
          uri: lb://doctor-service
          predicates:
            - Path=/departments/**
          filters:
            - Authentication
        - id: appointment-service
          uri: lb://appointment-service
          predicates:
            - Path=/appointments/**
          filters:
            - Authentication
        - id: dashboard-service
          uri: lb://appointment-service
          predicates:
            - Path=/dashboard/**
          filters:
            - Authentication

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka
```

---

### Component 3 — New Appointment Service (Microservice)

This service replaces the monolith's appointment functionality.

#### [NEW] `microservices/appointment-service/` — Full Spring Boot project

##### Directory structure:
```
appointment-service/
├── pom.xml
├── src/main/java/com/nt/appointment/
│   ├── AppointmentServiceApplication.java
│   ├── controller/
│   │   ├── AppointmentController.java
│   │   └── DashboardController.java    (aggregates metrics from other services)
│   ├── entity/
│   │   └── Appointment.java
│   ├── dto/
│   │   ├── AppointmentDTO.java
│   │   ├── AppointmentRequest.java
│   │   ├── PatientDTO.java
│   │   ├── DoctorDTO.java
│   │   └── DashboardMetricsDTO.java
│   ├── repository/
│   │   └── AppointmentRepository.java
│   ├── client/
│   │   ├── PatientClient.java         (OpenFeign → patient-service)
│   │   └── DoctorClient.java          (OpenFeign → doctor-service)
│   └── service/
│       └── AppointmentService.java
└── src/main/resources/
    └── application.properties
```

**Key details:**
- Port: `8084`
- Database: `appointment_db` (MySQL)
- Registers with Eureka
- Uses **OpenFeign** to call patient-service and doctor-service for name resolution
- `DashboardController` at `/dashboard/metrics` aggregates data from all services via Feign clients
- Appointment entity stores `patientId`, `doctorId`, `appointmentTime`, `status`, `reason`
- AppointmentDTO includes nested patient/doctor info (fetched via Feign)

---

### Component 4 — Doctor Service Enhancement

#### [MODIFY] [DoctorController.java](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/microservices/doctor-service/src/main/java/com/nt/doctor/controller/DoctorController.java)

Add a `@GetMapping("/doctors/count")` endpoint returning the total count of doctors (for dashboard aggregation).

#### [NEW] `microservices/doctor-service/src/main/java/com/nt/doctor/controller/DepartmentController.java`

A simple department controller that returns hardcoded or DB-driven department data. Add:
- Department entity
- Department repository
- Department controller at `/departments`

#### [MODIFY] [Doctor.java](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/microservices/doctor-service/src/main/java/com/nt/doctor/entity/Doctor.java)

No changes needed — entity is already sufficient.

---

### Component 5 — Patient Service Enhancement

#### [MODIFY] [PatientController.java](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/microservices/patient-service/src/main/java/com/nt/patient/controller/PatientController.java)

Add:
- `@GetMapping("/patients/count")` — returns total count (for dashboard)
- `@GetMapping("/patients/blood-groups")` — returns blood group distribution (for dashboard chart)

---

### Component 6 — Frontend Auth Infrastructure

#### [NEW] `frontend/src/contexts/AuthContext.tsx`

React Context that:
- Stores JWT token in `localStorage`
- Stores user info (username, role) decoded from token
- Provides `login(username, password)`, `register(...)`, `logout()` functions
- On mount, checks for existing token and validates it's not expired
- Wraps the entire app

#### [NEW] `frontend/src/components/ProtectedRoute.tsx`

Route guard component that:
- Checks if user is authenticated (has valid token in AuthContext)
- If not, redirects to `/login`
- Used to wrap all routes except `/login`

#### [NEW] `frontend/src/pages/Login.tsx`

A premium, visually stunning login page with:
- Hospital branding (Dholakpur Hospital)
- Username + password fields
- Login button with loading state
- "Register" link/toggle to switch to registration mode
- Registration form: name, email, password, role selection
- Error handling with toast-style messages
- Smooth animations and glassmorphism design
- Consistent with existing design system (Inter font, green/blue palette)

---

### Component 7 — Frontend API Layer Rewrite

#### [MODIFY] [api.ts](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/frontend/src/services/api.ts)

Complete rewrite to:
1. **Base URL**: Change from monolith `*/api/*` to gateway `http://localhost:8080`
2. **Auth helper**: Create an `authFetch()` wrapper that automatically attaches `Authorization: Bearer <token>` header to all requests
3. **Auth endpoints** (no token needed):
   - `login(username, password)` → `POST /auth/token`
   - `register(user)` → `POST /auth/register`
   - `validateToken(token)` → `GET /auth/validate?token=...`
4. **Protected endpoints** (token required):
   - `fetchPatients()` → `GET /patients`
   - `createPatient(data)` → `POST /patients`
   - `fetchDoctors()` → `GET /doctors`
   - `createDoctor(data)` → `POST /doctors`
   - `fetchDepartments()` → `GET /departments`
   - `fetchAppointments()` → `GET /appointments`
   - `createAppointment(data)` → `POST /appointments`
   - `fetchDashboardMetrics()` → `GET /dashboard/metrics`

**URL mapping change:**

| Frontend Function | Old URL (Monolith) | New URL (Gateway) |
|---|---|---|
| `fetchPatients` | `/api/patients` | `/patients` |
| `fetchDoctors` | `/api/doctors` | `/doctors` |
| `fetchAppointments` | `/api/appointments` | `/appointments` |
| `fetchDepartments` | `/api/departments` | `/departments` |
| `fetchDashboardMetrics` | `/api/dashboard/metrics` | `/dashboard/metrics` |
| `login` | *(none)* | `/auth/token` |
| `register` | *(none)* | `/auth/register` |

---

### Component 8 — Frontend App.tsx & Layout Updates

#### [MODIFY] [App.tsx](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/frontend/src/App.tsx)

- Wrap entire app with `<AuthProvider>`
- Add `/login` route with `<Login />` page (outside Layout)
- Wrap all layout routes with `<ProtectedRoute>`

#### [MODIFY] [Layout.tsx](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/frontend/src/components/Layout.tsx)

- Add **Logout** button in the sidebar footer (replaces static "Admin" profile)
- Show logged-in username from AuthContext
- Logout clears token and redirects to `/login`

---

### Component 9 — Frontend Vite Config

#### [MODIFY] [vite.config.ts](file:///c:/Users/acer/Desktop/HMS/Hospital-Management-System/frontend/vite.config.ts)

Add a proxy configuration to avoid CORS issues during development (alternative to gateway CORS):

```ts
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/auth': 'http://localhost:8080',
      '/patients': 'http://localhost:8080',
      '/doctors': 'http://localhost:8080',
      '/departments': 'http://localhost:8080',
      '/appointments': 'http://localhost:8080',
      '/dashboard': 'http://localhost:8080',
    }
  }
})
```

This way the frontend can call `/auth/token` etc. and the Vite dev server proxies to the gateway. No CORS issues at all.

---

### Component 10 — Frontend `.env` File

#### [NEW] `frontend/.env`

```env
VITE_API_BASE_URL=http://localhost:8080
```

Used as fallback; with Vite proxy, relative URLs like `/auth/token` will work directly.

---

## Full File Inventory

### New Files (11 files)
| # | Path | Purpose |
|---|---|---|
| 1 | `start-backend.bat` | Batch script to start all backend services |
| 2 | `microservices/appointment-service/pom.xml` | Maven config for appointment service |
| 3 | `microservices/appointment-service/src/main/.../AppointmentServiceApplication.java` | App entry point |
| 4 | `microservices/appointment-service/src/main/.../controller/AppointmentController.java` | REST endpoints |
| 5 | `microservices/appointment-service/src/main/.../controller/DashboardController.java` | Dashboard aggregator |
| 6 | `microservices/appointment-service/src/main/.../entity/Appointment.java` | JPA entity |
| 7 | `microservices/appointment-service/src/main/.../dto/*.java` | DTOs (5 files) |
| 8 | `microservices/appointment-service/src/main/.../repository/AppointmentRepository.java` | JPA repository |
| 9 | `microservices/appointment-service/src/main/.../client/PatientClient.java` | Feign client |
| 10 | `microservices/appointment-service/src/main/.../client/DoctorClient.java` | Feign client |
| 11 | `microservices/appointment-service/src/main/.../service/AppointmentService.java` | Business logic |
| 12 | `microservices/appointment-service/src/main/resources/application.properties` | Config |
| 13 | `microservices/doctor-service/.../controller/DepartmentController.java` | Departments endpoint |
| 14 | `microservices/doctor-service/.../entity/Department.java` | Department entity |
| 15 | `microservices/doctor-service/.../repository/DepartmentRepository.java` | Department repo |
| 16 | `frontend/src/contexts/AuthContext.tsx` | Auth state management |
| 17 | `frontend/src/components/ProtectedRoute.tsx` | Route guard |
| 18 | `frontend/src/pages/Login.tsx` | Login/register page |
| 19 | `frontend/.env` | Environment variables |

### Modified Files (7 files)
| # | Path | What Changes |
|---|---|---|
| 1 | `microservices/api-gateway/.../application.yml` | Add CORS, new routes |
| 2 | `microservices/patient-service/.../PatientController.java` | Add count & blood-group endpoints |
| 3 | `microservices/doctor-service/.../DoctorController.java` | Add count endpoint, remove test endpoint |
| 4 | `frontend/src/services/api.ts` | Full rewrite for gateway + JWT |
| 5 | `frontend/src/App.tsx` | Add auth provider, login route, protected routes |
| 6 | `frontend/src/components/Layout.tsx` | Add logout, show username |
| 7 | `frontend/vite.config.ts` | Add proxy config |

---

## Verification Plan

### Automated Tests
1. **Start all services** using `start-backend.bat`
2. **Verify Eureka** — Visit `http://localhost:8761` and confirm all 5 services are registered
3. **Test auth flow**:
   - `POST http://localhost:8080/auth/register` with `{"name":"admin","email":"admin@test.com","password":"admin123","role":"ADMIN"}`
   - `POST http://localhost:8080/auth/token` with `{"username":"admin","password":"admin123"}` → get JWT token
   - `GET http://localhost:8080/patients` with `Authorization: Bearer <token>` → should return patient list
   - `GET http://localhost:8080/patients` without token → should return 401
4. **Start frontend** — `cd frontend && npm run dev`
5. **Test login page** — navigate to `http://localhost:5173`, should redirect to `/login`
6. **Test full flow** — Login → Dashboard → Patients → Doctors → Appointments
7. **Test logout** — Click logout → redirect to login → protected routes inaccessible

### Manual Verification
- Verify the login page design is visually premium with animations
- Verify all CRUD operations work through the gateway
- Verify token expiry handling (30 min)
