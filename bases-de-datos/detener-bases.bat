@echo off
rem =====================================================================
rem  Apaga los servidores MySQL de los microservicios.
rem    detener-bases.bat            -> apaga todos
rem    detener-bases.bat productos  -> apaga solo el de productos
rem                                    (sirve para mostrar que el resto sigue funcionando)
rem =====================================================================
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

set "MYSQL_BIN="
if defined LARAGON_MYSQL_BIN set "MYSQL_BIN=%LARAGON_MYSQL_BIN%"
if not defined MYSQL_BIN (
  for %%L in (C D E F) do if exist "%%L:\laragon\bin\mysql\" (
    for /d %%D in ("%%L:\laragon\bin\mysql\*") do (
      if exist "%%~fD\bin\mysqladmin.exe" set "MYSQL_BIN=%%~fD\bin"
    )
  )
)
if not defined MYSQL_BIN (
  echo [ERROR] No encontre el MySQL de Laragon.
  pause
  exit /b 1
)
set "MYSQLADMIN=%MYSQL_BIN%\mysqladmin.exe"
if not exist "%MYSQLADMIN%" set "MYSQLADMIN=%MYSQL_BIN%\mariadb-admin.exe"

call :detener usuarios 3307 "%~1"
call :detener productos 3308 "%~1"
call :detener ordenes 3309 "%~1"
call :detener contacto 3310 "%~1"
call :detener blog 3311 "%~1"
call :detener imagenes 3312 "%~1"
call :detener carrito 3313 "%~1"
echo.
pause
exit /b 0

:detener
if not "%~3"=="" if /i not "%~3"=="%~1" exit /b 0
"%MYSQLADMIN%" --no-defaults -h 127.0.0.1 -P %~2 -u root shutdown >nul 2>&1
if errorlevel 1 (
  echo  mysql-%~1 ^(puerto %~2^): ya estaba apagado
) else (
  echo  mysql-%~1 ^(puerto %~2^): apagado
)
exit /b 0
