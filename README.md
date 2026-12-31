# DonaTrack Frontend

Frontend web de DonaTrack, una plataforma para conectar donantes con entidades beneficiarias y facilitar el seguimiento de donaciones. Está desarrollado con Java 21, Spring Boot y Thymeleaf.

## Funcionalidades

El proyecto contiene vistas para:

- Inicio y consulta de donaciones.
- Registro e inicio de sesión.
- Donantes: donaciones, misiones, organizaciones y seguimiento.
- Entidades: donaciones asignadas, necesidades, notificaciones y seguimiento.
- Administración: donaciones, donantes, asignaciones, logística y ranking.

La navegación entre estas páginas está configurada en Spring MVC. Las vistas usan datos de ejemplo; este repositorio no incluye una base de datos.

## Requisitos

- JDK 21.
- Conexión a Internet para descargar dependencias y cargar Bootstrap, Bootstrap Icons y Leaflet desde sus CDN.

El proyecto incluye Maven Wrapper, por lo que no hace falta instalar Maven por separado.

## Ejecutar localmente

Desde la raíz del proyecto, en PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación queda disponible en <http://localhost:8084>.

Para empaquetar el proyecto:

```powershell
.\mvnw.cmd package
```

Para ejecutar los tests:

```powershell
.\mvnw.cmd test
```

## Rutas principales

| Ruta | Vista |
| --- | --- |
| `/` | Inicio |
| `/donaciones` | Donaciones |
| `/auth/login` | Inicio de sesión |
| `/auth/registrar` | Registro |
| `/donante/...` | Vistas del donante |
| `/entidad/...` | Vistas de entidades |
| `/admin/...` | Vistas de administración |

Las rutas de donante, entidad y administración se corresponden con las páginas disponibles en sus respectivos directorios bajo `src/main/resources/templates`.

## Servicios backend

`src/main/resources/application.properties` define URLs para servicios de donaciones, notificaciones, incentivos y logística. Por defecto apuntan a `localhost` en los puertos `8080` a `8083`. Ajustá estos valores si necesitás usar otras direcciones.

## Seguridad

La configuración actual permite todas las solicitudes sin autenticación para facilitar la previsualización de las pantallas. No debe considerarse una configuración de seguridad lista para producción.
