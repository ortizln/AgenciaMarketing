# Sistema de Gestión para Agencia de Marketing Digital — Alcance y Proyección

> Documento de referencia sobre el alcance actual, funcionalidades implementadas y proyección del proyecto.
> Actualizado: Septiembre 2026

---

## 1. Resumen del Proyecto

Aplicación web full-stack para la gestión integral de una agencia de marketing digital: administración de empleados, clientes, proyectos, tareas, pagos/cobros y reportes, con control de acceso por roles.

| Capa | Tecnología |
|------|------------|
| **Frontend** | Angular 17 (standalone components, control flow `@if/@for`) |
| **Backend** | Spring Boot (Java 17, Maven) |
| **Base de datos** | PostgreSQL 15 |
| **Autenticación** | JWT (token Bearer), roles: `ADMIN`, `MANAGER`, `EMPLEADO` |
| **Despliegue** | Docker Compose (postgres + backend + frontend) |

---

## 2. Alcance Funcional Actual

### 2.1 Módulos construidos

| Módulo | Ruta | Roles permitidos | Estado |
|--------|------|------------------|--------|
| Login | `/login` | Público | ✅ Funcional (JWT) |
| Dashboard | `/dashboard` | Autenticados | 🟡 Datos de muestra |
| Clientes | `/clientes` | ADMIN, MANAGER, EMPLEADO | 🟡 CRUD funcional con datos mock |
| Proyectos | `/proyectos` | ADMIN, MANAGER, EMPLEADO | 🟡 CRUD conectado a backend |
| Tareas | `/tareas` | ADMIN, MANAGER, EMPLEADO | 🟡 CRUD + flujo de estados |
| Pagos | `/pagos` | ADMIN, MANAGER | ✅ Conectado al backend |
| Usuarios | `/usuarios` | ADMIN | 🟡 CRUD funcional con datos mock |
| Reportes | `/reportes` | ADMIN, MANAGER, EMPLEADO | 🔴 Placeholder (sin gráficos) |

> **Leyenda:** ✅ Funcional completo · 🟡 Parcialmente funcional · 🔴 Pendiente

### 2.2 Autenticación y Control de Acceso

- Login con JWT (`POST /api/auth/login`), token almacenado en `localStorage`.
- Guard de autenticación (`AuthGuard`) protege todas las rutas internas.
- Guard de roles (`RoleGuard`) valida permiso por módulo según el rol del usuario.
- Interceptor HTTP adjunta el token Bearer a cada petición.
- Estados de cuenta: `ACTIVO` / `INACTIVO`.

### 2.3 CRUD por módulo (interfaz)

Todos los formularios de creación/edición se muestran en **modales** y las eliminaciones en **modal de confirmación**.

- **Clientes:** empresa, contacto, email, teléfono, dirección, estado.
- **Proyectos:** nombre, descripción, cliente, manager, valor, fechas, estado, % avance.
- **Tareas:** nombre, descripción, proyecto, estado, valor económico, fecha límite, cumplida.
- **Pagos:** cobros a clientes, pagos a empleados, anticipos, abonos (monto, método de pago, notas).
- **Usuarios:** nombre, email, rol, tipo de pago (FIJO / POR_TAREA), salario, estado.

---

## 3. Base de Datos

Archivo: `schema.sql`

| Tabla | Actividad principal |
|-------|---------------------|
| `usuarios` | Personal (ADMIN / MANAGER / EMPLEADO), tipo de pago, salario |
| `clientes` | Empresas/marcas y datos de contacto |
| `proyectos` | Vinculados a cliente y manager; estado y % avance |
| `tareas` | Vinculadas a proyecto y usuario; valor económico, estado |
| `entregables` | Archivos por tarea (versión, fecha de entrega) |
| `pagos` | Pagos a empleados (PENDIENTE / PAGADO) |
| `comunicaciones` | Correos y comentarios por tarea/proyecto |

> **Nota:** El modelo de datos en el backend extendió la lógica original: el módulo de pagos ahora soporta **cobros a clientes**, **abonos** y **anticipos** (entidad `Abono` en backend y modelos de frontend), más allá del esquema original.

Datos de prueba disponibles en `datos_prueba.sql` (admin, managers, empleados, clientes, proyectos, tareas, pagos).

---

## 4. Arquitectura

### 4.1 Frontend (`frontend/src/app/`)

- **`pages/`** — Componentes de página (login, dashboard, clientes, proyectos, tareas, pagos, usuarios, reportes) — correctamente separados en `.ts`, `.html`, `.css`.
- **`services/`** — Clientes HTTP hacia el backend:
  - `AuthService` (login, register, logout, roles)
  - `ClienteService`, `ProyectoService`, `TareaService`, `PagoService`, `UsuarioService`, `DashboardService`, `ComunicacionService`
- **`models/`** — Interfaces TypeScript: `Pago` (+ `Abono`), `Proyecto`, `Tarea`, `Usuario` (+ `AuthRequest/Response`), `Cliente`, `Dashboard`, `Comunicacion`.
- **`guards/`** — `AuthGuard`, `RoleGuard`.
- **`interceptors/`** — `AuthInterceptor` (token JWT).
- **`app.component.ts`** — Layout principal: sidebar (colapsable), navbar (notificaciones, menú de usuario), oculta la estructura en `/login`.

> ⚠️ **Duplicidad detectada:** existe una carpeta heredada `components/` (login, dashboard, usuarios, clientes, proyectos, tareas, pagos, comunicaciones, sidebar, navbar) que ya no es referenciada por las rutas activas (`pages/`). Recomendable **eliminar o archivar** para evitar confusión.

### 4.2 Backend (`backend/src/main/java/com/agencia/marketing/`)

- **`controller/`** — REST controllers:
  - `AuthController` — login, register
  - `UsuarioController`, `ClienteController`, `ProyectoController`, `TareaController`, `PagoController`, `DashboardController`, `ComunicacionController`
- **`service/`** — Lógica de negocio por entidad.
- **`repository/`** — Repositorios Spring Data JPA.
- **`entity/`** — Entidades JPA: Usuario, Cliente, Proyecto, Tarea, Entregable, Pago, Abono, Comunicacion.
- **`security/`** — `SecurityConfig`, `JwtTokenProvider`, `JwtAuthenticationFilter`, `UserDetailsServiceImpl`.
- **`dto/`** — DTO de entrada/salida por entidad.

### 4.3 Integración Frontend ↔ Backend

| Módulo | Endpoints consumidos | Estado conexión |
|--------|----------------------|-----------------|
| Login | `POST /auth/login` | ✅ OK |
| Pagos | `GET/POST/DELETE /pagos`, `/cobro-cliente`, `/pago-empleado`, `/anticipo-empleado`, `/{id}/abonos` | ✅ OK |
| Proyectos | `GET/POST/PUT/DELETE /proyectos` | ✅ OK |
| Tareas | `GET/POST/PUT/DELETE /tareas` | ✅ OK |
| Clientes | Servicio `ClienteService` existe | 🟡 Componente usa **datos mock** |
| Usuarios | Servicio `UsuarioService` existe | 🟡 Componente usa **datos mock** |
| Dashboard | Servicio `DashboardService` existe | 🟡 Componente usa **datos mock** |
| Reportes | Sin servicio | 🔴 Placeholder |

---

## 5. Funciones Clave por Módulo

### Dashboard
- Tarjetas de métricas: clientes, proyectos, tareas pendientes, pagos mensuales.
- Listas recientes: proyectos, mis tareas, pagos recientes.
- Vista diferenciada por rol (admin/manager vs empleado).
- 🟡 En espera: conectar `DashboardService` a datos reales.

### Pagos (módulo más avanzado)
- Tipos de movimiento: `COBRO_CLIENTE`, `PAGO_EMPLEADO`, `ANTICIPO_EMPLEADO`.
- Estados: `PENDIENTE`, `PARCIAL`, `PAGADO`, `CANCELADO`.
- Tipos de pago a empleado: `HOURLY`, `MONTHLY`, `BIWEEKLY`, `PER_PROJECT`.
- Métodos de pago de abonos: efectivo, transferencia, tarjeta, cheque.
- Cálculo de totales: pagado, pendiente, anticipos, acumulado del empleado.
- Filtros por tipo, empleado y estado.
- Empleados ven únicamente sus propios pagos.
- 🟡 Pendiente: `loadEmpleados()`, `loadClientes()`, `loadProyectos()` están vacías (los selectores "Cliente/Empleado/Proyecto" del modal no se llenan).

### Tareas
- Flujo de estados: `PENDIENTE` → `EN_PROCESO` → `ENTREGADO` → `APROBADO`.
- Acciones: entregar, aprobar, marcar cumplida / no cumplida, editar, eliminar.
- Vista empleado: solo tareas asignadas + historial de pagos.
- Filtros por estado, proyecto, cumplimiento.
- 🟡 El modal de "Nuevo/Editar" guarda vía `TareaService` — requiere backend activo.

### Reportes (pendiente de construir)
- Solo contenedores placeholder: rendimiento por empleado, estado de proyectos, ingresos vs pagos.
- 🔴 Requiere: biblioteca de gráficos (Chart.js / ngx-charts), servicio de reportes y/o reutilizar datos de Dashboard/Pagos.

---

## 6. Proyección (Plan a Futuro)

### 6.1 Corto plazo (prioridad alta)
- [ ] **Conectar CRUD de Clientes y Usuarios** al backend (hoy usan datos mock en el componente, aunque los servicios ya existen).
- [ ] **Conectar Dashboard** a `DashboardService` para métricas reales.
- [ ] **Completar selectores en Pagos** (`loadEmpleados`, `loadClientes`, `loadProyectos`) para llenar los combos del modal.
- [ ] **Construir módulo de Reportes** con gráficos reales (Chart.js) y exportación a PDF/Excel.
- [ ] **Eliminar la carpeta `components/` obsoleta** y limpiar código muerto.

### 6.2 Mediano plazo
- [ ] **Entregables**: implementar subida de archivos por tarea (frontend + backend `EntregableRepository` ya existe).
- [ ] **Comunicaciones**: integrar UI con `ComunicacionService` y backend (correos y comentarios por tarea/proyecto).
- [ ] **Pagos automáticos**: consumo del endpoint `POST /pagos/generar/{usuarioId}` basado en tareas aprobadas.
- [ ] **Notificaciones reales**: reemplazar contador estático del navbar por datos reales; opcionalmente WebSocket.
- [ ] **Validaciones de formularios** (reactive forms) y mensajes de error claros.

### 6.3 Largo plazo
- [ ] Integración con SMTP para envío de correos desde el sistema.
- [ ] Refresh tokens y manejo robusto de expiración de JWT.
- [ ] Subida real de archivos (almacenamiento local o AWS S3).
- [ ] Pruebas unitarias y de integración (backend: JUnit, frontend: Jasmine/Karma).
- [ ] Documentación de API con Swagger/OpenAPI.
- [ ] Logs estructurados con SLF4J/Logback.

---

## 7. Estado de Compilación

- Frontend: `npm run build` → **compila correctamente** (bundle de producción OK).
- Backend: Maven `spring-boot:run` (se ejecuta con el ambiente configurado en `application.properties`).
- Despliegue completo: `docker-compose up --build`.

### Credenciales de acceso (datos de prueba)
- **Email:** `admin@agencia.com`
- **Contraseña:** `admin123`

---

## 8. Riesgos y Deudas Técnicas

1. **Datos mock vs reales:** clientes, usuarios y dashboard aún no consumen la API; el negocio puede operar de forma aparente pero sin persistencia real en esos módulos.
2. **Código duplicado:** carpetas `pages/` y `components/` duplicadas; riesgo de editar el archivo equivocado.
3. **Modelo de datos divergente:** el esquema original (`schema.sql`) ya no refleja el modelo ampliado de pagos/abonos/anticipos; conviene actualizarlo o migrarlo vía JPA.
4. **Reportes sin datos:** el módulo de análisis es puramente maqueta.
5. **Sin pruebas automatizadas** en frontend ni backend.

---

*Documento generado a partir del análisis del código fuente del repositorio.*