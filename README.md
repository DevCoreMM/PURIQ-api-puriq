# api-puriq — Servicio RESTful de reservas de PURIQ

Servicio web RESTful de la **Agencia de Viajes PURIQ** (proyecto final del curso Desarrollo Web Integrado, UTP). Gestiona el registro, la consulta, la modificación y la eliminación de reservas, y lo consume la aplicación Java Web **Agencia** (repositorio aparte) mediante peticiones HTTP autenticadas con Bearer Token.

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 25 | Lenguaje |
| Spring Boot | 4.2.0 | Framework del servicio |
| Spring Web MVC | 7.1 | Controladores REST |
| Spring Data JPA / Hibernate | 4.2 / 7.4 | Persistencia |
| Spring Security | — | Autenticación Basic, Bearer Token y roles |
| Bean Validation | 3.1 | Validación de los datos de entrada |
| MySQL | 8.0 | Base de datos `puriq_db` (compartida con Agencia) |
| Maven | 3.9+ | Gestión de dependencias |

## Arquitectura

```
Controller  →  Service  →  Repository  →  MySQL (puriq_db)
   ↑              ↑
  DTO       TokenService / UsuarioAutenticadoService
   ↑
SecurityConfig + TokenAuthenticationFilter
```

| Paquete | Clases |
|---|---|
| `controller` | `ReservaController`, `AuthController` |
| `service` | `ReservaService`, `TokenService`, `UsuarioAutenticadoService`, `UsuarioDetailsService` |
| `repository` | `ReservaRepository`, `UsuarioRepository` |
| `entity` | `Reserva`, `Usuario` |
| `dto` | `ReservaRequest`, `ReservaAdminRequest` |
| `config` | `SecurityConfig`, `TokenAuthenticationFilter` |

## Endpoints

Base: `http://127.0.0.1:8081/api`

| Método | Ruta | Rol | Descripción | Respuestas |
|---|---|---|---|---|
| POST | `/auth/token` | ADMIN, CLIENTE (Basic) | Genera un token válido por 30 minutos (texto plano) | 200, 401 |
| POST | `/auth/logout` | ADMIN, CLIENTE | Revoca el token | 204, 400 |
| GET | `/reservas` | ADMIN, CLIENTE | ADMIN: todas · CLIENTE: solo las propias | 200 |
| GET | `/reservas/{id}` | ADMIN, CLIENTE | Una reserva (el cliente solo accede a las suyas) | 200, 404 |
| GET | `/reservas/total` | ADMIN, CLIENTE | Cantidad de reservas según el rol | 200 |
| POST | `/reservas` | ADMIN, CLIENTE | Registra una reserva «Pendiente» y calcula el precio | 201, 400 |
| PUT | `/reservas/{id}` | ADMIN, CLIENTE | Modifica una reserva pendiente y recalcula el precio | 200, 400, 404, 409 |
| PUT | `/reservas/admin/{id}` | ADMIN | Edita una reserva pendiente (el estado debe seguir «Pendiente») | 200, 400, 403, 404, 409 |
| DELETE | `/reservas/{id}` | ADMIN, CLIENTE | Elimina una reserva pendiente | 204, 404, 409 |

Sin token, o con un token inválido, vencido o revocado, la API responde **401**. Cualquier otra ruta se rechaza.

### Cuerpo de una reserva

```json
{
  "paquete": "cusco",
  "fechaViaje": "2027-01-15",
  "adultos": 2,
  "ninos": 1,
  "hotel": "Premium",
  "comidas": true,
  "tourAdicional": 80
}
```

| Campo | Valores permitidos |
|---|---|
| `paquete` | `paracas` (S/ 899), `cusco`, `amazonico`, `cordillera`, `arequipa`, `trujillo` (S/ 1999) |
| `fechaViaje` | Hoy o una fecha futura (`AAAA-MM-DD`) |
| `adultos` / `ninos` | 1–20 / 0–19, máximo 20 viajeros en total |
| `hotel` | `Estandar` (+0), `Premium` (+100), `Lujo` (+200) |
| `comidas` | `true` (+50) o `false` |
| `tourAdicional` | `0` (Ninguna), `80` (Paseo adicional), `120` (Actividad de aventura) |
| `estado` | Solo en `/reservas/admin/{id}`; debe ser `Pendiente` |

**Precio:** `precio_unitario = paquete + hotel + comidas + tour` y `precio_total = precio_unitario × (adultos + niños)`.

## Ejecución local

1. **Base de datos.** En MySQL Workbench, ejecute los scripts `puriq_db.sql` y `puriq_datos_prueba.sql` de la carpeta `database` del repositorio Agencia, que crean:
   - `admin@puriq.com` / `Admin123*` (ADMIN)
   - `cliente@puriq.com` / `Cliente123*` (CLIENTE) con tres reservas, una de ellas pagada
2. **Credenciales.** En `src/main/resources/application.properties`, escriba el usuario y la contraseña de su MySQL:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=TU_PASSWORD
   ```
3. **Ejecutar.** En Spring Tools for Eclipse: clic derecho en el proyecto → **Run As → Spring Boot App**. También puede usar la consola:
   ```bash
   ./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
   ```
4. **Verificar.** La consola debe mostrar `Tomcat started on port 8081`. El servicio solo acepta conexiones desde el mismo equipo (`127.0.0.1`).

## Pruebas con Postman

Importe `postman/PURIQ-api-puriq.postman_collection.json`. Las credenciales ya coinciden con los datos de prueba; solo complete la variable `idReservaPagada` con el id de la reserva «Pagada (demo)» que muestra el script. Ejecute las solicitudes en orden:

| Carpeta | Pruebas | Resultado esperado |
|---|---|---|
| Token y consulta | Token, listar, total | 200 |
| Registrar, modificar y eliminar | POST, GET, PUT, DELETE, GET | 201, 200, 200, 204, 404 |
| Respuestas de error | Sin token, token inválido, ruta admin, reserva pagada, datos inválidos | 401, 401, 403, 409, 400 |
| Administrador y cierre de sesión | Token admin, listar todo, logout, token revocado | 200, 200, 204, 401 |

## Seguridad

- Contraseñas verificadas con **BCrypt**.
- Tokens generados con `SecureRandom`, almacenados en memoria, con vencimiento a los **30 minutos** y revocables. Se pierden si el servicio se reinicia.
- Autorización por roles con Spring Security: `/api/reservas/admin/**` es solo para ADMIN.
- Sesión **STATELESS** y respuestas de error sin trazas internas.

> ⚠️ No suba contraseñas reales al repositorio: deje `spring.datasource.password` con un valor de ejemplo.
