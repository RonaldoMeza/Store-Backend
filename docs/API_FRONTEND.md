# API para Frontend (DNK-STORE)

Base URL: `http://localhost:{PORT}`  
Puerto por defecto: `8085` (configurable con `SERVER_PORT`)

Zona horaria: `America/Lima` (timestamps JSON y JDBC)

## Autenticación
Se usa Firebase ID Token.

Header requerido:
```
Authorization: Bearer <FIREBASE_ID_TOKEN>
```

## Endpoints Públicos

### Health
**GET** `/api/health`

Respuesta 200:
```json
{ "status": "ok" }
```

### Health Actuator
**GET** `/actuator/health`

Respuesta 200 (Spring Actuator):
```json
{ "status": "UP" }
```

### Catálogo público
**GET** `/api/items`

Query params:
- `type` (opcional): `COURSE` | `DIGITAL` | `PHYSICAL`
- `category` (opcional): slug de categoría

Solo devuelve items con `status = PUBLISHED`.

Respuesta 200:
```json
[
  {
    "id": "uuid",
    "name": "Curso React",
    "slug": "curso-react",
    "description": "Aprende React desde cero",
    "price": 199.00,
    "currency": "USD",
    "imageUrl": "https://...",
    "type": "COURSE",
    "status": "PUBLISHED",
    "stock": 100,
    "createdAt": "2026-02-15T12:00:00",
    "updatedAt": "2026-02-15T12:00:00"
  }
]
```

Ejemplo:
```
GET /api/items?type=COURSE&category=frontend
```

### Detalle público
**GET** `/api/items/{slug}`

Respuesta 200:
```json
{
  "id": "uuid",
  "name": "Curso React",
  "slug": "curso-react",
  "description": "Aprende React desde cero",
  "price": 199.00,
  "currency": "USD",
  "imageUrl": "https://...",
  "type": "COURSE",
  "status": "PUBLISHED",
  "stock": 100,
  "createdAt": "2026-02-15T12:00:00",
  "updatedAt": "2026-02-15T12:00:00",
  "categories": [
    { "id": "uuid", "name": "Frontend", "slug": "frontend" }
  ]
}
```

### Búsqueda pública
**GET** `/api/items/search`

Query params:
- `q` (requerido)
- `category` (opcional): slug de categoría

Respuesta 200:
```json
[
  {
    "id": "uuid",
    "name": "Curso React",
    "slug": "curso-react",
    "description": "Aprende React desde cero",
    "price": 199.00,
    "currency": "USD",
    "imageUrl": "https://...",
    "type": "COURSE",
    "status": "PUBLISHED",
    "stock": 100,
    "createdAt": "2026-02-15T12:00:00",
    "updatedAt": "2026-02-15T12:00:00"
  }
]
```

### Categorías públicas
**GET** `/api/categories`

Respuesta 200:
```json
[
  {
    "id": "uuid",
    "name": "Frontend",
    "slug": "frontend",
    "description": "Cursos de frontend",
    "parentId": null,
    "createdAt": "2026-02-15T12:00:00",
    "updatedAt": "2026-02-15T12:00:00"
  }
]
```

## Endpoints Protegidos

### Login / Provisionar usuario
**POST** `/api/auth/login`

Requiere `Authorization: Bearer <token>`.

Respuesta 200:
```json
{
  "id": "uuid",
  "email": "user@mail.com",
  "name": "Juan Pérez",
  "photoUrl": "https://...",
  "role": "GENERAL",
  "status": "ACTIVE"
}
```

Errores:
- 400: header inválido o ausente
- 401: token inválido
- 500: error interno

### Mi perfil
**GET** `/api/me`

Requiere `Authorization: Bearer <token>`.

Respuesta 200 (misma forma que login):
```json
{
  "id": "uuid",
  "email": "user@mail.com",
  "name": "Juan Pérez",
  "photoUrl": "https://...",
  "role": "GENERAL",
  "status": "ACTIVE"
}
```

Errores:
- 401: token inválido o usuario no provisionado

## Códigos y enums

Roles:
- `GENERAL`
- `ADMIN`

Estados de usuario:
- `ACTIVE`
- `BLOCKED`

Tipos de item:
- `COURSE`
- `DIGITAL`
- `PHYSICAL`

Estados de item:
- `DRAFT`
- `PUBLISHED`
- `ARCHIVED`
