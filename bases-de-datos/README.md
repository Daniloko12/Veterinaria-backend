# Bases de datos: un servidor MySQL por microservicio

Cada microservicio tiene su base de datos en **su propio servidor MySQL** (su propio proceso y puerto).
Así, si un servidor se cae, solo falla su microservicio y el resto de la página sigue funcionando.

| Servidor | Puerto | Base de datos | Microservicio |
|---|---|---|---|
| mysql-usuarios | 3307 | usuarios_db | ms-usuarios |
| mysql-productos | 3308 | productos_db | ms-productos |
| mysql-ordenes | 3309 | ordenes_db | ms-ordenes |
| mysql-contacto | 3310 | contacto_db | ms-contacto |
| mysql-blog | 3311 | blog_db | ms-blog |
| mysql-imagenes | 3312 | imagenes_db | ms-imagenes |
| mysql-carrito | 3313 | carrito_db | ms-carrito |

Usuario `root` sin contraseña. Las bases y sus tablas las crea cada microservicio al arrancar (Flyway).

## Windows (Laragon)

- **Encender:** doble clic en `iniciar-bases.bat`. Usa el MySQL que trae Laragon (no hay que encender
  el MySQL de Laragon). Cada servidor queda en una ventana minimizada llamada "BD ...".
  La primera vez crea los servidores (1 a 2 minutos); sus datos quedan en la carpeta `datos`.
- **Apagar todos:** `detener-bases.bat`
- **Apagar solo uno** (para mostrar que el resto sigue funcionando): `detener-bases.bat productos`

Si Laragon no está en `C:\laragon`, indicar la carpeta `bin` de MySQL antes de ejecutarlo:

```bat
set LARAGON_MYSQL_BIN=D:\laragon\bin\mysql\mysql-8.0.30-winx64\bin
iniciar-bases.bat
```

## Linux (Podman o Docker)

```bash
./iniciar-bases.sh            # crea o enciende los 7 contenedores
./detener-bases.sh            # apaga todos
./detener-bases.sh productos  # apaga solo el de productos
```

También se puede usar `docker compose up -d` con el archivo `docker-compose.yml`.

## Ver las tablas y el historial de Flyway

En DBeaver: nueva conexión MySQL a `localhost`, puerto del servidor (por ejemplo 3308), usuario `root`
sin contraseña. En la base `productos_db` aparecen `categorias`, `productos` y `flyway_schema_history`.

## Volver a empezar desde cero

Apagar las bases y borrar la carpeta `datos` (Windows) o los volúmenes `mysql-*-datos` (Linux).
Al encenderlas otra vez y reiniciar los microservicios, Flyway vuelve a crear todo.
