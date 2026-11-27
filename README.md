# Sistema de Gestión de Recursos y Reservas (prototipo)

Prototipo de consola en **Java 17** para reservar recursos compartidos de una organización (salas, laboratorios, equipos…).
Proyecto final de *Arquitectura de Software Empresarial*. **Renombre el sistema** y adapte `TipoRecurso` a su organización.

## Cómo ejecutarlo

Requisitos: JDK 17 o superior. Maven es opcional.

```bash
# Con Maven
mvn test                 # ejecuta las pruebas (JUnit 5)
mvn compile exec:java    # ejecuta la demostración de consola

# Sin Maven
mkdir out && javac -encoding UTF-8 -d out $(find src/main -name '*.java')
java -cp out com.reservas.Main
```

## Arquitectura: en capas, con CQRS básico

```
com.reservas
├── Main.java                      Presentación: demostración de consola
├── config/Contenedor.java         Raíz de composición: único lugar con "new" de implementaciones (DI)
├── application/
│   ├── command/                   CQRS escritura: Registrar*, CrearReserva, Aprobar, Rechazar, Cancelar
│   ├── query/                     CQRS lectura: consultas y 4 reportes
│   ├── security/                  PoliticaPermisos: matriz rol → operaciones
│   ├── event/                     Observer: PublicadorEventosReserva, ReservaObserver
│   └── notification/              Factory Method: NotificadorReserva y subclases
├── domain/                        Entidades, enums y excepciones de negocio (sin dependencias hacia afuera)
├── repository/                    Interfaces Repository
└── infrastructure/memory/         Implementaciones en memoria (se reemplazan por JDBC sin tocar lo demás)
```

Regla de dependencias: `presentación → aplicación → dominio ← infraestructura`. Los servicios solo conocen **interfaces** de repositorio.

## Dónde está cada patrón

| Patrón | Dónde | Para qué |
|---|---|---|
| Repository | `repository/`, `infrastructure/memory/` | Separa la lógica de negocio del almacenamiento |
| Dependency Injection | `config/Contenedor`, constructores de los servicios | Los servicios reciben sus dependencias y no crean implementaciones |
| CQRS básico | `application/command` vs `application/query` | Separa operaciones que modifican de las que consultan |
| **Observer** (GoF, comportamiento) | `application/event/`, `NotificacionObserver` | Avisar los cambios de estado sin acoplar el servicio a las notificaciones |
| **Factory Method** (GoF, creacional) | `application/notification/NotificadorReserva` y subclases | Cada estado crea su propio tipo de notificación |

## Dónde está cada regla de negocio

| Regla | Clase y método |
|---|---|
| RN-01 usuario y recurso existentes | `ReservaCommandService.crear`, constructor de `Reserva` |
| RN-02 fin posterior al inicio | Constructor de `Reserva` |
| RN-03 recurso inactivo o en mantenimiento | `ReservaCommandService.crear` y `aprobar` |
| RN-04 conflicto de horarios | `ReservaCommandService.aprobar` + `Reserva.solapaCon` |
| RN-05 solo autorizados aprueban o rechazan | `PoliticaPermisos.autorizar` |
| RN-06 solicitante ve solo lo suyo | `ReservaQueryService.consultarPorUsuario` |
| RN-07 cancelada no se aprueba | `ReservaCommandService.aprobar` |
| RN-08 historial de cada cambio | `ReservaCommandService.cambiarEstado` (único punto de cambio) |
| RN-09 notificaciones | `NotificacionObserver` |
| RN-10 reportes con datos reales | `ReporteQueryService` |

Detalle de decisión: el intervalo `[inicio, fin)` es semiabierto, así que 8-10 y 10-12 **no** chocan, pero 8-10 y 9-11 sí.

## Pruebas

`src/test/java/com/reservas/PruebasObligatoriasTest.java` contiene P-01 a P-10 del enunciado más 6 escenarios adicionales (16 en total).
Cada una tiene `@DisplayName` con su identificador; úselos para llenar la tabla del documento (sección 17).

## Qué NO está hecho (y debe decirse en la sustentación)

- Persistencia real: hoy es en memoria. El paso siguiente es una BD con JDBC o Spring Data (ver ADR 002).
- Autenticación con contraseña: el actor se identifica por su id.
- Estado FINALIZADA: existe en el enum pero no hay proceso que finalice reservas vencidas. Pueden agregar un comando `FinalizarReservasVencidas`.
- Interfaz interactiva: `Main` ejecuta un escenario fijo. Pueden agregar un menú con `Scanner`.

## Reparto del equipo

| Persona | Código que posee | Pruebas |
|---|---|---|
| A: Núcleo de reservas | `Reserva`, `HistorialReserva`, `ReservaCommandService`, `PublicadorEventosReserva` | P-03, 04, 05, 06, 07, 09 |
| B: Usuarios, recursos y notificaciones | `Usuario`, `Recurso`, `PoliticaPermisos`, `*CommandService` de usuario y recurso, `application/notification` | P-01, 02, 08 |
| C: Consultas, reportes e integración | `application/query`, `Contenedor`, `Main`, README | P-10 e integración |

## Diagramas

En `docs/diagramas/` hay un archivo `.mmd` (editable, sintaxis Mermaid) y un `.png` por cada diagrama: casos de uso, clases (dominio y aplicación),
secuencias de crear y aprobar, entidad–relación, C4 (contexto, contenedores, componentes) y despliegue.
Si cambian el código, actualicen el `.mmd` y regeneren el PNG en https://mermaid.live
