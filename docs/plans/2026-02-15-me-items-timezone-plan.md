# Sprint 1 Catálogo + Categorías Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Completar el catálogo público del Sprint 1 con categorías, detalle y búsqueda.

**Architecture:** Entidades `Item` y `Category` relacionadas many-to-many mediante `item_categories`, con servicios de consulta para listado, detalle y búsqueda. DTOs públicos para catálogo y detalle. Filtros por `type`, `category` y búsqueda por texto.

**Tech Stack:** Spring Boot 3, Spring Web, Spring Security, Spring Data JPA, Hibernate, PostgreSQL.

---

### Task 1: Migraciones de categorías

**Files:**
- Create: `src/main/resources/db/migration/V4__create_categories.sql`
- Create: `src/main/resources/db/migration/V5__create_item_categories.sql`

**Step 1: Write migration files**

No tests automatizados.

**Step 2: Verify**

Run:
```
mvn -q -DskipTests compile
```
Expected: SUCCESS.

---

### Task 2: Módulo de categorías (public)

**Files:**
- Create: `src/main/java/com/store/features/categories/entity/Category.java`
- Create: `src/main/java/com/store/features/categories/repository/CategoryRepository.java`
- Create: `src/main/java/com/store/features/categories/dto/CategoryResponse.java`
- Create: `src/main/java/com/store/features/categories/controller/CategoryController.java`
- Modify: `src/main/java/com/store/config/SecurityConfig.java`
- Test: `src/test/java/com/store/features/categories/controller/CategoryControllerTest.java`

Antes de correr Flyway, asegurar que no existan dos migraciones con el mismo número de versión.

**Step 1: Write the failing test**

```java
@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnOkForCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk());
    }
}
```

**Step 2: Run test to verify it fails**

Run:
```
mvn -q -Dtest=CategoryControllerTest test
```
Expected: FAIL 404.

**Step 3: Write minimal implementation**

```java
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream()
            .map(CategoryResponse::from)
            .toList();
    }
}
```

**Step 4: Run test to verify it passes**

Run:
```
mvn -q -Dtest=CategoryControllerTest test
```
Expected: PASS.

**Step 5: Verify**

No hay commits porque el proyecto no tiene git.

### Task 3: Catálogo público (listado + detalle + búsqueda)

**Files:**
- Modify: `src/main/java/com/store/features/items/entity/Item.java`
- Modify: `src/main/java/com/store/features/items/repository/ItemRepository.java`
- Modify: `src/main/java/com/store/features/items/service/ItemService.java`
- Modify: `src/main/java/com/store/features/items/controller/ItemController.java`
- Modify: `src/main/java/com/store/features/items/dto/ItemResponse.java`
- Create: `src/main/java/com/store/features/items/dto/ItemDetailResponse.java`
- Modify: `src/main/java/com/store/config/SecurityConfig.java`
- Test: `src/test/java/com/store/features/items/controller/ItemControllerTest.java`

**Step 1: Write the failing test**

```java
@SpringBootTest
@AutoConfigureMockMvc
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnOkForPublicItems() throws Exception {
        mockMvc.perform(get("/api/items"))
                .andExpect(status().isOk());
    }
}
```

**Step 2: Run test to verify it fails**

Run:
```
mvn -q -Dtest=ItemControllerTest test
```
Expected: FAIL 404.

**Step 3: Write minimal implementation**

```java
@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    @GetMapping
    public List<ItemResponse> list(@RequestParam(required = false) Item.ItemType type,
                                   @RequestParam(required = false) String category) {
        return itemService.list(type, category);
    }

    @GetMapping("/{slug}")
    public ItemDetailResponse detail(@PathVariable String slug) {
        return itemService.detail(slug);
    }

    @GetMapping("/search")
    public List<ItemResponse> search(@RequestParam String q,
                                     @RequestParam(required = false) String category) {
        return itemService.search(q, category);
    }
}
```

**Step 4: Run test to verify it passes**

Run:
```
mvn -q -Dtest=ItemControllerTest test
```
Expected: PASS.

**Step 5: Verify**

No hay commits porque el proyecto no tiene git.

---

### Task 4: SQL de ejemplo para insertar datos

**Files:**
- No files

**Step 1: Provide SQL inserts**

Entregar ejemplos de 3 categorías y 10 items (cursos) con relaciones.
