# Veterinaria San Marcos · Backend

Backend de la tienda Veterinaria San Marcos (DSY1104).
Son **7 microservicios Spring Boot**, más un **API Gateway** y un servidor **Eureka** (Spring Cloud).

Cada microservicio tiene **su propia base de datos en su propio servidor MySQL**. Si un servidor se cae,
solo deja de funcionar su microservicio y el resto de la página sigue funcionando.
Las tablas se crean y versionan con **Flyway**: en cada base aparece la tabla `flyway_schema_history`
con los scripts que se ejecutaron.

| Módulo | Puerto | Base de datos (servidor) | Responsabilidad |
|---|---|---|---|
| eureka-server | 8761 | — | Registro de servicios: cada servicio se anota con su nombre, dirección y puerto |
| api-gateway | 8080 | — | Puerta de entrada única para el frontend: envía cada petición al microservicio que corresponde |
| ms-usuarios | 8081 | usuarios_db (3307) | Login con JWT, registro, renovación de tokens, CRUD de usuarios y roles |
| ms-productos | 8082 | productos_db (3308) | CRUD de productos y categorías, ofertas, stock crítico |
| ms-ordenes | 8083 | ordenes_db (3309) | Compra, pago simulado, boleta y estado del despacho |
| ms-contacto | 8084 | contacto_db (3310) | Mensajes entre clientes y el personal: el cliente escribe, el personal responde |
| ms-blog | 8085 | blog_db (3311) | Artículos del blog: lectura pública, administración desde el panel |
| ms-imagenes | 8086 | imagenes_db (3312) | Fotos de productos, categorías y artículos (subir, ver, eliminar) |
| ms-carrito | 8087 | carrito_db (3313) | Carrito guardado en el servidor con precios y stock actualizados |

Rutas del gateway (`api-gateway/src/main/resources/application.yml`):

| Ruta | Microservicio |
|---|---|
| `/api/auth/**`, `/api/usuarios/**` | `lb://ms-usuarios` |
| `/api/productos/**`, `/api/categorias/**` | `lb://ms-productos` |
| `/api/ordenes/**` | `lb://ms-ordenes` |
| `/api/contacto/**` | `lb://ms-contacto` |
| `/api/blog/**` | `lb://ms-blog` |
| `/api/imagenes/**` | `lb://ms-imagenes` |
| `/api/carrito/**` | `lb://ms-carrito` |

`lb://` significa que el gateway busca el servicio por su nombre en Eureka. Los microservicios también
se llaman entre sí por su nombre:

- `ms-ordenes` → `ms-productos`: precios y descuento de stock al comprar.
- `ms-carrito` → `ms-productos`: precios, stock e imágenes actuales del carrito.
- `ms-productos` y `ms-blog` → `ms-imagenes`: revisan que la imagen exista antes de guardar.

## Requisitos

- Java 17 o 21
- Visual Studio Code con las extensiones **Extension Pack for Java** y **Spring Boot Extension Pack**
- **Windows:** Laragon instalado (se usa su MySQL; no hace falta encender el MySQL de Laragon).
- **Linux:** Podman o Docker.

## Cómo ejecutar

1. **Encender las bases de datos** (un servidor MySQL por microservicio):
   - Windows: doble clic en `bases-de-datos\iniciar-bases.bat`
   - Linux: `./bases-de-datos/iniciar-bases.sh`

   La primera vez tarda 1 a 2 minutos porque crea los 7 servidores. Ver `bases-de-datos/README.md`.
2. Abrir esta carpeta en VS Code y esperar **Java: Ready**.
3. En **Spring Boot Dashboard**, iniciar en este orden:
   1. `eureka-server`
   2. los 7 microservicios (`ms-...`)
   3. `api-gateway`

   Al arrancar, cada microservicio ejecuta sus scripts de Flyway: crea las tablas y carga los datos iniciales.
4. Comprobar:
   - Panel de Eureka: http://localhost:8761 (deben aparecer 8 servicios registrados)
   - API por el gateway: http://localhost:8080/api/productos
   - Swagger unificado: http://localhost:8080/swagger-ui.html (menú **Select a definition**)

## Flyway

Los scripts están en `src/main/resources/db/migration` de cada microservicio:

| Script | Qué hace |
|---|---|
| `V1__crear_tablas.sql` | Crea las tablas, llaves y restricciones |
| `V2__datos_iniciales.sql` | Carga los datos de ejemplo |
| `ms-imagenes/src/main/java/db/migration/V2__Imagenes_iniciales.java` | Migración en Java: carga las fotos iniciales |

Hibernate ya **no** crea tablas (`spring.jpa.hibernate.ddl-auto=none`): solo las usa.
Para cambiar una tabla se agrega un script nuevo (por ejemplo `V3__agregar_telefono.sql`) y Flyway lo
ejecuta una sola vez al reiniciar el microservicio. Los scripts ya ejecutados **no se modifican**.

En DBeaver o HeidiSQL, conectarse a `localhost` con el puerto de cada servidor (3307 a 3313),
usuario `root` sin contraseña, y abrir la tabla `flyway_schema_history`.

## Cuentas de prueba

| Rol | Correo | Contraseña |
|---|---|---|
| Administrador | admin@veterinaria.cl | admin123 |
| Recepcionista | recepcion@veterinaria.cl | recep123 |
| Cliente | cliente@correo.cl | 1234 |

## Seguridad

- `POST /api/auth/login` entrega un **token de acceso JWT** (15 minutos) y un **token de renovación** (7 días).
- Las rutas privadas usan el encabezado `Authorization: Bearer <token>`. El gateway lo reenvía y cada microservicio valida el token y el rol.
- `POST /api/auth/refresh` entrega tokens nuevos y anula el anterior; `POST /api/auth/logout` cierra la sesión.
- Todos los microservicios comparten la clave del JWT (variable de entorno `JWT_SECRETO`).

En Swagger: ejecutar el login, copiar `tokenAcceso`, presionar **Authorize** y pegarlo.

## Imágenes

1. `POST /api/imagenes` (ms-imagenes) con la foto en el campo `archivo` → responde la `url`.
2. Usar esa `url` en el campo `imagen` de un producto, categoría o artículo.

ms-productos y ms-blog revisan que la imagen exista antes de guardar (400 si no existe).
Se aceptan JPG, PNG, WEBP, AVIF y GIF de hasta 5 MB; el tipo se revisa por el contenido del archivo.

## Si una base de datos se cae

- `bases-de-datos\detener-bases.bat productos` (o `./detener-bases.sh productos`) apaga solo esa base.
- ms-productos responde **503** con el mensaje "La base de datos de productos no está disponible".
- El resto sigue funcionando: login, contacto, blog, "Mis compras" y el carrito
  (que muestra los últimos precios guardados).
- Al volver a encender la base con `iniciar-bases`, ms-productos se recupera solo.

## Pruebas unitarias

Desde VS Code (Testing) o, con Maven instalado:

```bash
mvn test
```
