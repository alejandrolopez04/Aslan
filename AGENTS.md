# AGENTS.md – Guía para asistentes de IA

Contexto y reglas para que una IA trabaje en **ASLAN – Robot de Estudio Inteligente**, proyecto académico de Análisis y Diseño de Sistemas II (UdeA, 2026-2). El código debe reflejar el documento de diseño del curso (secciones 4 y 5: arquitectura, diagrama de clases y patrones). Si un cambio contradice estas reglas, pregunta antes de hacerlo.

Para instalar y ejecutar el proyecto, ver `README.md`.

---

## 1. Qué es ASLAN

Asistente de estudio para universitarios: organiza materias y temas, guía sesiones Pomodoro, programa repasos espaciados (SM-2), genera un plan semanal y muestra un tablero de rendimiento. En el v1 la "IA" es `ModeloPorReglas` (reglas fijas detrás de `IModeloPredictivo`); el modelo real se conectará después sin cambiar los servicios.

## 2. Stack

| Capa | Tecnología | Despliegue |
|---|---|---|
| Front | React 19, TypeScript 5.7, Vite 8, Tailwind CSS 4, pnpm, Node 22 | Vercel |
| Back | Java 21, Spring Boot 3.5, Maven, Spring Data JPA, Flyway, jjwt, `spring-security-crypto` (BCrypt) | Render (Docker) |
| Base de datos | PostgreSQL 16 | Neon o Supabase; en local, embebida o Docker |

**No hay** Spring Security completo, Redis ni servicio de IA externo. No los agregues sin que se pida.

## 3. Estructura del repositorio

```
├── backend/
│   ├── pom.xml, Dockerfile, mvnw
│   └── src/
│       ├── main/java/co/edu/udea/aslan/
│       │   ├── shared/        # errores, autenticación por token, eventos, IRepositorio, salud
│       │   ├── usuarios/      # HU01–HU04
│       │   ├── materias/      # HU13–HU19
│       │   ├── sesiones/      # HU05–HU09
│       │   ├── planificador/  # HU22–HU25 (aún no existe)
│       │   └── ia/            # IModeloPredictivo + ModeloPorReglas
│       ├── main/resources/db/migration/   # V1__usuarios.sql … V6__modelo_por_reglas.sql
│       └── test/java/…        # mismas carpetas + AslanLocalApplication (Postgres embebido)
├── frontend/
│   └── src/
│       ├── App.tsx            # toda la interfaz (pantallas y componentes)
│       ├── services/          # gateways: única capa que habla con el API
│       └── components/        # Toast
├── docker-compose.yml         # Postgres en el puerto 5433 + backend
└── README.md
```

## 4. Arquitectura del backend

Cada módulo tiene cuatro paquetes:

| Paquete | Contenido | Reglas |
|---|---|---|
| `dominio/` | Entidades, reglas de negocio, excepciones, interfaces de repositorio | **Sin Spring, JPA ni jjwt.** Java puro. |
| `aplicacion/` | Servicios de caso de uso (`ServicioMaterias`, `ServicioSesionEstudio`…). Son el Controlador GRASP. | Dependen de interfaces, no de clases concretas. |
| `infraestructura/` | Entidades JPA (`*Entidad`), `*JpaRepositorio` de Spring Data, adaptadores (`Repositorio*Jpa`, `HasherBCrypt`, `ServicioTokensJwt`) | Convierte entre entidad JPA y objeto de dominio. |
| `api/` | `@RestController` delgados y DTOs (`Solicitud*Dto`, `Respuesta*Dto`) | Solo validan la entrada y delegan al servicio. Sin lógica de negocio. |

### Reglas de diseño (obligatorias)

1. **Sin acoplamiento entre módulos.** Un módulo nunca importa el `dominio/` o la `infraestructura/` de otro. Se comunican con interfaces públicas en `aplicacion/` (ej. `materias.aplicacion.IConsultaTemas`, usada por `sesiones`) o con eventos (`IPublicadorEventos`, implementado con `ApplicationEventPublisher`). `shared/ReglasArquitecturaTest` (ArchUnit) lo verifica junto con la ausencia de ciclos y la pureza del dominio: si falla, el diseño está mal, no la prueba.
2. **Experto en información.** El cálculo va en la entidad que tiene los datos: `Materia.calcularProgreso()`, `Tema.estaVencido(hoy)`, `Cuenta.estaBloqueada(ahora)`. Nada de entidades con solo getters y setters.
3. **Creador.** `SesionEstudio` crea sus `CicloPomodoro`. Con HU08 también debe crear sus `Pausa` (la clase aún no existe).
4. **Factory Method.** `CicloPomodoro` es abstracta; `CicloTrabajo.siguiente(cfg)` y `CicloDescanso.siguiente(cfg)` deciden el siguiente ciclo (descanso largo cada `ciclosParaDescansoLargo`). **Nunca** preguntes el tipo con `if` o `instanceof`.
5. **Observer.** Al finalizar una sesión, `ServicioSesionEstudio` notifica a los `IObservadorSesion` (`ActualizadorRacha`, `PublicadorSesionFinalizada`). Una reacción nueva es un observador nuevo, sin tocar el servicio.
6. **Adapter / Strategy.** Las dependencias técnicas van detrás de interfaces del dominio: `IServicioHash` → `HasherBCrypt`, `IServicioTokens` → `ServicioTokensJwt`, `IPoliticaContrasena` → `PoliticaContrasenaSegura`, `IModeloPredictivo` → `ModeloPorReglas`.
7. **Repositorios (ISP + DIP).** `shared/dominio/IRepositorio<T>` (`guardar`, `buscarPorId`, `listar`, `eliminar`). Cada módulo lo extiende solo si necesita más (`ICuentaRepositorio` agrega `buscarPorCorreo` y `existeCorreo`).
8. **Inyección por constructor** siempre. Nada de `@Autowired` en campos.
9. **Tiempo inyectable.** Los métodos que dependen de la fecha reciben `ahora`/`hoy`; los servicios usan el bean `Clock` (`ConfiguracionReloj`). No llames `LocalDate.now()` sin reloj.
10. **Clases pequeñas.** Si una clase pasa de unas 200 líneas o de 10 métodos públicos, divídela.
11. **Sin código muerto.** No dejes código comentado, duplicado ni métodos para HU futuras (Lava Flow).

### Errores

- Las reglas de negocio lanzan subclases de `shared.dominio.ExcepcionNegocio(codigo, TipoError, mensaje)`. Ejemplo: `MateriaDuplicadaException` → `MATERIA_DUPLICADA`, `CONFLICTO`.
- `TipoError` se traduce a HTTP en `shared.api.ManejadorErrores`: `DATOS_INVALIDOS` → 400, `NO_AUTORIZADO` → 401, `NO_ENCONTRADO` → 404, `CONFLICTO` → 409, `BLOQUEADO` → 423.
- Respuesta: `{ "codigo": "...", "mensaje": "...", "detalles": { … } }` (`detalles` es opcional). **Los mensajes van en español y son los de los escenarios Gherkin.**
- No pongas `try/catch` en los controladores.

### Autenticación

- `POST /api/auth/registro`, `/login` y `/logout` (`AutenticacionController` → `ServicioAutenticacion`).
- El login devuelve `{ token, expiracion }`: un **JWT HMAC de 2 horas** cuyo `jti` es el id de una `SesionAutenticacion` guardada en BD (tabla `sesiones_autenticacion`); cerrar sesión la invalida.
- Bloqueo de **15 minutos tras 5 intentos fallidos** seguidos (`Cuenta`).
- `shared.api.InterceptorAutenticacion` protege todo `/api/**` excepto salud, registro, login y logout. En los controladores, recibe al usuario con `@EstudianteActual UUID estudianteId`.
- Contraseñas: BCrypt; política de mínimo 8 caracteres, con letra y número.

### Base de datos

- El esquema **solo** cambia con migraciones Flyway nuevas: `V7__descripcion.sql`, `V8__…`. **Nunca edites una migración que ya existe.**
- Ids `UUID`, fechas con zona en `TIMESTAMPTZ`.
- `application.yml` tiene `ddl-auto: update` (deuda técnica 7.2-F); el objetivo es `validate`. No dependas de que Hibernate cree tablas.

## 5. Arquitectura del frontend

- Generado con Figma Make. **Respeta su stack y estilo**: todo está en `src/App.tsx` (componentes de función, `useState`/`useEffect`), estilos en `src/index.css` con clases propias, Tailwind 4 sin archivo de configuración. Componentes con `export default`.
- **Gateways (`src/services/*.ts`):** cada área define una interfaz (`AuthGateway`, `CatalogGateway`, `StudyGateway`, `PlannerGateway`, `ReviewGateway`, `AnalyticsGateway`, `NotificationGateway`) y una implementación. `App.tsx` solo usa las interfaces. **Toda llamada al API va en un gateway**, nunca en un componente.
- `services/http.ts`: `getJson`, `postJson`, `putJson`, `patchJson`, `unwrap` (lanza `ApiFailure` con `{codigo, mensaje}`), el token en memoria (`setAuthToken`) y el manejador de 401. URL base: `VITE_API_URL` (por defecto `http://localhost:8080`).
- **El front está en inglés y el API en español.** Los gateways traducen: `Subject`/`materia`, `Topic`/`tema`, `"En progreso"`/`EN_PROGRESO`, etc. No cambies los nombres del front para que coincidan con el API.
- **Persistencia temporal:** las HU que aún no tienen endpoint guardan sus datos en el navegador mediante `services/localStore.ts` (`readOwned`/`writeOwned`, claves separadas por usuario con `setStorageOwner`). Al conectar una HU con el backend, borra su capa local en el gateway (ver la sección 8).
- Cuidado con los apóstrofes en strings de JSX (usa comillas dobles) y con cerrar bien las etiquetas: un error ahí rompe el build.
- `vite.config.ts` importa `frontend/.figma/make/site.json`, que no está versionado; si no existe, el front no compila (ver `README.md`).

## 6. Convenciones

- **Idioma:** nombres del dominio en español y como en el diagrama de clases (`ServicioSesionEstudio`, `iniciarSesion()`, `RachaEstudio`). Interfaces con prefijo `I` (`IRepositorio`). Sin abreviaturas (`reg()`, `fin()`).
- **Endpoints REST** en español y en plural: `/api/materias/{id}/temas`, `/api/configuracion-pomodoro`.
- **DTOs** como `record`: `Solicitud…Dto` (entrada, con Bean Validation) y `Respuesta…Dto` con un método `desde(...)`.
- **Ramas:** una rama y un PR por historia: `feat/HU17-gestionar-temas`. Commits en español, en presente: "Implementa …", "Corrige …".
- **No subas** secretos, archivos `.env` ni carpetas `target/`, `node_modules/` o `dist/`.

## 7. Cómo desarrollar una historia de usuario

1. Lee los escenarios Gherkin de la HU en el documento de diseño (o pídeselos al usuario si no los tienes).
2. **Migración** Flyway si cambia el esquema.
3. **Dominio** con sus reglas y pruebas unitarias (JUnit 5 + AssertJ, sin Spring).
4. **Servicio** en `aplicacion/` con pruebas (Mockito para los repositorios).
5. **Endpoint** en `api/` con prueba `@WebMvcTest` (`*ControllerTest`).
6. Prueba de integración `@SpringBootTest` + Testcontainers para los flujos críticos (`*IntegracionTest`, con `@Testcontainers(disabledWithoutDocker = true)`).
7. **Conecta el front:** cambia el método del gateway para que llame al API y elimina su almacenamiento local.
8. **Cada escenario Gherkin debe tener al menos una prueba.** Antes de terminar, verifica los escenarios uno por uno.

## 8. Estado actual (diciembre 2026)

**Front y back conectados:** HU01 Registrarse, HU02 Iniciar sesión, HU03 Cerrar sesión, HU05 Iniciar sesión de estudio, HU06 Configurar Pomodoro, HU07 Ejecutar Pomodoro, HU09 Finalizar sesión, HU13 Ingresar materia, HU16 Ingresar temas.

**Solo front (datos en `localStorage`, falta el backend)** – prioridad del Release v2, en este orden sugerido:

| HU | Historia | Endpoint | Gateway |
|---|---|---|---|
| HU17 | Gestionar temas (**prioridad A**) | `PUT /api/temas/{id}`, `PATCH /api/temas/{id}/estado` | `catalogGateway.updateTopic` |
| HU18 | Eliminar temas | `DELETE /api/temas/{id}` + nuevo `EventoTemaEliminado` | `catalogGateway.deleteTopic` |
| HU14 | Gestionar materias | `PUT /api/materias/{id}`, `PATCH …/archivar`, `PATCH …/reactivar` | `catalogGateway.updateSubject`, `setSubjectArchived` |
| HU15 | Eliminar materias | `DELETE /api/materias/{id}` (cascada de temas y repasos) | `catalogGateway.deleteSubject` |
| HU04 | Gestionar perfil | `GET/PUT /api/perfil` | `authGateway.updateProfile` |
| HU08 | Registrar pausa | `POST /api/sesiones/{id}/pausas` | `studyGateway.saveInterruption` |
| HU19 | Progreso por materia | `GET /api/materias` ya devuelve `progreso`; falta "en riesgo" | El front calcula su propio progreso |
| HU27 | Programar repasos (SM-2) | `GET /api/repasos`* | `reviewGateway.*` |
| HU30 | Calificar repaso | `POST /api/repasos/{id}/calificacion`* | `reviewGateway.rate`, `leaveUnrated` |
| HU22 | Generar plan | `POST /api/planes/semana-actual` | `plannerGateway.generate`, `load` |
| HU23 / HU24 | Gestionar y eliminar plan | `PATCH/DELETE /api/planes/semana-actual/sesiones/{id}`* | `plannerGateway.save`, `clear` |
| HU32 | Tablero | `GET /api/tablero`* | `analyticsGateway.*` |

\* Endpoint propuesto, no definido todavía en el backlog. Los detalles de cada HU están en la sección 8 del `README.md`.

**Release v3 o posterior (no implementar sin que se pida):** HU10–HU12 (monitoreo y ajuste con IA), HU20, HU21, HU25, HU26, HU28, HU29, HU31, HU33–HU38. Sus pantallas existen en el front con datos simulados.

**Deuda técnica conocida:** `ddl-auto: update` (debería ser `validate`); `ServicioAutenticacion` hace demasiadas tareas (separar el registro); falta un índice único para evitar dos sesiones de estudio abiertas a la vez; `frontend/.figma/` no está versionado.

## 9. Comandos

| Acción | Comando |
|---|---|
| Backend con Postgres embebido | `cd backend && ./mvnw spring-boot:test-run` (o ejecutar `AslanLocalApplication`) |
| Backend con Postgres propio | Ejecutar `AslanApplication` (usa `SPRING_DATASOURCE_*`) |
| Todo con Docker | `docker compose up --build` |
| Pruebas del backend | `cd backend && ./mvnw test` |
| Front en desarrollo | `cd frontend && pnpm install && pnpm dev` (http://localhost:8443) |
| Revisar tipos del front | `cd frontend && pnpm exec tsc --noEmit -p .` |
| Build del front | `cd frontend && pnpm build` |
| Salud del backend | `GET http://localhost:8080/api/salud` → `{"estado":"UP","baseDatos":"UP"}` |

Requiere **JDK 21** (`JAVA_HOME` debe apuntar a él). Las pruebas de integración se saltan si no hay Docker.

## 10. Antes de entregar un cambio

- [ ] `./mvnw test` pasa, incluida `ReglasArquitecturaTest`.
- [ ] `pnpm exec tsc --noEmit -p .` y `pnpm build` pasan si tocaste el front.
- [ ] Cada escenario Gherkin de la HU tiene una prueba.
- [ ] Los mensajes de error están en español, en el formato `{codigo, mensaje}`.
- [ ] No hay código comentado, duplicado ni clases de más de ~200 líneas.
- [ ] Ningún módulo importa el `dominio/` o la `infraestructura/` de otro.
- [ ] Si cambió el esquema, hay una migración Flyway nueva.
