# ESFOCAR App — Gestión Académica y Comunicados

Aplicación móvil Android desarrollada para la Escuela de Formación de Carabineros (ESFOCAR) en el marco de la asignatura **DSY1105 — Desarrollo de Aplicaciones Móviles (Duoc UC)**.

---

## 1. Arquitectura y Tecnologías

- **Lenguaje:** Kotlin + Jetpack Compose (Material Design 3)
- **Persistencia local:** Room SQLite (`personas.db`) con enfoque *Offline-first*
- **Sesión:** `SharedPreferences` mediante `SessionManager`
- **Consumo de APIs:** Retrofit 2 + Gson + Corrutinas
- **Backend propio:** Microservicio REST en **Spring Boot 3.5** (Java 21 + Spring Data JPA + H2)
- **Pruebas:** JUnit 4 (unitarias locales con Fake DAO y pruebas de lógica del asistente) y AndroidJUnit4 (instrumentadas con SQLite real)
- **Alertas y Notificaciones:** Notificaciones locales (Android Channel) y persistencia en Room para avisos compartidos entre Docentes y Alumnos.
- **Asistente IA:** Módulo conversacional adaptado al contexto académico y de servicio de ESFOCAR.

---

## 2. Módulos Implementados

### Persistencia Local (Room SQLite)
- **Entidades:** `Usuario`, `DocumentoItem`, `Persona`, `AlertaItem`, `RetroalimentacionItem`, `MateriaItem`, `MaterialEstudioItem`
- **DAOs:** `UsuarioDao`, `DocumentoDao`, `PersonaDAO`, `AlertaDao`, `RetroalimentacionDao`, `MateriaDao`, `MaterialEstudioDao`
- **Funciones:** Registro e inicio de sesión por email o RUT, edición de perfil con foto local, carga y visualización nativa de rúbricas (PDF/Word), gestión de materias y material de estudio exclusiva para docentes, sistema de alertas cruzadas (al subir documentos, material o publicar retroalimentación de pruebas) y panel de administración exclusivo para docentes.

### Asistente IA ESFOCAR
- **Lógica:** `AsistenteIALogic.kt` y pantalla `AsistenteIAScreen.kt`.
- **Chat libre:** Tiene acceso a todas las materias, todo el material de estudio, documentos, alertas, retroalimentaciones, feriados y comunicados Spring Boot.
- **Formularios de Estudio:** Genera cuestionarios con preguntas de alternativas (A, B, C, D) sobre los ramos y su material, con calificación automática en escala 1.0 a 7.0.

### Consumo de API Externa
- **Servicio:** `FeriadosApiService` (`https://date.nager.at/api/v3/PublicHolidays/{anio}/CL`)
- **Pantalla:** `FeriadosScreen.kt`
- Muestra el calendario oficial de feriados nacionales de Chile con manejo de estados de carga, error y actualización manual.

### Microservicio Spring Boot (`backend/`)
- **Ubicación:** carpeta `backend/` en la raíz del repositorio.
- **Endpoints REST (`/api/comunicados`):**
  - `GET /api/comunicados` — Lista los comunicados institucionales.
  - `POST /api/comunicados` — Publica un nuevo comunicado (disponible para rol Docente).
  - `DELETE /api/comunicados/{id}` — Elimina un comunicado por ID.
- **Pantalla Android:** `ComunicadosScreen.kt` conectada mediante `BackendClient` al servicio desplegado en Render (`https://esfocar-api-cp86.onrender.com/`).
  - Permite cambiar la URL base desde la app en caso de pruebas locales (`http://10.0.2.2:8080/`).

---

## 3. Cómo ejecutar el proyecto

### A. Levantar el microservicio Spring Boot (Local o Render + Neon)
#### En local (usa H2 en memoria automáticamente):
```powershell
cd backend
.\gradlew.bat bootRun
```
El servicio queda escuchando en `http://localhost:8080/api/comunicados`.

#### En la nube con Neon (PostgreSQL) + Render:
1. En **Neon**, crea un proyecto PostgreSQL y copia el host, base de datos, usuario y contraseña.
2. En **Render**, crea un **Web Service** conectado al repositorio:
   - **Root Directory:** `backend`
   - **Runtime:** `Docker` (usa `backend/Dockerfile`)
   - **Environment Variables:**
     - `SPRING_DATASOURCE_URL` = `jdbc:postgresql://TU_HOST_NEON/neondb?sslmode=require`
     - `SPRING_DATASOURCE_USERNAME` = tu usuario de Neon
     - `SPRING_DATASOURCE_PASSWORD` = tu contraseña de Neon
3. Copia la URL generada por Render (ej. `https://esfocar-api.onrender.com/`) y úsala en la app Android (botón de configuración en **Comunicados** o en `BackendClient.DEFAULT_BASE_URL`).

### B. Ejecutar la aplicación Android
1. Abrir la carpeta raíz en **Android Studio**.
2. Esperar la sincronización de Gradle (**Sync Project with Gradle Files**).
3. Seleccionar un emulador o teléfono físico con Android 13 (API 33) o superior y presionar **Run**.

---

## 4. Pruebas Automatizadas

### Pruebas unitarias locales (sin emulador)
Ubicación: `app/src/test/java/com/fabiancg/persistenciaroomsqlite/`
- `ValidadorUsuarioTest.kt`: validación de RUT, correo, contraseña y nombre.
- `UsuarioRepositoryTest.kt`: pruebas de registro, login, búsqueda, eliminación y filtro por rol usando `FakeUsuarioDao.kt`.

Ejecución:
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

### Pruebas instrumentadas (SQLite real en emulador/dispositivo)
Ubicación: `app/src/androidTest/java/com/fabiancg/persistenciaroomsqlite/`
- `UsuarioDaoInstrumentedTest.kt`: 14 pruebas sobre `AppDatabase` usando `Room.inMemoryDatabaseBuilder`.

Ejecución:
```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

---

## 5. Generación de APK Firmado (Release)

El proyecto cuenta con configuración `signingConfigs` en `app/build.gradle.kts` asociada al keystore `app/esfocar-release.jks`.

Para generar el APK firmado:
```powershell
.\gradlew.bat :app:assembleRelease
```
El archivo generado queda en:
`app/build/outputs/apk/release/app-release.apk`
