# DNK-STORE Backend - Architecture Plan

## 1. Overview

DNK-STORE es una plataforma de venta de cursos en video con:
- Autenticación segura (Firebase Auth)
- Pagos internacionales con Stripe
- Control de acceso a cursos comprados
- Protección de contenido
- Panel de administración
- Auditoría de eventos críticos

Este backend seguirá un patrón **MVC by Features**, organizado por módulos funcionales.

---

## 2. Architecture Pattern

### Pattern: MVC by Features

Cada feature contiene:
- Controller (HTTP layer)
- Service (Business logic)
- Repository (Persistence)
- DTOs (Request/Response models)
- Entities (Database models)

Esto permite:
- Escalabilidad modular
- Mantenibilidad
- Simplicidad comparado con Clean Architecture completa

---

## 3. Base Package

`com.store`

---

## 4. Project Structure

com.store
│
├── config/
│   ├── SecurityConfig
│   ├── WebConfig
│   ├── OpenApiConfig
│
├── common/
│   ├── exception/
│   ├── response/
│   ├── security/
│   ├── util/
│
├── features/
│   ├── auth/
│   ├── users/
│   ├── courses/
│   ├── payments/
│   ├── enrollments/
│   ├── video/
│   ├── audit/


---

## 5. Core Modules

### 5.1 Auth Module

Responsabilidad:
- Validar Firebase ID Token
- Provisionar usuario en BD si no existe
- Resolver rol del usuario

Flujo:
1. Front envía `Authorization: Bearer <firebase_token>`
2. Backend valida token con Firebase Admin SDK
3. Busca o crea usuario en DB
4. Aplica rol desde DB

Bootstrap:
- Variable `BOOTSTRAP_ADMIN_EMAIL`
- Si coincide en primer login → rol ADMIN

---

### 5.2 Users Module (Admin)

Responsabilidad:
- Gestión de usuarios
- Cambiar rol
- Bloquear / activar usuario

Endpoints:
- GET /api/admin/users
- PATCH /api/admin/users/{id}/role
- PATCH /api/admin/users/{id}/status

---

### 5.3 Courses Module

Responsabilidad:
- Listado público de cursos
- Detalle por slug
- CRUD de cursos (admin)

Endpoints públicos:
- GET /api/courses
- GET /api/courses/{slug}

Endpoints admin:
- POST /api/admin/courses
- PUT /api/admin/courses/{id}

---

### 5.4 Payments Module

Responsabilidad:
- Crear sesión de pago Stripe
- Validar webhook Stripe
- Crear orden y enrollments

Endpoints:
- POST /api/payments/checkout
- POST /api/webhooks/stripe

Reglas:
- Confirmación SOLO por webhook
- Validación de firma Stripe
- Idempotencia obligatoria
- Estados: PENDING → PAID → FAILED

---

### 5.5 Enrollments Module

Responsabilidad:
- Biblioteca del estudiante
- Validar acceso a cursos comprados

Endpoints:
- GET /api/me/library
- GET /api/me/courses/{courseId}

---

### 5.6 Video Module

Responsabilidad:
- Generar token o URL firmada para reproducción
- Control básico de acceso

Endpoint:
- POST /api/video/play

En MVP:
- Implementación stub
- Futuro: integración con proveedor (Mux / Cloudflare Stream)

---

### 5.7 Audit Module

Responsabilidad:
- Registrar eventos críticos

Eventos:
- Login
- Cambio de rol
- Compra
- Acceso a video
- Bloqueos

Endpoint admin:
- GET /api/admin/audit

---

## 6. Database Schema (Initial)

### users
- id (UUID)
- firebase_uid (unique)
- email (unique)
- role (STUDENT, ADMIN)
- status (ACTIVE, BLOCKED)
- created_at

### courses
- id
- slug
- title
- description
- price
- status
- created_at

### course_modules
- id
- course_id
- title
- order_index

### course_lessons
- id
- module_id
- title
- video_asset_id
- order_index

### orders
- id
- user_id
- status
- total
- currency
- stripe_session_id
- created_at

### order_items
- id
- order_id
- course_id
- price

### enrollments
- id
- user_id
- course_id
- created_at

### audit_logs
- id
- user_id
- event_type
- metadata_json
- created_at

---

## 7. Security Strategy

- Firebase Authentication (ID Token verification)
- Roles stored in DB
- Spring Security with role-based access
- Webhook signature validation
- Global exception handling
- CORS properly configured
- Actuator health endpoint

---

## 8. Observability

- Spring Boot Actuator
- Structured logging
- Audit logs in DB

---

## 9. MVP Scope

MVP incluye:
- Autenticación Firebase
- Catálogo público
- Checkout Stripe
- Webhook validado
- Biblioteca de cursos
- Panel admin básico
- Auditoría básica
- Video stub

---

## 10. Roadmap (Sprints)

El desarrollo se realizará en 4 sprints incrementales:

### Sprint 1: Fundación + Catálogo
- Configuración base (Spring Boot, DB, Security)
- Autenticación con Firebase
- Módulo de Usuarios (registro/login)
- Módulo de Cursos (lectura pública)

### Sprint 2: Pagos + Inscripciones
- Integración con Stripe (Checkout)
- Webhook de confirmación de pagos
- Módulo de Inscripciones (Enrollments)
- Biblioteca del usuario (Mis cursos)

### Sprint 3: Administración + Video
- Panel de Administración (Gestión de cursos y usuarios)
- Módulo de Video (Stub/Simulación)
- Auditoría de eventos

### Sprint 4: Producción + Pulido
- Ajustes finales
- Validaciones de seguridad
- Preparación para despliegue
