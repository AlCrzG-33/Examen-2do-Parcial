# Examen de prueba — Sistema de Biblioteca Universitaria

**Materia:** Arquitectura de Software

**Institución:** CETYS Universidad

**Tipo:** Parcial práctico

**Temas evaluados:** Modelo C4 · Singleton · Factory · Adapter · Builder · Principios SOLID · Clean Architecture



## Caso de estudio

CETYS Universidad necesita un sistema para gestionar préstamos de libros, reservas de salas de estudio y multas a estudiantes. El sistema debe integrarse con tres fuentes externas ya existentes:

- Catálogo CETYS — expone libros vía SOAP con su propio esquema de datos.
- Sistema de Pagos Bancario — tiene su propia API REST con firma diferente a la esperada internamente.
- Directorio Estudiantil Institucional — sistema LDAP de autenticación y datos de alumnos.

Además, toda acción del usuario debe quedar en un único registro de auditoría centralizado.

El rector exige que el sistema sea extensible: en el futuro se agregarán nuevos tipos de usuario (posgrado, externos, profesores) sin tocar el código existente.



## Elementos del sistema

| Elemento | Detalle |
|----------|--------|
| Actores | Estudiante, Bibliotecario, Admin, Sistema bancario |
| Sistemas externos | Catálogo CETYS, Pagos, Directorio Institucional |
| Restricción crítica | Un solo log de auditoría en todo el sistema |
| Requisito de extensibilidad | Nuevos tipos de usuario sin modificar clases existentes |



## Sección 1 — Modelo C4  (30 pts)

### Pregunta 1A — Diagrama de contexto (10 pts)

Dibuja el diagrama de contexto del sistema (C4 nivel 1). Incluye:

- El sistema en el centro con nombre y descripción de una línea.
- Todos los actores humanos con sus roles.
- Los tres sistemas externos. Indica la dirección y el propósito de cada relación.
- Usa notación C4 clara: rectángulos etiquetados con nombre, tipo y descripción breve.

**Nota:** En este nivel no aparecen tecnologías ni componentes internos. La audiencia objetivo es no técnica.

**Respuesta:**
![DiagramaC1.png](Seccion1/DiagramaC1.png)

### Pregunta 1B — Diagrama de contenedores (12 pts)

Expande al nivel 2 (Containers). Descompón el sistema en al menos 4 contenedores (por ejemplo: Web App, API Backend, Base de Datos, Worker de Notificaciones). Para cada contenedor especifica:

- Tecnología propuesta y justificación breve.
- Responsabilidad principal.
- Qué sistemas externos o actores se conectan a él y con qué protocolo.

**Respuesta:**
![DiagramaC2.png](Seccion1/DiagramaC2.png)

### Pregunta 1C — Diagrama de componentes (8 pts)

Selecciona el contenedor API Backend y dibuja su diagrama de componentes (nivel 3). Identifica al menos 5 componentes internos y muestra cómo interactúan entre sí y con los sistemas externos. Incluye al menos un componente que aplique cada patrón cubierto en la sección 2.

**Respuesta:**
![DiagramaC3.png](Seccion1/DiagramaC3.png)

## Sección 2 — Patrones de diseño  (40 pts)

### Pregunta 2A — Singleton · Registro de auditoría (10 pts)

El rector exige que exista un único registro de auditoría en todo el sistema. Implementa la clase AuditoriaLogger usando el patrón Singleton. Tu solución debe:

- Hacer imposible crear más de una instancia. Explica qué tuviste que hacer con el constructor y por qué.
- Exponer el método registrar(evento: String, usuario: String).
- Incluir el diagrama de clases UML resultante.

**Reflexión:**

- ¿qué problema concreto de este sistema resuelve tener una sola instancia?
- ¿Qué pasaría si hubiera dos instancias simultáneas?

**Respuesta:**

**Código:**
[AuditoriaLogger.java](Seccion2/AuditoriaLogger.java)

**UML:**
![AuditoriaLoggerUML.png](Seccion2/AuditoriaLoggerUML.png)

**Reflexión:**
Si existieran dos instancias del logger, cada una mantendría su propia secuencia de eventos en memoria. El log quedaría fragmentado: acciones del módulo de préstamos en un registro, acciones de pagos en otro. Sería imposible reconstruir el orden cronológico real para auditoría, y se perderían eventos si cada instancia escribe en archivos distintos. Con una sola instancia, todas las capas del sistema escriben en el mismo canal serializado, garantizando trazabilidad completa.
### Pregunta 2B — Factory · Creación de usuarios (10 pts)

El sistema debe crear objetos de tipo Usuario (Estudiante, Bibliotecario, Admin) sin que el código cliente conozca las clases concretas. Implementa una FabricaDeUsuarios y:

- Define la interfaz Usuario con métodos comunes.
- Implementa las tres clases concretas.
- Dibuja el diagrama de clases UML con la fábrica y las implementaciones.
- Muestra cómo agregar el tipo Posgrado en el futuro sin modificar el código existente. ¿Qué principio SOLID garantiza esto?

**Respuesta:**

**Código:**
[FabricaDeUsuarios.java](Seccion2/FabricaDeUsuarios.java)

**UML:**
![FabricaDeUsuariosUML.png](Seccion2/FabricaDeUsuariosUML.png)

**Principio SOLID implicado:**
OCP (Open/Closed Principle): el sistema está abierto para extensión (nuevo case en la fábrica + nueva clase) pero cerrado para modificación (ninguna clase existente se toca).
### Pregunta 2C — Adapter · Integración con el Catálogo CETYS (10 pts)

El sistema interno espera una interfaz CatalogoBiblioteca con el método:

**buscarLibro(isbn: String): Libro**

El Catálogo CETYS expone el método:

**consultarObra(codigoCETYS: String, formato: String): ResultadoSOAP**


Con base en lo anterior:

- Crea el adaptador que permita al sistema interno usar el catálogo CETYS sin modificar ninguna de las dos clases.
- Dibuja el diagrama UML con las tres clases involucradas y sus relaciones.

**Reflexión:**

- si mañana CETYS cambia de proveedor de catálogo a uno con una interfaz completamente diferente, ¿cuánto código habría que modificar? ¿Por qué?

**Respuesta:**

**Código:**
[CatalogoBiblioteca.java](Seccion2/CatalogoBiblioteca.java)

**UML:**
![CatalogoBibliotecaUML.png](Seccion2/CatalogoBibliotecaUML.png)

**Reflexión:**
Si CETYS cambia de proveedor, solo se crea un nuevo Adapter que implemente CatalogoBiblioteca apuntando a la nueva API. Las clases LoanComponent, Controller y todo el sistema interno siguen usando la misma interfaz sin tocar una sola línea. Costo de cambio: 1 clase nueva, 0 modificaciones.

### Pregunta 2D — Builder · Solicitudes de préstamo (10 pts)

Una SolicitudPrestamo tiene los siguientes atributos:

| Atributo | Tipo | ¿Obligatorio? | Default |
|----------|------|--------------|---------|
| estudiante | Estudiante | Sí | — |
| libro | Libro | Sí | — |
| fechaDevolucion | Date | Sí | — |
| notasEspeciales | String | No | null |
| renovacionAutomatica | boolean | No | false |
| numRenovaciones | int | No | 1 |

Con base en esto:

- Implementa un SolicitudPrestamoBuilder con métodos encadenables.
- El método construir() debe validar que los campos obligatorios estén presentes antes de crear el objeto.
- Muestra tres ejemplos de uso con distintas combinaciones de atributos opcionales.

**Reflexión:**

- ¿por qué conviene que SolicitudPrestamo sea inmutable una vez construida?
- ¿Qué problemas evitamos?

**Respuesta:**

**Código:**
[SolicitudPrestamo.java](Seccion2/SolicitudPrestamo.java)

**UML:**
![SolicitudPrestamoUML.png](Seccion2/SolicitudPrestamoUML.png)

**Reflexión:**
Una SolicitudPrestamo viaja por múltiples capas: Controller → UseCase → Repository → Logger. Si fuera mutable, cualquier capa podría cambiar la fechaDevolucion o el libro después de que otra capa ya lo procesó, generando inconsistencias en el log de auditoría o en el cobro de fianza. Al ser inmutable, se garantiza que lo que se registró es exactamente lo que se cobró y se guardó, sin condiciones de carrera en entornos multi-hilo.

## Sección 3 — Buenas prácticas y principios SOLID  (20 pts)

### Pregunta 3A — Análisis de violaciones (8 pts)

Se te entrega el siguiente diseño problemático. La clase GestorBiblioteca contiene los métodos:

- prestarLibro()
- devolverLibro()
- registrarMulta()
- enviarEmailNotificacion()
- generarReportePDF()
- autenticarUsuario()
- consultarCatalogoCETYS()

Con base en lo anterior:

- Identifica qué principios SOLID viola esta clase y explica por qué en cada caso.
- Propón una refactorización: divide la clase en las entidades correctas. Dibuja el diagrama de clases resultante.
- ¿Cómo se relaciona esta refactorización con la Dependency Rule de Clean Architecture?

**Respuesta:**

**Violaciones identificadas**

| Principio | Violación en GestorBiblioteca |
|----------|-------------------------------|
| SRP (Single Responsibility Principle) | 7 responsabilidades distintas en una sola clase: préstamos, multas, email, PDF, autenticación, catálogo. Cada una tiene razones de cambio independientes. |
| OCP (Open/Closed Principle) | Agregar un nuevo canal de notificación (ej. SMS) obliga a modificar `enviarEmailNotificacion()` dentro de la misma clase. |
| LSP (Liskov Substitution Principle) | No aplica directamente aquí (no hay herencia involucrada). |
| ISP (Interface Segregation Principle) | Un Estudiante que solo presta libros carga con métodos como `generarReportePDF()` o `autenticarUsuario()` que nunca necesita. |
| DIP (Dependency Inversion Principle) | La clase depende directamente de implementaciones concretas: servidor SMTP, generador PDF, cliente LDAP, SOAP del catálogo, en lugar de depender de abstracciones. |

**Refactorización propuesta:**
![Refactorizacion_propuesta.png](Seccion3/Refactorizacion_propuesta.png)

**Relación con la Dependency Rule de Clean Architecture**

Cada clase ahora depende de abstracciones (interfaces), no de implementaciones concretas. Las interfaces residen en la capa de dominio; las implementaciones en la capa de infraestructura. Esto cumple exactamente la Dependency Rule: las dependencias solo apuntan hacia adentro (hacia el dominio), nunca hacia afuera (hacia frameworks o detalles técnicos).

### Pregunta 3B — Diseño de la capa de Use Cases (12 pts)

Siguiendo Clean Architecture, el caso de uso "Registrar préstamo" debe ser independiente de la base de datos y del framework web.

- Define la interfaz del repositorio RepositorioPrestamos y ubícala en la capa arquitectónica correcta. Justifica la ubicación.
- Implementa la clase RegistrarPrestamoUseCase que use esa interfaz (no la implementación concreta).
- Explica cómo la Dependency Rule garantiza que cambiar de MySQL a MongoDB no requiera tocar el use case.
- ¿Qué patrón de los estudiados en clase aparece implícitamente en este diseño?

**Respuesta:**

**Código:**
[RegistrarPrestamoUseCase.java](Seccion3/RegistrarPrestamoUseCase.java)

**UML:**
![RegistrarPrestamoUseCase_UML.png](Seccion3/RegistrarPrestamoUseCase_UML.png)

**Justificación de ubicación**

RepositorioPrestamos vive en la capa Domain porque es una regla de negocio: el sistema necesita persistir préstamos. Cómo se persisten (MySQL, MongoDB, archivo) es un detalle de infraestructura. Al invertir la dependencia, el UseCase referencia la abstracción del dominio; la infraestructura referencia al dominio para implementarla. Las flechas de dependencia nunca salen del dominio hacia afuera.
Patrón implícito: Repository Pattern — encapsula toda la lógica de acceso a datos detrás de una interfaz de colección, haciendo que el dominio sea agnóstico al mecanismo de persistencia.

## Sección 4 — Integración y síntesis  (10 pts)

### Pregunta 4 — Flujo completo (10 pts)

Traza el flujo completo de la operación:

"Un estudiante solicita un préstamo y el sistema cobra la fianza al Sistema de Pagos Bancario."

Tu respuesta debe:

- Mostrar qué clases o componentes participan en orden cronológico. Puedes usar un diagrama de secuencia simplificado.
- Señalar en qué punto del flujo actúa cada uno de los 4 patrones estudiados.
- Indicar en qué nivel C4 "vive" cada interacción del flujo.
- Identificar una decisión arquitectónica que tomaste y justificar por qué es la correcta.

Esta pregunta evalúa que todos los conceptos funcionen en conjunto, no de forma aislada. No hay una única respuesta correcta si la justificación es sólida.

**Respuesta:**

**Diagrama de secuencia:**
![Flujo_CompletoS4.png](Seccion4/Flujo_CompletoS4.png)

**Dónde actúa cada patrón en el flujo**

| Paso | Patrón | Función concreta |
|------|--------|------------------|
| Login | Factory | Crea el objeto Estudiante correcto según tipo de usuario retornado por LDAP |
| Búsqueda de libro | Adapter (Catálogo) | Traduce `buscarLibro(isbn)` → `consultarObra(codigoCETYS, "JSON")` sin modificar ninguna de las dos clases |
| Confirmación del préstamo | Builder | Construye `SolicitudPrestamo` con campos obligatorios validados y opcionales con defaults, resultando en un objeto inmutable |
| Cobro de fianza | Adapter (Pagos) | Traduce la interfaz interna de pagos al contrato REST del banco externo |
| Log en cada paso | Singleton | `AuditoriaLogger.getInstancia()` garantiza un único registro centralizado para login, disponibilidad, préstamo y cobro |

**Nivel C4 de cada interacción**

| Interacción | Nivel C4 |
|------------|----------|
| Estudiante ↔ Mobile App | C1 — Contexto (actor → sistema) |
| Mobile App ↔ API Backend | C2 — Contenedores |
| Controller ↔ LoanComponent ↔ Adapters | C3 — Componentes |
| Repository ↔ MySQL | C2 → C3 (contenedor DB accedido desde componente) |
| API Backend ↔ CatálogoCETYS / SistemaPagos | C1/C2 (sistema externo en contexto, protocolo en contenedores) |

**Decisión arquitectónica justificada**

Los Adapters son componentes de traducción, no servicios con ciclo de vida propio ni carga independiente. Aislarlos como contenedores añadiría latencia de red, complejidad de despliegue y puntos de falla innecesarios para lo que es esencialmente mapeo de datos. Al residir como componentes dentro del Backend, se benefician del mismo contexto transaccional, del mismo pool de conexiones y pueden ser reemplazados sin afectar el contrato del sistema. Si en el futuro un adaptador requiriera escalado independiente (ej. miles de consultas SOAP), la arquitectura permite extraerlo a un microservicio sin modificar ninguna interfaz interna, gracias al principio OCP y a que el sistema interno solo conoce CatalogoBiblioteca, no la implementación concreta.

## Distribución de puntaje

| Sección | Tema | Puntos |
|--------|------|--------|
| 1 | Modelo C4 (1A + 1B + 1C) | 30 |
| 2 | Patrones de diseño (4 × 10) | 40 |
| 3 | SOLID + Clean Architecture | 20 |
| 4 | Síntesis integradora | 10 |
|  | Total | 100 |