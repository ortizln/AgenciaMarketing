# Sistema de Gestión para Agencia de Marketing Digital

## Descripción

Sistema web completo para la gestión de una agencia de marketing digital, desarrollado con **Spring Boot** (Backend) y **Angular 17** (Frontend) utilizando **PostgreSQL** como base de datos.

## Características Principales

- ✅ Gestión de personal (empleados y freelancers)
- ✅ Gestión de clientes (empresas/marcas)
- ✅ Creación y administración de proyectos
- ✅ Creación, asignación y control de tareas
- ✅ Registro de entregables
- ✅ Cálculo de pagos basado en trabajos realizados
- ✅ Dashboard con indicadores clave
- ✅ Gestión de planificación de actividades
- ✅ Integración de comunicaciones (correos y tareas)
- ✅ Autenticación y autorización con JWT
- ✅ Control de acceso por roles (ADMIN, MANAGER, EMPLEADO)

## Requisitos Previos

- **Java 17** o superior
- **Node.js 18** o superior
- **PostgreSQL 12** o superior
- **Maven 3.8** o superior (o usar Maven Wrapper)
- **Angular CLI 17** (`npm install -g @angular/cli`)

## Instalación y Configuración

### 1. Clonar o descargar el proyecto

```bash
cd C:\Users\Alexi\Documents\PROYECTOS\AgenciaMarketing
```

### 2. Configurar Base de Datos PostgreSQL

#### Opción A: Manual

1. Iniciar PostgreSQL y crear la base de datos:
```bash
psql -U postgres
CREATE DATABASE agencia_marketing;
\q
```

2. Ejecutar el script de creación de tablas:
```bash
psql -U postgres -d agencia_marketing -f schema.sql
```

3. Insertar usuario administrador:
```bash
psql -U postgres -d agencia_marketing -f datos_prueba.sql
```

#### Opción B: Usando Docker (Recomendado)

```bash
cd C:\Users\Alexi\Documents\PROYECTOS\AgenciaMarketing
docker-compose up --build
```

### 3. Configurar Backend (Spring Boot)

Editar el archivo `backend/src/main/resources/application.properties`:

```properties
# Base de datos PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/agencia_marketing
spring.datasource.username=postgres
spring.datasource.password=TU_PASSWORD_AQUI
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA / Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect

# JWT
jwt.secret=mySecretKey123456789012345678901234567890
jwt.expiration=86400000

# Puerto del servidor
server.port=8080
```

### 4. Configurar Frontend (Angular)

El frontend ya está configurado para usar variables de entorno. Los archivos se encuentran en:
- `frontend/src/environments/environment.ts` (desarrollo)
- `frontend/src/environments/environment.prod.ts` (producción)

Por defecto, la API URL está configurada como: `http://localhost:8080/api`

## Ejecución del Sistema

### Opción A: Ejecución Manual

#### 1. Iniciar Backend (Spring Boot)

```bash
cd C:\Users\Alexi\Documents\PROYECTOS\AgenciaMarketing\backend
mvn spring-boot:run
```

El backend se ejecutará en: `http://localhost:8080`

#### 2. Iniciar Frontend (Angular)

```bash
cd C:\Users\Alexi\Documents\PROYECTOS\AgenciaMarketing\frontend
npm install
ng serve
```

El frontend se ejecutará en: `http://localhost:4200` (o otro puerto si el 4200 está ocupado)

### Opción B: Ejecución con Docker

```bash
cd C:\Users\Alexi\Documents\PROYECTOS\AgenciaMarketing
docker-compose up --build
```

Esto iniciará:
- PostgreSQL en puerto 5432
- Backend en puerto 8080
- Frontend en puerto 4200

## Acceso al Sistema

1. Abrir el navegador y acceder a: `http://localhost:4200`

2. **Credenciales de Administrador:**
   - **Email:** `admin@agencia.com`
   - **Contraseña:** `admin123`

## Estructura del Proyecto

```
AgenciaMarketing/
├── backend/                      # Spring Boot Backend
│   ├── src/main/java/com/agencia/marketing/
│   │   ├── entity/              # Entidades JPA
│   │   ├── dto/                  # Data Transfer Objects
│   │   ├── repository/           # Repositorios JPA
│   │   ├── service/             # Lógica de negocio
│   │   ├── controller/          # REST Controllers
│   │   ├── security/            # JWT y seguridad
│   │   └── AgenciaMarketingApplication.java
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
│
├── frontend/                     # Angular 17 Frontend
│   ├── src/app/
│   │   ├── components/         # Componentes de la aplicación
│   │   │   ├── login/
│   │   │   ├── dashboard/
│   │   │   ├── usuarios/
│   │   │   ├── clientes/
│   │   │   ├── proyectos/
│   │   │   ├── tareas/
│   │   │   ├── pagos/
│   │   │   └── comunicaciones/
│   │   ├── services/          # Servicios para API
│   │   ├── models/            # Interfaces (TypeScript)
│   │   ├── guards/            # Guards de rutas
│   │   ├── interceptors/       # Interceptores HTTP
│   │   └── environments/      # Variables de entorno
│   ├── package.json
│   └── angular.json
│
├── schema.sql                    # Esquema de base de datos
├── datos_prueba.sql               # Datos de prueba (admin + datos)
├── docker-compose.yml              # Orquestación Docker
├── backend/Dockerfile            # Imagen Docker backend
├── frontend/Dockerfile           # Imagen Docker frontend
└── README.md
```

## API Endpoints

### Autenticación
- `POST /api/auth/login` - Iniciar sesión
- `POST /api/auth/register` - Registrar usuario

### Usuarios
- `GET /api/usuarios` - Listar todos
- `GET /api/usuarios/{id}` - Obtener por ID
- `POST /api/usuarios` - Crear
- `PUT /api/usuarios/{id}` - Actualizar
- `DELETE /api/usuarios/{id}` - Eliminar (lógico)

### Clientes
- `GET /api/clientes` - Listar todos
- `POST /api/clientes` - Crear
- `PUT /api/clientes/{id}` - Actualizar
- `DELETE /api/clientes/{id}` - Eliminar (lógico)

### Proyectos
- `GET /api/proyectos` - Listar todos
- `POST /api/proyectos` - Crear
- `PUT /api/proyectos/{id}` - Actualizar
- `DELETE /api/proyectos/{id}` - Eliminar

### Tareas
- `GET /api/tareas` - Listar todas
- `POST /api/tareas` - Crear
- `PUT /api/tareas/{id}` - Actualizar
- `DELETE /api/tareas/{id}` - Eliminar
- `GET /api/tareas/proyecto/{proyectoId}` - Por proyecto
- `GET /api/tareas/usuario/{usuarioId}` - Por usuario

### Pagos
- `GET /api/pagos` - Listar todos
- `POST /api/pagos` - Crear
- `PUT /api/pagos/{id}` - Actualizar
- `DELETE /api/pagos/{id}` - Eliminar
- `POST /api/pagos/generar/{usuarioId}` - Generar automático

### Dashboard
- `GET /api/dashboard` - Obtener indicadores

## Módulos del Sistema

### 1. Dashboard
- Tareas pendientes
- Proyectos activos
- Pagos pendientes
- Productividad por usuario

### 2. Gestión de Usuarios
- CRUD completo de empleados
- Roles: ADMIN, MANAGER, EMPLEADO
- Tipo de pago: FIJO o POR_TAREA
- Estados: ACTIVO, INACTIVO

### 3. Gestión de Clientes
- CRUD de empresas/marcas
- Datos de contacto
- Historial de proyectos

### 4. Gestión de Proyectos
- Crear proyectos por cliente
- Campos: nombre, descripción, fechas, estado, porcentaje
- Relación con clientes y managers

### 5. Gestión de Tareas
- CRUD de tareas
- Asignación a usuarios
- Estados: PENDIENTE, EN_PROCESO, ENTREGADO, APROBADO
- Valor económico

### 6. Pagos
- Registro de pagos por usuario
- Cálculo automático basado en tareas aprobadas
- Estados: PENDIENTE, PAGADO
- Reportes por rango de fechas

### 7. Comunicaciones
- Registro de correos relacionados
- Comentarios internos

## Buenas Prácticas Aplicadas

✅ **Principios SOLID** - Separación clara de responsabilidades
✅ **Patrón DTO** - Uso de DTOs para transferencia de datos
✅ **Inyección de Dependencias** - DI en Spring y Angular
✅ **Componentes Standalone** - Angular 17 con componentes independientes
✅ **Manejo de Errores** - Try-catch en servicios y manejo de observables
✅ **Código Limpio** - Nombres descriptivos, métodos cortos
✅ **Seguridad JWT** - Autenticación y autorización
✅ **CORS Configurado** - Para múltiples puertos de desarrollo

## Mejoras Futuras (Bonus)

- [ ] Notificaciones automáticas en tiempo real (WebSocket)
- [ ] Integración con SMTP para envío de correos
- [ ] Exportación de reportes a PDF/Excel
- [ ] Subida real de archivos (AWS S3 o servidor local)
- [ ] Refresh Tokens para JWT
- [ ] Logger con SLF4J/Logback
- [ ] Pruebas unitarias (JUnit + Jasmine/Karma)
- [ ] Documentación de API con Swagger/OpenAPI

## Solución de Problemas (Troubleshooting)

### Error: "Port 4200 is already in use"
```bash
ng serve --port 4201
```

### Error: CORS
Verificar que en `SecurityConfig.java` estén configurados los puertos correctos:
```java
configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200", "http://localhost:62193"));
```

### Error: "Connection refused" al backend
Verificar que:
1. PostgreSQL esté ejecutándose
2. El backend esté ejecutándose en puerto 8080
3. Las credenciales en `application.properties` sean correctas

### Error de compilación en Angular
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
ng serve
```

## Licencia

MIT License

## Contacto

Para dudas o sugerencias, contactar al equipo de desarrollo.
