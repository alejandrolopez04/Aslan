# ASLAN – Robot de Estudio Inteligente

Proyecto académico de Análisis y Diseño de Sistemas II (UdeA, 2026-2).

| Capa | Tecnología | Carpeta |
|---|---|---|
| Front | React 19, TypeScript, Vite 8, Tailwind CSS 4 | `frontend/` |
| Back | Java 21, Spring Boot 3.5, Maven, Spring Data JPA, Flyway, JWT | `backend/` |
| Base de datos | PostgreSQL 16 | Embebida, Docker o instalada |

---

## 1. Requisitos

| Herramienta | Versión | Para qué |
|---|---|---|
| Git | Cualquiera reciente | Clonar el repo |
| JDK | **21** (por ejemplo, [Temurin 21](https://adoptium.net/)) | Backend |
| Node.js | **22** | Frontend |
| pnpm | **10** (`npm install -g pnpm`) | Frontend |
| IntelliJ IDEA | Recomendado | Ejecutar el backend y ver la base de datos |

No necesitas Docker ni PostgreSQL instalado (ver la opción A del paso 3).

> **Ojo con `JAVA_HOME`:** debe apuntar al JDK 21. Si apunta a otra versión, Maven falla con `release version 21 not supported`.

---

## 2. Clonar el repositorio

```bash
git clone https://github.com/alejandrolopez04/Aslan.git
cd Aslan
```

---

## 3. Backend y base de datos

Elige **una** de estas tres opciones.

### Opción A – PostgreSQL embebido (recomendada, sin instalar nada)

El proyecto trae un PostgreSQL 16 embebido que arranca junto con el backend. Maven descarga los binarios la primera vez.

**Desde IntelliJ**
1. Abre la carpeta `backend/` como proyecto Maven.
2. En **File → Project Structure → SDK**, selecciona el **JDK 21**.
3. Ejecuta la clase `AslanLocalApplication` (está en `src/test/java/co/edu/udea/aslan/`) con el botón **Run**.
   - **No** ejecutes `AslanApplication`, porque esa busca un PostgreSQL ya instalado.

**Desde la terminal**

```bash
cd backend
./mvnw spring-boot:test-run
```

En Windows con CMD o PowerShell, usa `mvnw.cmd spring-boot:test-run`.

- Flyway crea las tablas automáticamente (migraciones `V1` a `V6`).
- Los datos se guardan en `~/.aslan/postgres` (en Windows, `C:\Users\<tu-usuario>\.aslan\postgres`) y se conservan entre ejecuciones.
- Para empezar con la base vacía, detén el backend y borra esa carpeta.
- Usa el puerto **5432**. Si ya tienes otro PostgreSQL en ese puerto, detenlo o usa la opción C.

### Opción B – Docker

Levanta la base de datos y el backend en contenedores:

```bash
docker compose up --build
```

Si solo quieres la base en Docker y correr el backend desde IntelliJ:

```bash
docker compose up postgres
```

Luego ejecuta `AslanApplication` con esta variable de entorno, porque el contenedor expone Postgres en el puerto **5433**:

```
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/aslan
```

### Opción C – PostgreSQL instalado en tu equipo

1. Crea la base de datos y el usuario:
   ```sql
   CREATE USER aslan WITH PASSWORD 'aslan';
   CREATE DATABASE aslan OWNER aslan;
   ```
2. Ejecuta `AslanApplication`. Por defecto se conecta a `localhost:5432/aslan` con usuario y contraseña `aslan`.

### Verificar que el backend funciona

Abre <http://localhost:8080/api/salud>. Debe responder:

```json
{ "estado": "UP", "baseDatos": "UP" }
```

### Variables de entorno del backend

Todas tienen un valor por defecto para desarrollo local. Solo hace falta definirlas en Render o si cambias algo.

| Variable | Valor por defecto | Descripción |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/aslan` | URL JDBC de la base de datos |
| `SPRING_DATASOURCE_USERNAME` | `aslan` | Usuario de la base de datos |
| `SPRING_DATASOURCE_PASSWORD` | `aslan` | Contraseña de la base de datos |
| `ASLAN_CORS_ORIGENES` | `http://localhost:8443,http://localhost:5173` | Orígenes permitidos para el front, separados por coma |
| `ASLAN_JWT_SECRETO` | Un valor solo para desarrollo | Secreto para firmar el JWT (**obligatorio en Render**) |
| `PORT` | `8080` | Puerto del backend |

---

## 4. Ver la base de datos en IntelliJ

Con el backend corriendo, abre el panel **Database** y haz clic en **+ → Data Source → PostgreSQL**:

| Campo | Opción A (embebido) | Opción B (Docker) | Opción C (instalado) |
|---|---|---|---|
| Host | `localhost` | `localhost` | `localhost` |
| Puerto | `5432` | `5433` | `5432` |
| Base de datos | `postgres` | `aslan` | `aslan` |
| Usuario | `postgres` | `aslan` | `aslan` |
| Contraseña | *(vacía)* | `aslan` | `aslan` |

Las tablas están en el esquema `public`. Con la opción A, la base solo está disponible mientras el backend está corriendo.

> Si aparece `Connection to localhost:5432 refused`, el backend (o tu PostgreSQL) no está corriendo.

---

## 5. Frontend

### 5.1 Crear el archivo de configuración de Figma (solo la primera vez)

`vite.config.ts` necesita el archivo `frontend/.figma/make/site.json`, que no está en el repositorio. Créalo con este contenido:

```json
{
  "title": "Aslan: robot de estudio",
  "description": "This AI-driven study application personalizes learning by analyzing user habits, optimizing study sessions, and providing tailored recommendations for improved productivity.",
  "robots": {
    "index": false
  },
  "accessibility": {
    "addBypassLinks": false,
    "ignoreReducedMotion": false
  }
}
```

Sin este archivo, `pnpm dev` y `pnpm build` fallan con `Cannot find module './.figma/make/site.json'`.

### 5.2 Instalar y ejecutar

```bash
cd frontend
pnpm install
pnpm dev
```

Abre <http://localhost:8443>.

- Por defecto, el front llama al backend en `http://localhost:8080`. Para usar otro, crea `frontend/.env.local` con:
  ```
  VITE_API_URL=https://tu-backend.onrender.com
  ```
- No hay usuarios de ejemplo: crea tu cuenta desde la pantalla de registro. La contraseña debe tener mínimo 8 caracteres, con al menos una letra y un número.
- Todos los datos de las historias del v1 y del v2 se guardan en el backend. Las pantallas del Release v3 (monitoreo con IA, resúmenes, etc.) siguen con datos simulados.

---

## 6. Pruebas

```bash
cd backend
./mvnw test
```

- Las pruebas unitarias (JUnit 5 + Mockito) y las de arquitectura (ArchUnit) corren sin dependencias externas.
- Las pruebas de integración usan **Testcontainers** y necesitan Docker. Si Docker no está disponible, se saltan automáticamente.

Para revisar los tipos del front:

```bash
cd frontend
pnpm exec tsc --noEmit -p .
```

---

## 7. Cómo trabajamos

- Backend por módulos (`usuarios`, `materias`, `sesiones`, `planificador`, `tablero`, `ia`, `shared`), cada uno con los paquetes `dominio`, `aplicacion`, `infraestructura` y `api`. Un módulo no importa el `dominio` ni la `infraestructura` de otro (lo verifica `ReglasArquitecturaTest`).
- Nombres del dominio y endpoints en español y en plural: `/api/materias/{id}/temas`. Los errores se devuelven como `{ "codigo": "...", "mensaje": "..." }`.
- Una rama y un PR por historia: `feat/HU17-gestionar-temas`.
- Por cada HU: migración Flyway, dominio con pruebas, servicio con pruebas, endpoint y conexión con el front.
- El esquema de la base de datos solo se cambia con migraciones Flyway (`V9__...sql`, …).
- Antes de cerrar una HU, verifica sus escenarios Gherkin uno por uno.

---

## 8. Release v2 – Historias conectadas con el backend

Las 13 HU de prioridad 1 y 2 tienen backend y su gateway del front ya llama al API. El front ya no guarda datos de las HU en el navegador (`services/localStore.ts` se eliminó).

| HU | Historia | Endpoints | Reglas clave | Gateway del front |
|---|---|---|---|---|
| **HU04** | Gestionar perfil | `GET /api/perfil`, `PUT /api/perfil` | Cambiar correo o contraseña exige la contraseña actual (`CONTRASENA_ACTUAL_INCORRECTA`, 400). Correo único (`CORREO_NO_DISPONIBLE`, 409). Aplica `PoliticaContrasenaSegura`. | `authGateway.updateProfile` |
| **HU08** | Registrar pausa | `POST /api/sesiones/{id}/pausas` | Solo con un Pomodoro activo. Motivo predefinido, texto libre (`PERSONALIZADO`) o `SIN_MOTIVO` ("Sin motivo especificado"). | `studyGateway.saveInterruption` |
| **HU14** | Gestionar materias | `PUT /api/materias/{id}`, `PATCH /api/materias/{id}/archivar`, `PATCH /api/materias/{id}/reactivar` | Archivar oculta la materia pero conserva su historial. | `catalogGateway.updateSubject`, `setSubjectArchived` |
| **HU15** | Eliminar materias | `DELETE /api/materias/{id}?confirmado=true` | Sin `confirmado` y con temas pendientes responde 409 `ELIMINACION_REQUIERE_CONFIRMACION`. Borra sus temas y publica `EventoTemaEliminado` por cada uno. | `catalogGateway.deleteSubject` |
| **HU17** | Gestionar temas | `PUT /api/temas/{id}`, `PATCH /api/temas/{id}/estado` | Completar un tema publica `EventoTemaCompletado`. Vencido: pasó su fecha y no está completado. | `catalogGateway.updateTopic` |
| **HU18** | Eliminar temas | `DELETE /api/temas/{id}` | `EventoTemaEliminado` cancela los repasos pendientes y quita el tema del plan. | `catalogGateway.deleteTopic` |
| **HU19** | Progreso por materia | `GET /api/materias` | `progreso` (0 a 1), `temasVencidos`, `temasEnRiesgo`; por tema `vencido` y `enRiesgo` (vence en 7 días o menos). | El front usa estos valores (`subjectProgress`, `topicTiming`) |
| **HU22** | Generar plan | `GET`/`POST /api/planes/semana-actual` | Reparte hasta 6 temas por prioridad, avance y fecha límite en los días que no han pasado, a la hora productiva del estudiante (o la de cada día por defecto), sin cruces, e incluye hasta 4 repasos de la semana. El `GET` lo genera solo los lunes. Sin temas: 409 `SIN_TEMAS_PARA_PLANIFICAR`. | `plannerGateway.load`, `generate` |
| **HU23** | Gestionar plan | `PATCH /api/planes/semana-actual/sesiones/{id}` | `{ estado }` confirma (`PROGRAMADA`) o marca realizada; `{ fecha, hora }` reprograma. Un cruce responde 409 `CONFLICTO_HORARIO` con la otra sesión en `detalles`. | `plannerGateway.updateSession` |
| **HU24** | Eliminar plan | `DELETE /api/planes/semana-actual/sesiones/{id}`, `DELETE /api/planes/semana-actual` | Quitar una sesión sin afectar las demás, o vaciar el plan (no se vuelve a generar solo esa semana). | `plannerGateway.deleteSession`, `clear` |
| **HU27** | Programar repasos | `GET /api/repasos` | El primer repaso se crea al completar el tema por primera vez (evento). SM-2 detrás de `IAlgoritmoRepaso` (`AlgoritmoSM2`). | `reviewGateway.list` |
| **HU30** | Calificar repaso | `POST /api/repasos/{id}/calificacion`, `PATCH /api/repasos/{id}/sin-calificar` | Escala de 1 a 5; con 1 o 2 el siguiente intervalo vuelve a 1 día. Sin calificar mantiene el intervalo y queda `PENDIENTE_CALIFICAR`. | `reviewGateway.rate`, `leaveUnrated` |
| **HU32** | Tablero | `GET /api/tablero` | Concentración por sesión = 100 − 15 por pausa − 10 si no se completó. Tendencia semanal (por día) y mensual (4 semanas), materias críticas (menos de 35 % con 2 o más temas), planificado contra realizado y racha actual y máxima. | `analyticsGateway.getDashboard` |

Migraciones nuevas: `V7__pausas_sesion.sql`, `V8__repasos.sql` y `V9__planes_semanales.sql`.
