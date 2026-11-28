# Controles de seguridad implementados – DulceEspera 0.2.0

| ID | Control (ISO/IEC 27002:2022) | Implementación | Archivo(s) |
|----|------------------------------|----------------|------------|
| CI-01 | 5.17, 8.5, 8.24 – Información de autenticación | Contraseñas con PBKDF2-HMAC-SHA256, sal de 16 bytes y 120 000 iteraciones; comparación en tiempo constante | `security/PasswordHasher.kt` |
| CI-02 | 5.17 – Política de contraseñas | Mínimo 8 caracteres, letras y números, sin espacios ni el usuario del correo | `security/PasswordPolicy.kt` |
| CI-03 | 8.5 – Autenticación segura | Bloqueo de 5 min tras 5 intentos fallidos; mensaje genérico que no revela si la cuenta existe | `security/PoliticaBloqueo.kt`, `data/repository/AuthRepository.kt` |
| CI-04 | 5.15, 5.18, 8.2, 8.3 – Control de acceso por rol | Roles ADMINISTRADOR y REGISTRADOR; matriz de permisos; verificación en cada ruta y en el repositorio | `security/ControlAcceso.kt`, `ui/navigation/NavGraph.kt` |
| CI-05 | 8.5, 7.7 – Sesión y bloqueo por inactividad | Sesión en memoria; cierre automático tras 10 min (2 min en depuración) | `security/GestorSesion.kt`, `MainActivity.kt` |
| CI-06 | 8.24 – Cifrado en reposo | Base Room cifrada con SQLCipher (AES-256); frase aleatoria envuelta con clave AES-GCM del Android Keystore | `security/GestorClaveBaseDatos.kt`, `data/local/database/AppDatabase.kt` |
| CI-07 | 8.13, 5.34 – Respaldo | Sin copia automática a la nube ni transferencia entre equipos de la base y la clave | `AndroidManifest.xml`, `res/xml/*.xml` |
| CI-08 | 8.15, 5.28, 8.11 – Registro de eventos | Bitácora de auditoría de inicios de sesión, bloqueos, accesos denegados y registros; detalles saneados sin DNI, teléfonos ni correos | `data/repository/AuditoriaRepository.kt`, `security/Sanitizador.kt`, `ui/screens/seguridad/AuditoriaScreen.kt` |
| CI-09 | 5.33, 8.26 – Integridad de registros | Un DNI duplicado ya no sobrescribe la ficha existente (ABORT en lugar de REPLACE); autoría y fecha de registro | `data/local/dao/GestanteDao.kt`, `data/repository/GestanteRepository.kt` |
| CI-10 | 8.32, 8.13 – Gestión de cambios en la base | Migración explícita v1→v2 y esquema exportado, en lugar de borrar los datos al cambiar de versión | `AppDatabase.kt`, `app/build.gradle.kts` |
| CI-11 | 7.7, 8.12 – Protección de pantalla | `FLAG_SECURE` en release: sin capturas ni vista previa en "recientes" | `MainActivity.kt` |
| CI-12 | 8.31, 8.33, 8.11 – Separación de entornos y datos de prueba | Datos sintéticos y cuentas demo solo en depuración; release sin datos precargados, con R8 y sin logs | `app/build.gradle.kts`, `data/SemillaDatosDemo.kt`, `proguard-rules.pro` |
| CI-13 | 8.2, 8.20 – Mínimo privilegio | Se retiraron INTERNET y ACCESS_NETWORK_STATE; tráfico en texto plano deshabilitado | `AndroidManifest.xml` |
| CI-14 | 5.21, 8.8 – Cadena de suministro | Se retiraron dependencias sin uso (Retrofit, OkHttp logging, WorkManager); Dependabot semanal | `app/build.gradle.kts`, `.github/dependabot.yml` |
| CI-15 | 8.25, 8.29 – Desarrollo y pruebas de seguridad | 26 pruebas unitarias de seguridad y CI en GitHub Actions | `app/src/test/...`, `.github/workflows/android-ci.yml` |
| CI-16 | 5.16, 5.18 – Alta de cuentas | Solo el administrador crea cuentas; configuración inicial únicamente si no existe ninguna; la recuperación no revela si una cuenta existe | `RegistroUsuarioScreen.kt`, `RecuperarContrasenaScreen.kt` |

## Cuentas de demostración (solo compilación *debug*)

| Rol | Correo | Contraseña |
|-----|--------|-----------|
| Administrador | admin@dulceespera.com | Segura2026 |
| Personal asistencial | obstetra@dulceespera.com | Control2026 |

Los datos de gestantes precargados son **sintéticos** (DNI, nombres y teléfonos ficticios).

## Nota sobre la actualización desde 0.1.0

La base de la versión 0.1.0 no estaba cifrada y solo contenía datos de demostración.
Al instalar 0.2.0 encima, esa base se elimina y se crea una nueva cifrada.
