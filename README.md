# Sistema de Control de Acceso a Coworkings Empresariales

API REST para la gestión de acceso a espacios de coworking. Permite registrar ingresos y salidas de personas, administrar sedes y operadores, generar cupones de fidelidad automáticamente y consultar indicadores de uso.

---

## Tecnologías utilizadas

| Tecnología | Versión |
|---|---|
| Java | 25 |
| Spring Boot | 4.0.3 |
| Spring Security + JWT (JJWT) | Stateless / 0.12.6 |
| Spring Data JPA | — |
| H2 Database (desarrollo) | — |
| PostgreSQL (producción) | 16 |
| Resilience4j Circuit Breaker | 2.3.0 |
| SpringDoc OpenAPI (Swagger) | 2.8.6 |
| Lombok | — |
| Maven | — |
| Docker + Docker Compose | — |
| JaCoCo (cobertura) | 0.8.13 |
| SonarQube | 10 Community |

---

## Requisitos previos

- **JDK 25** (o compatible con Java 25)
- **Maven 3.9+** (o usar el wrapper `./mvnw` incluido)
- **Docker Desktop** (para ejecución con contenedores)
- **Postman** (opcional, para probar los endpoints)

---

## Cómo ejecutar

### Opción 1 — Local (H2 en memoria)

```bash
git clone https://github.com/kevinalexisesma/Acceso-Coworkings.git
cd .\Acceso-Coworkings\
./mvnw spring-boot:run
```

La aplicación arranca en `http://localhost:8080` con base de datos H2 en memoria.
Consola H2 disponible en: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:coworkingdb`
- Usuario: `sa` | Contraseña: *(vacía)*

### Opción 2 — Docker Compose (PostgreSQL)

```bash
git clone https://github.com/kevinalexisesma/Acceso-Coworkings.git
cd .\Acceso-Coworkings\
docker compose up --build -d
```

Levanta dos contenedores:
- `accesocoworking-db-1` — PostgreSQL 16
- `accesocoworking-app-1` — Aplicación Spring Boot

La aplicación queda disponible en `http://localhost:8080`.

#### Variables de entorno (opcional)

Crea un archivo `.env` en la raíz basándote en `.env.example`:

```env
DB_USERNAME=coworking
DB_PASSWORD=coworking123
JWT_SECRET=nelumboCoworkingSecretKey2024_AaBbCcDdEeFfGgHh
ADMIN_EMAIL=admin@mail.com
ADMIN_PASSWORD=admin
SERVER_PORT=8080
```

---

## Usuario precargado

Al arrancar la aplicación se crea automáticamente el usuario administrador:

| Campo | Valor |
|---|---|
| Email | `admin@mail.com` |
| Contraseña | `admin` |
| Rol | `ADMIN` |

---

## Diagrama Entidad-Relación

```mermaid
erDiagram
    USUARIOS {
        bigint id PK
        varchar email UK
        varchar password
        varchar nombre
        varchar role
        boolean activo
        timestamp created_at
    }

    SEDES {
        bigint id PK
        varchar nombre
        varchar direccion
        int capacidad_maxima
        decimal costo_por_hora
        boolean activa
    }

    OPERADOR_SEDE {
        bigint id PK
        bigint usuario_id FK
        bigint sede_id FK
    }

    REGISTRO_ACCESO {
        bigint id PK
        varchar documento_persona
        varchar nombre_persona
        varchar email_persona
        bigint sede_id FK
        bigint operador_ingreso_id FK
        bigint operador_salida_id FK
        timestamp fecha_ingreso
        timestamp fecha_salida
        double tiempo_horas
        decimal valor_pagar
        varchar estado
    }

    CUPONES {
        bigint id PK
        varchar documento_persona
        bigint sede_id FK
        timestamp fecha_generacion
        date fecha_vencimiento
        varchar estado
        timestamp fecha_uso
    }

    NOTIFICACION_LOG {
        bigint id PK
        varchar email
        varchar documento
        varchar mensaje
        varchar sede
        timestamp fecha_envio
        boolean exitoso
    }

    USUARIOS ||--o{ OPERADOR_SEDE : "opera en"
    SEDES    ||--o{ OPERADOR_SEDE : "tiene operadores"
    SEDES    ||--o{ REGISTRO_ACCESO : "registra accesos"
    SEDES    ||--o{ CUPONES : "genera cupones"
    USUARIOS ||--o{ REGISTRO_ACCESO : "operador ingreso"
    USUARIOS ||--o{ REGISTRO_ACCESO : "operador salida"
```

---

## Endpoints disponibles

### Autenticación

| Método | Endpoint | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/auth/login` | Público | Obtener token JWT |

### Usuarios

| Método | Endpoint | Rol requerido | Descripción |
|---|---|---|---|
| POST | `/api/usuarios/operador` | ADMIN | Crear operador |
| GET | `/api/usuarios/operadores` | ADMIN | Listar operadores |

### Sedes

| Método | Endpoint | Rol requerido | Descripción |
|---|---|---|---|
| POST | `/api/sedes` | ADMIN | Crear sede |
| GET | `/api/sedes` | ADMIN | Listar sedes |
| GET | `/api/sedes/{id}` | ADMIN / OPERADOR | Detalle de sede |
| PUT | `/api/sedes/{id}` | ADMIN | Actualizar sede |
| DELETE | `/api/sedes/{id}` | ADMIN | Desactivar sede |
| POST | `/api/sedes/asignar-operador` | ADMIN | Asignar operador a sede |

### Accesos

| Método | Endpoint | Rol requerido | Descripción |
|---|---|---|---|
| POST | `/api/accesos/ingreso` | OPERADOR | Registrar ingreso de persona |
| POST | `/api/accesos/salida` | OPERADOR | Registrar salida + calcular valor |
| GET | `/api/accesos/personas-en-sede` | OPERADOR | Personas actualmente en la sede |
| GET | `/api/accesos/historial` | ADMIN / OPERADOR | Historial de accesos |

### Cupones

| Método | Endpoint | Rol requerido | Descripción |
|---|---|---|---|
| POST | `/api/cupones/{id}/usar` | OPERADOR | Marcar cupón como utilizado |
| GET | `/api/cupones/persona/{documento}` | ADMIN / OPERADOR | Cupones de una persona |

### Indicadores

| Método | Endpoint | Rol requerido | Descripción |
|---|---|---|---|
| GET | `/api/indicadores/top-personas` | ADMIN / OPERADOR | Top 10 personas con más ingresos (global) |
| GET | `/api/indicadores/top-personas-sede/{sedeId}` | ADMIN / OPERADOR | Top 10 personas por sede |
| GET | `/api/indicadores/primer-ingreso` | ADMIN / OPERADOR | Personas con primer ingreso hoy |
| GET | `/api/indicadores/ingresos-economicos?periodo=hoy\|semana\|mes\|anio` | OPERADOR | Facturación de la sede del operador |
| GET | `/api/indicadores/top-operadores-semana` | ADMIN | Top 3 operadores por registros en la semana |
| GET | `/api/indicadores/top-sedes-facturacion` | ADMIN | Top 3 sedes por facturación semanal |

---

## Autenticación

Todos los endpoints protegidos requieren el header:

```
Authorization: Bearer <token>
```

El token se obtiene haciendo `POST /api/auth/login` y tiene una vigencia de **6 horas**.

---

## Lógica de cupones de fidelidad

Cuando una persona acumula **más de 20 horas** en una misma sede (suma de todos sus registros finalizados), el sistema:

1. Genera automáticamente un cupón con vigencia de **10 días**.
2. Registra una notificación en el log del sistema.
3. El cupón solo se genera **una vez** por persona y sede.

Los cupones vencidos son marcados como `EXPIRADO` automáticamente cada medianoche mediante un job programado (`@Scheduled`).

---

## Documentación Swagger

Con la aplicación corriendo, accede a la documentación interactiva en:

```
http://localhost:8080/swagger-ui.html
```

---

## Colección Postman

El archivo `Acceso Coworking.postman_collection.json` está en la raíz del proyecto.

### Importar en Postman

1. Abrir Postman → **Import** → seleccionar el archivo JSON.
2. Crear un **Environment** con las variables:

| Variable | Valor por defecto |
|---|---|
| `base_url` | `http://localhost:8080` |
| `token_admin` | *(se llena automáticamente al hacer login admin)* |
| `token_operador` | *(se llena automáticamente al hacer login operador)* |

### Flujo de prueba sugerido

```
1. Auth → POST Login Admin          → guarda token_admin automáticamente
2. Usuarios → POST Crear Operador
3. Auth → POST Login Operador       → guarda token_operador automáticamente
4. Sedes → POST Crear Sede
5. Sedes → POST Asignar Operador a Sede
6. Accesos → POST Registrar Ingreso
7. Accesos → POST Registrar Salida
8. Indicadores → (cualquier endpoint)
```

---

## Tests y cobertura

```bash
./mvnw test
```

- **164 tests**, 0 fallos
- Cobertura JaCoCo: **99% instrucciones**, **97% branches**

Reporte HTML generado en `target/site/jacoco/index.html`.

---

## CI/CD y calidad de código

El proyecto incluye configuración lista para usar con Docker Compose profiles:

```bash
# Levantar SonarQube
docker compose --profile sonar up -d

# Ejecutar análisis
./mvnw sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=<TOKEN>

# Levantar Jenkins
docker compose --profile jenkins up -d
```

El `Jenkinsfile` en la raíz define el pipeline completo: build → test → análisis → Docker build.

---

## Estructura del proyecto

```
src/main/java/com/nelumbo/accesoCoworking/
├── config/          # SecurityConfig, OpenApiConfig, DataInitializer, CuponScheduler
├── controller/      # AuthController, UsuarioController, SedeController,
│                    # AccesoController, CuponController, IndicadorController
├── dto/             # Requests y Responses
├── entity/          # Usuario, Sede, OperadorSede, RegistroAcceso, Cupon, NotificacionLog
├── enums/           # Role, AccessStatus, CouponStatus
├── exception/       # Excepciones personalizadas + GlobalExceptionHandler
├── repository/      # 6 repositorios JPA
├── security/        # JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService, AuthEntryPoint
└── service/
    ├── AccesoMapper.java
    └── impl/        # Implementaciones de todos los servicios
```
