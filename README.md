# API de Gestión de Pólizas de Arrendamiento

Este proyecto es una API RESTful desarrollada con **Spring Boot** para gestionar pólizas individuales y colectivas, respondiendo a los requerimientos de la prueba técnica para el rol de Desarrollador TI / Sénior.

## 🚀 Tecnologías y Herramientas
*   **Java 21**
*   **Spring Boot 3.5.4** (Web, Data JPA, Validation)
*   **H2 Database** (Base de datos en memoria para facilitar las pruebas locales)
*   **Lombok** (Para reducir el boilerplate code)
*   **Maven Wrapper** (Para compilar sin necesidad de tener Maven preinstalado)

## 🏗 Arquitectura y Patrones Implementados
El proyecto sigue una arquitectura clásica multicapa (Controller, Service, Repository, Entity, DTO) aplicando principios SOLID:
*   **Manejo de Excepciones:** Se implementó un `@RestControllerAdvice` (`GlobalExceptionHandler`) para normalizar las respuestas de error en un formato JSON estándar (HTTP 400, 404, 422, 500).
*   **Seguridad transversal:** Se implementó un `OncePerRequestFilter` (`ApiKeyFilter`) que exige y valida un API Key (`x-api-key`) en cada petición, exceptuando rutas internas (H2 Console y Core Mock).
*   **Integración Resiliente:** El componente `CoreAdapter` simula la comunicación hacia un CORE transaccional legado. Está diseñado con "fallo silencioso": si el CORE no responde, se registra el error en los logs pero no interrumpe la transacción del cliente.
*   **Validaciones:** Uso exhaustivo de Bean Validation (`@Valid`, `@NotBlank`, `@Positive`) en los DTOs.

## ⚙️ Cómo ejecutar el proyecto

No necesitas instalar dependencias de servidor. La base de datos viene embebida y Maven descarga todo automáticamente.

### Opción 1: Usando el script incluido (Windows)
En la raíz del proyecto encontrarás el archivo `run.cmd`. Haz doble clic en él o ejecútalo en consola:
```powershell
.\run.cmd
```
*Este script automáticamente apunta a la instalación local de Java 21 sin modificar las variables de entorno de tu máquina y lanza la aplicación.*

### Opción 2: Usando Maven Wrapper
Si prefieres lanzarlo manualmente desde la terminal:
```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación estará disponible en: **http://localhost:8080**

## 🔐 Autenticación
Todos los endpoints principales están protegidos. Debes incluir el siguiente header en tus peticiones:
`x-api-key: 123456`

## 🗄️ Base de datos (Consola H2)
Al iniciar la aplicación, se insertan automáticamente datos de prueba desde el archivo `src/main/resources/data.sql` (1 póliza activa, 1 colectiva con 3 riesgos, y 1 cancelada).

Puedes verificar los registros en tiempo real entrando a la consola H2 desde tu navegador:
*   **URL:** http://localhost:8080/h2-console
*   **JDBC URL:** `jdbc:h2:mem:polizasdb`
*   **Usuario:** `sa`
*   **Password:** *(dejar en blanco)*

## 📡 Endpoints Principales

Para probar los endpoints fácilmente, puedes usar el archivo **`test-api.http`** incluido en la raíz de este proyecto (ideal si usas la extensión *REST Client* en VS Code).

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/polizas` | Lista todas las pólizas. Acepta filtros `?tipo=INDIVIDUAL` o `?estado=ACTIVA` |
| `GET` | `/polizas/{id}/riesgos` | Lista los riesgos asociados a una póliza específica. |
| `POST` | `/polizas/{id}/renovar` | Renueva una póliza incrementando su canon en base al IPC configurado. |
| `POST` | `/polizas/{id}/cancelar` | Cancela una póliza y pone todos sus riesgos en estado CANCELADO. |
| `POST` | `/polizas/{id}/riesgos` | Agrega un nuevo riesgo. *(Falla si la póliza es INDIVIDUAL)*. |
| `POST` | `/riesgos/{id}/cancelar`| Cancela un riesgo específico. *(Falla si es póliza INDIVIDUAL)*. |

> **Mock del CORE:** Cualquier petición de actualización dispara internamente un POST a `http://localhost:8080/core-mock/evento`, el cual imprime en consola un log destacado indicando la correcta recepción del evento transaccional.

## 🧪 Ejecución de Pruebas Automatizadas
El proyecto cuenta con **16 pruebas de integración** que cubren la capa de servicio (`PolizaServiceTest`). Estas pruebas levantan el contexto de Spring, usan una base de datos limpia con `@DirtiesContext` y verifican que todas las reglas de negocio se cumplan (incluso el manejo correcto de IDs incrementales y fallos del negocio).

Para ejecutar los tests:
```powershell
.\mvnw.cmd test
```
