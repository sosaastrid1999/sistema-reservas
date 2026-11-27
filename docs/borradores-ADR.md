# Borradores de ADR (copiar al documento final y ajustar a su sistema)

## ADR 001: Selección de la arquitectura principal
- **Contexto:** Prototipo con reglas de negocio claras (disponibilidad, aprobación), equipo de 3 personas y una semana.
- **Decisión:** Arquitectura en capas (presentación, aplicación, dominio, infraestructura), con dependencias hacia el dominio.
- **Alternativas:** Clean Architecture y Hexagonal (más puertos y adaptadores, más clases y más tiempo para un prototipo).
- **Positivas:** Fácil de explicar y de mapear a paquetes; permite cambiar la persistencia sin tocar la lógica.
- **Negativas:** Menos aislamiento que Hexagonal; riesgo de que la capa de aplicación crezca.
- **Estado:** Aceptada.

## ADR 002: Estrategia de persistencia y Repository
- **Contexto:** Se permite persistencia simulada; el tiempo es corto y las pruebas deben ser rápidas y repetibles.
- **Decisión:** Interfaces Repository en `repository/` e implementaciones en memoria en `infrastructure/memory/`.
- **Alternativas:** H2 o SQLite con JDBC; Spring Data JPA.
- **Positivas:** Pruebas sin configuración; migrar a BD solo exige nuevas implementaciones de las mismas interfaces.
- **Negativas:** Los datos se pierden al cerrar; no hay transacciones reales.
- **Estado:** Aceptada (la migración a BD es la fase 2 de la hoja de ruta).

## ADR 003: Selección de patrones GoF
- **Contexto:** Se exigen mínimo 2 patrones de categorías distintas, justificados.
- **Decisión:** Observer (comportamiento) para propagar cambios de estado; Factory Method (creacional) para crear notificaciones según el estado.
- **Alternativas:** Strategy (políticas de prioridad), Facade (proceso de reserva), Builder (reportes).
- **Positivas:** `ReservaCommandService` no conoce las notificaciones; agregar un tipo de notificación no modifica código existente.
- **Negativas:** Más clases e indirección para un caso simple.
- **Estado:** Aceptada.

## ADR 004: Separación entre comandos y consultas
- **Contexto:** Las escrituras exigen validaciones y efectos (historial, eventos); las lecturas solo filtran y agregan.
- **Decisión:** `application/command` y `application/query` con servicios distintos. Sin bus de comandos.
- **Alternativas:** Un único servicio por entidad; CQRS completo con modelos de lectura separados.
- **Positivas:** Responsabilidades claras; los reportes no pueden alterar el estado.
- **Negativas:** Más clases; los dos lados comparten los mismos repositorios.
- **Estado:** Aceptada.

## ADR 005: Estrategia para evitar conflictos de reservas
- **Contexto:** No pueden aprobarse dos reservas del mismo recurso con horarios que se cruzan; las consecutivas sí son válidas.
- **Decisión:** Validar en `aprobar` contra las reservas APROBADAS del recurso con `inicio < finOtra && fin > inicioOtra`, con métodos `synchronized` para evitar aprobaciones simultáneas.
- **Alternativas:** Validar al crear; restricción en la BD (exclusion constraint); bloqueo optimista.
- **Positivas:** Las solicitudes pendientes pueden cruzarse sin bloquear; solo las aprobadas son definitivas.
- **Negativas:** `synchronized` solo protege dentro de una JVM; en un despliegue con varias instancias se necesitará una restricción en la BD.
- **Estado:** Aceptada.
