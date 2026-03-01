## Objetivo
Completar Sprint 1 de catálogo público con categorías, listado, detalle y búsqueda, además de `/api/me` y zona horaria de Perú.

## Alcance
- Endpoint autenticado `GET /api/me`.
- Catálogo público: categorías, listado, detalle y búsqueda.
- Configurar zona horaria `America/Lima` para JSON y persistencia.

## Contratos API

### GET /api/me (auth)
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

### GET /api/categories (public)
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

### GET /api/items (public)
Query params opcionales: `type`, `category`
Respuesta 200:
```json
[
  {
    "id": "uuid",
    "name": "Curso React",
    "slug": "curso-react",
    "description": "Aprende React desde cero",
    "price": 199,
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

### GET /api/items/{slug} (public)
Respuesta 200:
```json
{
  "id": "uuid",
  "name": "Curso React",
  "slug": "curso-react",
  "description": "Aprende React desde cero",
  "price": 199,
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

### GET /api/items/search (public)
Query params: `q` (requerido), `category` (opcional)
Respuesta 200:
```json
[
  {
    "id": "uuid",
    "name": "Curso React",
    "slug": "curso-react",
    "description": "Aprende React desde cero",
    "price": 199,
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

## Arquitectura
- `/api/me` obtiene el usuario desde el `SecurityContext` (usuario en DB).
- `categories` con relación many-to-many a `items` vía `item_categories`.
- `/api/items` lista solo `PUBLISHED`, con filtros opcionales.
- `/api/items/{slug}` retorna detalle público con categorías.
- `/api/items/search` busca por nombre/descripcion con filtro opcional de categoría.
- Zona horaria `America/Lima` aplicada a serialización JSON y JDBC.

## Manejo de errores
- `/api/me`: 401 si token inválido o ausente.
- `/api/items`: 200 con lista vacía si no hay datos.
- `/api/items/{slug}`: 404 si no existe o no está `PUBLISHED`.
- `/api/items/search`: 400 si falta `q`.

## Configuración de zona horaria
- `spring.jackson.time-zone=America/Lima`
- `spring.jpa.properties.hibernate.jdbc.time_zone=America/Lima`
- (opcional) JVM `-Duser.timezone=America/Lima`

## Verificación
- Probar `GET /api/me` con token válido.
- Probar `GET /api/categories` sin token.
- Probar `GET /api/items` con filtros.
- Probar `GET /api/items/{slug}` con slug válido/inválido.
- Probar `GET /api/items/search` con y sin `q`.
- Verificar timestamps en zona Perú.
