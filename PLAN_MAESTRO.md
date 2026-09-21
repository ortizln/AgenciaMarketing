# Plan Maestro de Mejora e Implementación

Sistema de Gestión para Agencia de Marketing Digital

Versión: 1.0
Fecha: Septiembre 2026
Stack actual: Angular 17 + Spring Boot / Java 17 + PostgreSQL 15 + JWT + Docker Compose

## 1. Objetivo

Evolucionar la aplicación actual desde un sistema administrativo con módulos CRUD hacia una plataforma integral de gestión para agencias de marketing digital, conectando el ciclo completo:

Prospecto → Cliente → Cotización → Contrato → Proyecto → Servicios → Tareas → Entregables → Aprobaciones → Cobros/Pagos → Rentabilidad → Reportes

El desarrollo debe realizarse de manera incremental, sin romper los módulos que actualmente funcionan.

### Objetivos específicos
- Eliminar datos mock y trabajar con persistencia real.
- Consolidar la arquitectura actual y reducir deuda técnica.
- Mejorar la gestión operativa de proyectos y tareas.
- Incorporar control financiero y cálculo de rentabilidad.
- Añadir CRM, cotizaciones y contratos.
- Crear un portal para clientes.
- Incorporar automatizaciones y notificaciones.
- Preparar el sistema para integraciones e IA.
- Evaluar desde ahora una arquitectura multiagencia / SaaS.

## 2. Principios de implementación
- No reescribir el proyecto desde cero.
- Mantener Angular 17, Spring Boot, PostgreSQL y Docker.
- Implementar cada mejora como una funcionalidad verificable.
- Evitar lógica de negocio importante únicamente en frontend.
- Usar DTOs entre frontend y backend.
- Versionar cambios de base de datos.
- Añadir auditoría a operaciones sensibles.
- Aplicar permisos tanto en frontend como en backend.
- Evitar nuevos datos mock.
- Cada fase debe terminar con pruebas de aceptación.

## 3. FASE 0 — Respaldo y diagnóstico técnico
Antes de modificar funcionalidades:
- Crear rama Git: `develop`.
- Crear rama por funcionalidad: `feature/nombre-funcionalidad`.
- Respaldar PostgreSQL.
- Documentar variables de entorno.
- Revisar entidades JPA contra la BD real.
- Revisar endpoints existentes.
- Revisar servicios Angular.
- Identificar componentes heredados sin uso.
- Ejecutar frontend y backend desde cero.
- Verificar `docker-compose up --build`.

**Entregable:** documento técnico con entidades, endpoints, rutas Angular, roles, tablas, dependencias, funcionalidades mock, funcionalidades reales y código muerto.

## 4. FASE 1 — Consolidación del sistema actual
Prioridad: CRÍTICA. Debe completarse antes de incorporar módulos grandes.

### 4.1 Clientes
- Eliminar datos mock del componente.
- Backend: verificar `GET /api/clientes`, `GET /api/clientes/{id}`, `POST /api/clientes`, `PUT /api/clientes/{id}`, `DELETE /api/clientes/{id}`.
- Agregar búsquedas por nombre, por estado, por email/contacto.
- Frontend: conectar `ClienteService`, agregar loading, manejo de error, validación, búsqueda, paginación, confirmación de eliminación.

### 4.2 Usuarios
- Eliminar datos mock. Permitir al ADMIN crear, editar, activar/desactivar, asignar rol, asignar tipo de pago, modificar salario, consultar actividad.
- Recomendación: evitar eliminar físicamente usuarios con tareas/proyectos/pagos asociados. Usar estado INACTIVO.

### 4.3 Dashboard
- Eliminar métricas simuladas. Crear endpoints agregados: `/api/dashboard/resumen`, `/api/dashboard/proyectos`, `/api/dashboard/tareas`, `/api/dashboard/finanzas`.

### 4.4 Pagos
- Implementar `loadEmpleados()`, `loadClientes()`, `loadProyectos()`. Los selectores deben consumir API real. Agregar filtros por fechas, referencia/comprobante, usuario que registra, fecha de creación, historial de abonos, saldo pendiente.

### 4.5 Limpieza frontend
- Eliminar o archivar `components/` si las rutas activas utilizan `pages/`. Antes de eliminar: buscar imports, revisar routing, ejecutar build, pruebas manuales.

## 5. FASE 2 — Migraciones de base de datos
- Implementar Flyway: `backend/src/main/resources/db/migration/`.
- En producción: `spring.jpa.hibernate.ddl-auto=validate`, `spring.flyway.enabled=true`.
- Evitar `create` o `create-drop`.

## 6. FASE 3 — Módulo Servicios
- Catálogo de servicios: `servicios` (id, nombre, descripcion, precio_base, costo_estimado, horas_estimadas, activo, created_at, updated_at).
- Relación `proyecto_servicios` (proyecto_id, servicio_id, precio_acordado, costo_estimado, horas_estimadas, observaciones) para calcular rentabilidad por servicio.

## 7. FASE 4 — Plantillas de proyectos y tareas
- Plantillas reutilizables: `plantillas_proyecto`, `plantilla_tareas`.
- Al crear un proyecto con plantilla se generan tareas automáticamente.
- Cada tarea plantilla: responsable sugerido, duración estimada, valor, orden, dependencia, días para vencimiento.

## 8. FASE 5 — Entregables y control de versiones
- Soporte real de archivos con estados: BORRADOR, EN_REVISION, CAMBIOS_SOLICITADOS, APROBADO, RECHAZADO.
- Nunca sobrescribir una versión anterior. Almacenamiento local con volumen Docker inicialmente.

## 9. FASE 6 — Revisiones y aprobaciones
- Flujo: PRODUCCIÓN → REVISIÓN INTERNA → REVISIÓN CLIENTE → CAMBIOS/APROBADO.
- Registrar quién solicitó el cambio, comentario, fecha, versión, quién aprobó.

## 10. FASE 7 — Control de tiempo
- Tabla `registros_tiempo`: usuario_id, tarea_id, inicio, fin, minutos, descripcion, estado.
- Temporizador con inicio/finalización, un solo activo por usuario.
- Indicadores: horas por proyecto/empleado/cliente, estimado vs real, costo por hora, rentabilidad real.

## 11. FASE 8 — Finanzas y rentabilidad
- Ingresos: cobros, abonos, anticipos de clientes. Egresos: pagos empleados, anticipos empleados, proveedores, gastos.
- Rentabilidad: `UTILIDAD = INGRESOS - COSTOS`, `MARGEN = (UTILIDAD / INGRESOS) * 100`.
- Calcular por proyecto, cliente, servicio, mes, año.

## 12. FASE 9 — Reportes y Business Intelligence
- Dashboard ejecutivo con ingresos, cobrado, por cobrar, egresos, utilidad, margen, proyectos atrasados, tareas vencidas.
- Gráficos: ingresos vs egresos, rentabilidad mensual/por cliente/por servicio, estado de proyectos, carga de trabajo, cuentas por cobrar.
- Exportación a PDF, Excel, CSV. Cálculos financieros en backend.

## 13. FASE 10 — Calendario editorial
- Módulo Contenido: `contenido` (cliente, proyecto, tarea, red social, tipo, titulo, copy, fecha_publicacion, estado, responsable, entregable).
- Estados: IDEA, PLANIFICADO, EN_PRODUCCION, REVISION, APROBADO, PROGRAMADO, PUBLICADO, CANCELADO.
- Vistas: mensual, semanal, por cliente, por responsable, por red social.

## 14. FASE 11 — CRM comercial
- Prospectos: `prospectos` (nombre, empresa, email, telefono, origen, responsable, estado, valor_estimado, proxima_accion, fecha_proxima_accion, notas).
- Pipeline: NUEVO → CONTACTADO → REUNION → PROPUESTA → NEGOCIACION → GANADO/PERDIDO.
- Al GANADO: prospecto → cliente → proyecto. Registrar motivo de pérdida.

## 15. FASE 12 — Cotizaciones
- `cotizaciones`, `cotizacion_detalles`. Estados: BORRADOR, ENVIADA, ACEPTADA, RECHAZADA, VENCIDA.
- Detalle: servicio, cantidad, precio_unitario, descuento, impuesto, subtotal.
- Funciones: generar PDF, enviar, duplicar, aceptar/rechazar, convertir a proyecto.

## 16. FASE 13 — Contratos
- `contratos`: cliente_id, proyecto_id, fechas, valor, forma_pago, renovacion, estado, archivo_url.
- Estados: BORRADOR, VIGENTE, POR_VENCER, VENCIDO, CANCELADO, RENOVADO.
- Alertas a 30, 15 y 7 días antes del vencimiento.

## 17. FASE 14 — Portal del cliente
- Nuevo rol `CLIENTE`. El cliente solo accede a información de su organización.
- Funciones: proyectos, avance, entregables, aprobar, solicitar cambios, calendario, facturación, pagos, reportes.
- Validación de propiedad en backend obligatoria.

## 18. FASE 15 — Notificaciones
- Entidad notificaciones: usuario, tipo, título, mensaje, referencia, leída.
- Eventos: tarea asignada, próxima a vencer, vencida, entregable recibido/cambios/aprobado, nuevo pago, contrato por vencer, proyecto retrasado.
- V1: REST + polling. V2: WebSocket/SSE.

## 19. FASE 16 — Automatizaciones
- Motor simple basado en eventos (reglas internas). Ejemplos: TAREA_APROBADA → habilitar dependiente; TODAS_TAREAS_APROBADAS → proyecto COMPLETADO; ABONO_REGISTRADO → recalcular saldo.

## 20. FASE 17 — Auditoría
- Tabla `auditoria`: usuario_id, accion, entidad, entidad_id, valor_anterior, valor_nuevo, ip, fecha.
- Auditar pagos, abonos, anticipos, cambios de roles, usuarios, proyectos, eliminaciones, aprobaciones.

## 21. FASE 18 — Seguridad
- JWT: access corto, refresh token, revocación. Evolucionar a refresh token en cookie HttpOnly (evaluando CSRF/CORS).
- Backend: Bean Validation, @ControllerAdvice, errores estandarizados, rate limiting para login, política de contraseñas, bloqueo tras intentos fallidos.
- Secretos: variables DB_URL, DB_USER, DB_PASSWORD, JWT_SECRET, SMTP_USER, SMTP_PASSWORD, STORAGE_KEY.

## 22. FASE 19 — Multiagencia / SaaS
- Entidad `organizaciones` + `organizacion_id` en usuarios, clientes, proyectos, servicios, pagos.
- Todas las consultas limitadas por organizacion_id.
- Más adelante: planes, suscripciones, límites, facturación SaaS (Starter, Professional, Agency, Enterprise).

## 23. FASE 20 — IA (después de consolidar datos y permisos)
- Asistente gerencial, asistente creativo, IA operativa (brief → propuesta de proyecto).
- La IA no debe consultar libremente la BD: servicios/backend controlados que devuelvan solo datos permitidos.
- Confirmación humana antes de crear información definitiva.

## 24. Modelo funcional objetivo
```
ORGANIZACIÓN
 ├── USUARIOS
 ├── PROSPECTOS → COTIZACIONES → CLIENTES → CONTRATOS → PROYECTOS
 │      PROYECTOS: SERVICIOS, TAREAS (TIEMPO, ENTREGABLES → REVISIONES → APROBACIONES), CONTENIDO
 ├── FINANZAS: COBROS, ABONOS, PAGOS, ANTICIPOS, GASTOS
 ├── REPORTES, NOTIFICACIONES, AUDITORÍA, AUTOMATIZACIONES
```

## 25. Orden recomendado de desarrollo (Sprints)
1. **Estabilización:** clientes/usuarios/dashboard API real, selectores Pagos, limpieza código, manejo global de errores.
2. **Infraestructura:** Flyway, auditoría básica, Swagger, validaciones, config por ambientes.
3. **Operación:** servicios, proyecto-servicio, plantillas, generación automática de tareas.
4. **Producción:** entregables, versionado, revisiones, aprobaciones.
5. **Productividad:** control de tiempo, dependencias de tareas, notificaciones.
6. **Finanzas:** gastos, costos, rentabilidad, cuentas por cobrar.
7. **Analítica:** reportes, gráficos, exportación PDF/Excel.
8. **Marketing:** calendario editorial, contenido, flujo de aprobación.
9. **Comercial:** CRM, cotizaciones, contratos.
10. **Cliente:** rol CLIENTE, portal, aprobaciones, reportes.
11. **Plataforma:** multiagencia, aislamiento de datos.
12. **Inteligencia:** automatizaciones, IA, integraciones externas.

## 26. Reglas para cada implementación
Para cada módulo nuevo, en orden: Migración Flyway → Entity → Repository → DTO request/response → Mapper → Service → Controller → Validaciones → Permisos → Pruebas backend → Model TypeScript → Service Angular → Página/componente → Formularios → Manejo de errores → Estados de carga → Pruebas frontend → Prueba de integración → Documentación.

## 27. Definition of Done
Una funcionalidad NO está terminada solo porque la interfaz se visualiza. Debe cumplir: datos persistidos en PostgreSQL, migración versionada, permisos backend/frontend, validaciones, manejo de errores, estados de carga, endpoint documentado, prueba del flujo principal y de error, sin mock, build frontend correcto, backend compila, Docker levanta, no rompe módulos existentes.

## 28. Prioridades
- **P0 Bloqueante:** persistencia real, migraciones, seguridad, validaciones, errores, aislamiento de datos.
- **P1 Alto valor:** servicios, plantillas, entregables, revisiones, tiempo, rentabilidad, reportes.
- **P2 Crecimiento:** CRM, cotizaciones, contratos, portal cliente, calendario editorial.
- **P3 Diferenciación:** automatizaciones, IA, integraciones, SaaS avanzado.

## 29. Funcionalidades adicionales recomendadas
Búsqueda global, filtros guardados, favoritos, etiquetas, menciones @usuario, adjuntos, actividad reciente, tablero Kanban, vista Gantt, dependencias, subtareas, prioridades, tareas recurrentes, checklist, campos personalizados, centros de costos, proveedores, presupuestos, metas/KPI, reportes programados, backups, importación/exportación CSV, tema claro/oscuro, PWA, responsive, API pública con API Keys, webhooks.

## 30. Integraciones futuras
Meta/Instagram, WhatsApp Business, Google Ads, Google Analytics, TikTok, Google Drive, OneDrive, SMTP, Google Calendar, pasarelas de pago, almacenamiento S3 compatible. Cada integración desacoplada mediante servicios/adaptadores.

## 31. Resultado esperado
CONSEGUIR CLIENTE → COTIZAR → CONTRATAR → PLANIFICAR → PRODUCIR → REVISAR → APROBAR → PUBLICAR/ENTREGAR → COBRAR → PAGAR → MEDIR RENTABILIDAD → REPORTAR.
La meta: cada dato ingresado una vez alimenta automáticamente el resto del sistema.

## 32. Próximo paso inmediato
**Sprint 1 — Estabilización**, en orden:
1. Clientes → eliminar mock.
2. Usuarios → eliminar mock.
3. Dashboard → datos reales.
4. Pagos → cargar clientes/empleados/proyectos.
5. Eliminar código frontend duplicado.
6. Crear manejo global de errores.
7. Verificar todos los roles.
8. Ejecutar pruebas integrales.

Una vez completado el sprint, implementar Flyway antes de introducir nuevas tablas.

## 33. Criterio arquitectónico final
Cuatro capas conceptuales: CRM/COMERCIAL → OPERACIÓN/PRODUCCIÓN → FINANZAS → ANALÍTICA.
Módulos transversales: SEGURIDAD, NOTIFICACIONES, AUDITORÍA, AUTOMATIZACIONES, ARCHIVOS, IA.
Esta separación permitirá que la aplicación crezca sin convertirse en CRUDs aislados.