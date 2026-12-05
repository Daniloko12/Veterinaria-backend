@echo off
rem =====================================================================
rem  Veterinaria San Marcos - Enciende UN SERVIDOR MySQL POR MICROSERVICIO
rem
rem  Usa el MySQL que ya trae Laragon (no hay que instalar nada).
rem  Cada servidor:
rem    - escucha en su propio puerto (3307 a 3313),
rem    - guarda sus datos en su propia carpeta (bases-de-datos\datos\...),
rem    - queda abierto en su propia ventana minimizada.
rem  Si un servidor se apaga, solo falla su microservicio: el resto sigue.
rem
rem  Uso: doble clic en este archivo (la primera vez tarda 1 a 2 minutos).
rem  Para apagarlos: detener-bases.bat   (o "detener-bases.bat productos")
rem =====================================================================
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"
title Bases de datos - Veterinaria San Marcos

call :buscar_mysql
if not defined MYSQLD (
  echo.
  echo  [ERROR] No encontre el MySQL de Laragon.
  echo  Revisa que Laragon este instalado en C:\laragon o indica la carpeta "bin" de MySQL:
  echo     set LARAGON_MYSQL_BIN=C:\laragon\bin\mysql\mysql-8.0.30-winx64\bin
  echo     iniciar-bases.bat
  echo.
  pause
  exit /b 1
)

set "ES_MARIADB=0"
"%MYSQLD%" --version 2>nul | findstr /i "mariadb" >nul && set "ES_MARIADB=1"

echo.
echo  MySQL encontrado: %MYSQLD%
echo.
echo  Servidor              Puerto   Base de datos
echo  --------------------  -------  -------------
if not exist "datos" mkdir "datos"
if not exist "logs" mkdir "logs"

call :iniciar usuarios 3307
call :iniciar productos 3308
call :iniciar ordenes 3309
call :iniciar contacto 3310
call :iniciar blog 3311
call :iniciar imagenes 3312
call :iniciar carrito 3313

echo.
echo  Listo. Ya puedes iniciar eureka-server, los microservicios y el api-gateway.
echo  (Cada servidor quedo en una ventana minimizada llamada "BD ...")
echo.
pause
exit /b 0


rem ---------------------------------------------------------------------
rem  :iniciar NOMBRE PUERTO  -> crea (la primera vez) y enciende un servidor
rem ---------------------------------------------------------------------
:iniciar
set "NOMBRE=%~1"
set "PUERTO=%~2"
set "DIR=%~dp0datos\%NOMBRE%"

"%MYSQLADMIN%" --no-defaults -h 127.0.0.1 -P %PUERTO% -u root ping >nul 2>&1
if not errorlevel 1 (
  echo  mysql-%NOMBRE%            %PUERTO%     %NOMBRE%_db   ^(ya estaba encendido^)
  exit /b 0
)

if not exist "%DIR%\mysql" (
  echo  Creando el servidor mysql-%NOMBRE% por primera vez...
  if "%ES_MARIADB%"=="1" (
    "%MYSQL_BIN%\mysql_install_db.exe" --datadir="%DIR%" > "%~dp0logs\%NOMBRE%-creacion.log" 2>&1
  ) else (
    "%MYSQLD%" --no-defaults --initialize-insecure --datadir="%DIR%" --console > "%~dp0logs\%NOMBRE%-creacion.log" 2>&1
  )
  if not exist "%DIR%\mysql" (
    echo  [ERROR] No se pudo crear mysql-%NOMBRE%. Revisa logs\%NOMBRE%-creacion.log
    exit /b 1
  )
)

start "BD %NOMBRE% (puerto %PUERTO%)" /min "%MYSQLD%" --no-defaults --datadir="%DIR%" --port=%PUERTO% --bind-address=127.0.0.1 --loose-mysqlx=OFF --loose-skip-log-bin --loose-performance-schema=OFF --innodb-buffer-pool-size=32M --max-allowed-packet=32M --character-set-server=utf8mb4 --collation-server=utf8mb4_unicode_ci --console

rem Espera hasta 60 segundos a que el servidor responda
for /l %%i in (1,1,60) do (
  "%MYSQLADMIN%" --no-defaults -h 127.0.0.1 -P %PUERTO% -u root ping >nul 2>&1
  if not errorlevel 1 (
    echo  mysql-%NOMBRE%            %PUERTO%     %NOMBRE%_db   encendido
    exit /b 0
  )
  timeout /t 1 /nobreak >nul
)
echo  [ERROR] mysql-%NOMBRE% no respondio en el puerto %PUERTO%. Revisa su ventana "BD %NOMBRE%".
exit /b 1


rem ---------------------------------------------------------------------
rem  :buscar_mysql -> deja en MYSQLD y MYSQLADMIN la ruta de los programas
rem ---------------------------------------------------------------------
:buscar_mysql
set "MYSQL_BIN="
if defined LARAGON_MYSQL_BIN set "MYSQL_BIN=%LARAGON_MYSQL_BIN%"
if not defined MYSQL_BIN (
  for %%L in (C D E F) do if exist "%%L:\laragon\bin\mysql\" (
    for /d %%D in ("%%L:\laragon\bin\mysql\*") do (
      if exist "%%~fD\bin\mysqld.exe" set "MYSQL_BIN=%%~fD\bin"
    )
  )
)
if not defined MYSQL_BIN (
  for /f "delims=" %%P in ('where mysqld.exe 2^>nul') do if not defined MYSQL_BIN set "MYSQL_BIN=%%~dpP"
  if defined MYSQL_BIN set "MYSQL_BIN=!MYSQL_BIN:~0,-1!"
)
if not defined MYSQL_BIN exit /b 0
set "MYSQLD=%MYSQL_BIN%\mysqld.exe"
set "MYSQLADMIN=%MYSQL_BIN%\mysqladmin.exe"
if not exist "%MYSQLADMIN%" if exist "%MYSQL_BIN%\mariadb-admin.exe" set "MYSQLADMIN=%MYSQL_BIN%\mariadb-admin.exe"
exit /b 0
