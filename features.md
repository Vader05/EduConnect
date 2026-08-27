# Plan de Implementación - EduConnect API

## Objetivo

Desarrollar una API REST para la plataforma académica **EduConnect** utilizando:

- Java 21
- Spring Boot 3
- Spring Security 6
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven

Aplicando los patrones y conceptos evaluados en el examen:

- Arquitectura Limpia por Capas
- DTO Pattern
- Java Records
- Bean Validation
- RBAC (Role Based Access Control)
- HandlerInterceptor
- ThreadLocal Context Pattern
- Global Exception Handling
- Repository Pattern
- Service Layer Pattern
- Logging con Lombok (@Slf4j)

---

# 1. Arquitectura del Proyecto

## Estructura de paquetes

```text
com.educonnect

├── config
│   ├── SecurityConfig
│   └── WebConfig
│
├── controller
│   ├── EstudianteController
│   ├── CursoController
│   └── InscripcionController
│
├── dto
│   ├── request
│   └── response
│
├── entity
│   ├── Usuario
│   ├── Rol
│   ├── Curso
│   └── Inscripcion
│
├── repository
│   ├── UsuarioRepository
│   ├── RolRepository
│   ├── CursoRepository
│   └── InscripcionRepository
│
├── service
│   ├── EstudianteService
│   ├── CursoService
│   └── InscripcionService
│
├── interceptor
│   └── AppHeaderInterceptor
│
├── context
│   └── AppContextHolder
│
├── exception
│   ├── ResourceNotFoundException
│   ├── ErrorResponseDTO
│   └── GlobalExceptionHandler
│
└── EduConnectApplication
```

---

# 2. Modelo de Dominio

## Usuario

Responsabilidades:

- Representar estudiantes y administradores.
- Mantener credenciales de acceso.
- Asociarse a múltiples roles.

### Restricciones

- email único.
- password almacenado con BCrypt.

### Relaciones

```java
@ManyToMany
private Set<Rol> roles;
```

### equals() y hashCode()

Basados únicamente en:

```java
email
```

---

## Rol

Responsabilidades:

- Definir permisos del sistema.

Roles requeridos:

```text
ROLE_ADMIN
ROLE_ESTUDIANTE
```

### Restricciones

```java
nombre UNIQUE
```

---

## Curso

Responsabilidades:

- Mantener el catálogo académico.

### Restricciones

```java
codigo UNIQUE
```

Ejemplo:

```text
JAVA-101
SPRING-BOOT-201
```

### equals() y hashCode()

Basados únicamente en:

```java
codigo
```

---

## Inscripcion

Responsabilidades:

- Relacionar un estudiante con un curso.

### Relaciones

```java
@ManyToOne
Usuario estudiante

@ManyToOne
Curso curso
```

### Estado inicial

```text
ACTIVO
```

---

# 3. DTO Pattern (Obligatorio)

## Objetivo

Separar:

- Modelo de persistencia (Entity)
- Modelo de transporte (DTO)

Evitar exponer entidades directamente.

---

## DTOs de Entrada

### EstudianteRequestDTO

```java
public record EstudianteRequestDTO(
    @NotBlank String nombre,
    @Email String email,
    @Size(min = 8) String password
){}
```

---

### CursoRequestDTO

```java
public record CursoRequestDTO(
    @NotBlank String codigo,
    @NotBlank String titulo,
    String descripcion
){}
```

---

### InscripcionRequestDTO

```java
public record InscripcionRequestDTO(
    Long estudianteId,
    Long cursoId
){}
```

---

## DTOs de Salida

### EstudianteResponseDTO

```java
public record EstudianteResponseDTO(
    Long id,
    String nombre,
    String email
){}
```

---

### CursoResponseDTO

```java
public record CursoResponseDTO(
    Long id,
    String codigo,
    String titulo,
    String descripcion
){}
```

---

### InscripcionResponseDTO

```java
public record InscripcionResponseDTO(
    Long id,
    String estudiante,
    String curso,
    LocalDateTime fechaInscripcion,
    String estado
){}
```

---

# 4. Repository Pattern

## Objetivo

Abstraer el acceso a la base de datos.

---

## UsuarioRepository

```java
Optional<Usuario> findByEmail(String email);

boolean existsByEmail(String email);
```

---

## CursoRepository

```java
Optional<Curso> findByCodigo(String codigo);
```

---

## InscripcionRepository

Implementar optimización N+1.

```java
@Query("""
SELECT i
FROM Inscripcion i
JOIN FETCH i.estudiante
JOIN FETCH i.curso
WHERE i.curso.id = :cursoId
""")
List<Inscripcion> findByCursoIdWithDetails(
        Long cursoId);
```

---

# 5. Service Layer Pattern

## Objetivo

Centralizar la lógica de negocio.

---

## EstudianteService

### Funciones

- registrar()
- listar()
- eliminar()

### Reglas

- Validar email único.
- Encriptar contraseña.
- Asignar ROLE_ESTUDIANTE.

---

## CursoService

### Funciones

- crearCurso()
- listarCursos()

### Reglas

- Validar código único.

---

## InscripcionService

### Funciones

- inscribir()
- cancelar()
- listarPorCurso()

### Reglas

- Validar existencia de estudiante.
- Validar existencia de curso.
- Crear inscripción ACTIVO.

---

# 6. Seguridad (RBAC)

## Patrón

Role Based Access Control

---

## Autenticación

HTTP Basic Authentication

```java
http.httpBasic()
```

---

## Password Encoder

```java
@Bean
PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

---

## Autorización

| Endpoint | Rol |
|-----------|------|
| POST /api/estudiantes | PermitAll |
| GET /api/estudiantes | ADMIN |
| DELETE /api/estudiantes/{id} | ADMIN |
| POST /api/cursos | ADMIN |
| GET /api/cursos | ADMIN, ESTUDIANTE |
| POST /api/inscripciones | ADMIN, ESTUDIANTE |
| GET /api/inscripciones/curso/{id} | ADMIN, ESTUDIANTE |
| DELETE /api/inscripciones/{id} | ADMIN |

---

# 7. Interceptor Pattern

## Objetivo

Capturar información común de cada petición.

Cabecera requerida:

```http
X-Academic-Term: 2026-I
```

---

## AppContextHolder

Patrón Context Holder usando ThreadLocal.

```java
public class AppContextHolder {

    private static final ThreadLocal<String> TERM =
            new ThreadLocal<>();

    public static void set(String value) {
        TERM.set(value);
    }

    public static String get() {
        return TERM.get();
    }

    public static void clear() {
        TERM.remove();
    }
}
```

---

## AppHeaderInterceptor

### preHandle()

```java
String term =
request.getHeader("X-Academic-Term");
```

Guardar en:

```java
AppContextHolder.set(term);
```

---

### afterCompletion()

Limpiar contexto.

```java
AppContextHolder.clear();
```

---

# 8. Logging Profesional

## Patrón

Cross Cutting Concern

---

Evitar:

```java
System.out.println(...)
```

Utilizar:

```java
@Slf4j
```

---

Ejemplo

```java
log.info("Curso creado {}", curso.getCodigo());

log.warn("Intento de acceso denegado");

log.error("Error procesando inscripción", ex);
```

---

# 9. Global Exception Handling (BONUS)

## Patrón

Exception Translation Pattern

---

## ErrorResponseDTO

```java
public record ErrorResponseDTO(
    LocalDateTime timestamp,
    int status,
    String error,
    String message
){}
```

---

## ResourceNotFoundException

```java
public class ResourceNotFoundException
        extends RuntimeException {

    public ResourceNotFoundException(
            String message) {
        super(message);
    }
}
```

---

## GlobalExceptionHandler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
}
```

---

Capturar:

```java
ResourceNotFoundException
```

Responder:

```json
{
  "timestamp":"2026-01-01T10:00:00",
  "status":404,
  "error":"Not Found",
  "message":"Curso no encontrado"
}
```

---

# 10. Controladores REST

## EstudianteController

```http
POST   /api/estudiantes
GET    /api/estudiantes
DELETE /api/estudiantes/{id}
```

---

## CursoController

```http
POST /api/cursos
GET  /api/cursos
```

---

## InscripcionController

```http
POST   /api/inscripciones
GET    /api/inscripciones/curso/{id}
DELETE /api/inscripciones/{id}
```

---

# 11. Flujo de Desarrollo Recomendado

## Fase 1

Configuración inicial

- Crear proyecto Spring Boot
- Configurar PostgreSQL
- Configurar Lombok

---

## Fase 2

Entidades JPA

- Rol
- Usuario
- Curso
- Inscripcion

---

## Fase 3

Repositorios

- UsuarioRepository
- RolRepository
- CursoRepository
- InscripcionRepository

---

## Fase 4

DTOs y Validaciones

- Request DTOs
- Response DTOs
- Bean Validation

---

## Fase 5

Servicios

- EstudianteService
- CursoService
- InscripcionService

---

## Fase 6

Controladores REST

Implementar todos los endpoints.

---

## Fase 7

Spring Security

- UserDetailsService
- BCrypt
- SecurityFilterChain
- RBAC

---

## Fase 8

Interceptor + ThreadLocal

- AppContextHolder
- AppHeaderInterceptor
- WebConfig

---

## Fase 9

Logging

- Reemplazar System.out.println
- Añadir @Slf4j

---

## Fase 10

Bonus

- ResourceNotFoundException
- GlobalExceptionHandler
- ErrorResponseDTO

---

# Resultado Esperado

Una API REST completamente funcional que demuestre:

- Arquitectura por capas
- DTO Pattern
- Repository Pattern
- Service Layer Pattern
- RBAC
- Spring Security
- JPA/Hibernate
- JOIN FETCH para evitar N+1
- ThreadLocal Context Pattern
- Global Exception Handling
- Logging profesional
- Java Records
- Bean Validation

Compilable mediante:

```bash
mvn clean compile
```