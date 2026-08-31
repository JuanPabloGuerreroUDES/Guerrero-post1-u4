# Post-contenido — Unidad 4: Patrones de Comportamiento en ComprasUDES

## Descripción

Repositorio del post-contenido de la Unidad 4 de Patrones de Diseño de
Software. Un único proyecto Spring Boot (`compras-comportamiento`) que
resuelve cuatro necesidades reales del backend de ComprasUDES, el
sistema interno de solicitudes de compra corporativas: aprobación por
niveles jerárquicos, ejecución reversible de solicitudes aprobadas,
notificaciones ante cambios de estado y reglas de transición según el
estado actual de la solicitud.

## Estructura del proyecto

```
src/main/java/com/universidad/compras/
├── ComprasApp.java
├── modelo/          Solicitud (dado, compartido por las 4 necesidades)
├── aprobacion/       Necesidad 1 — Chain of Responsibility
├── ejecucion/        Necesidad 2 — Command
├── notificacion/     Necesidad 3 — Observer
└── estado/           Necesidad 4 — State
```

## Cómo ejecutar

```bash
mvn clean package
mvn spring-boot:run
mvn test
```

El endpoint `POST /api/solicitudes/evaluar` recibe una `Solicitud` en el
cuerpo y devuelve un `ResultadoAprobacion` (200 si fue aprobada, 422 si
fue rechazada).

## Decisiones de diseño

### Necesidad 1 — Aprobación por niveles jerárquicos

**Patrón aplicado: Chain of Responsibility.**

El síntoma de diseño es que una `Solicitud` debe recorrer una secuencia
de decisores independientes —`SupervisorArea`, `GerenteArea`,
`DirectorFinanciero` y, condicionalmente, `RevisorCumplimientoNormativo`—
donde cada uno decide, con el monto (o la categoría), si tiene autoridad
para resolverla o si debe delegarla al siguiente. `NivelAprobacionBase`
encapsula ese enlace (`setSiguiente`) y el flujo "resuelvo o delego";
`ServicioAprobacionCadena` arma el orden concreto en su constructor.
`ControladorSolicitudes` (dado, no modificado) solo conoce el contrato
`ServicioAprobacion` — no sabe cuántos niveles existen, en qué orden se
consultan, ni que existe un nivel adicional para solicitudes
internacionales. Agregar `RevisorCumplimientoNormativo` antes de los
niveles por monto fue, en consecuencia, insertar un eslabón más en la
cadena del constructor, sin tocar `ControladorSolicitudes` ni los demás
niveles.

**Alternativa descartada: Command.** Command encapsula una *operación*
como objeto para poder invocarla, encolarla o deshacerla más tarde; no
modela una *petición que avanza* preguntando en cada parada si el
receptor tiene autoridad para resolverla. Aquí no hay una operación
única a ejecutar y revertir: hay una cadena de decisores evaluando la
misma solicitud hasta que uno de ellos la resuelve. Forzar Command
obligaría a que un único objeto "supiera" de antemano a qué nivel
corresponde el monto —recreando el `if/else` disperso que la cadena
evita— en vez de dejar que cada nivel decida por sí mismo y de forma
aislada.

### Necesidad 2 — Ejecución reversible de solicitudes

**Patrón aplicado: Command.**

Aquí el síntoma es distinto: no hay ningún decisor evaluando condiciones
para decidir si delega o resuelve una petición entrante. Hay dos
operaciones discretas —reservar presupuesto y generar la orden de
compra— que el equipo de Compras (un mismo actor) decide ejecutar y,
eventualmente, deshacer de forma independiente. `OperacionEjecucion`
encapsula cada operación como un objeto con `ejecutar()`/`deshacer()`;
`ReservarPresupuestoCommand` y `GenerarOrdenCompraCommand` envuelven a
`PresupuestoService` y `OrdenCompraService` (dados, no modificados) y
guardan el estado necesario para revertirse a sí mismos sin afectar al
otro comando. `EjecutorSolicitud` mantiene, por solicitud, una `List`
ordenada con **todas** las operaciones ejecutadas —no solo la última—,
de modo que `historial(Solicitud)` permite inspeccionar cualquiera de
ellas después, mientras que `deshacerUltima(Solicitud)` solo revierte la
más reciente sin tocar las anteriores.

**Alternativa descartada: Chain of Responsibility.** Encaminar estas dos
operaciones por una cadena de decisores no resolvería nada: no hay
ninguna condición sobre la cual "delegar" una reserva de presupuesto a
otro nivel, ni una jerarquía de quién tiene autoridad para generarla.
Además, Chain of Responsibility no tiene noción de deshacer ni de
historial — un nivel de la cadena resuelve o delega, pero no encapsula
una acción reversible con estado propio para revertirse. El problema
de la Necesidad 2 es "una operación reversible que alguien ejecuta y
puede revertir después", no "una petición que avanza hasta que alguien
la resuelve" (Necesidad 1).

### Necesidad 3 — Notificaciones ante cambio de estado

**Patrón aplicado: Observer.**

El comportamiento que cambia aquí no es el de la propia `Solicitud`,
sino el de módulos completamente externos y ajenos a ella —correo,
tablero de contabilidad, auditoría— que deben *reaccionar* cuando la
solicitud ya cambió de estado. `ObservadorEstadoSolicitud` es el
contrato de esas reacciones; `NotificadorCorreo`, `NotificadorDashboard`
y `NotificadorAuditoria` lo implementan usando `ClientesNotificacion`
(dado, no modificado) tal cual. `NotificadorCambioEstado` es el sujeto:
mantiene la lista de observadores y los dispara a todos con
`notificar(Solicitud, estadoAnterior)`. Los puntos donde el estado
realmente cambia —`ServicioAprobacionCadena.evaluar()` (Necesidad 1) y
`EjecutorSolicitud.ejecutarReservaYOrden()` (Necesidad 2)— solo conocen
`NotificadorCambioEstado`, nunca a los tres observadores concretos.
`NotificacionEstadoTest.agregarUnCuartoSuscriptorDePruebaNoRequiereModificarElMecanismo`
registra un cuarto observador de prueba (una lambda que captura la
transición) sin modificar `NotificadorCambioEstado` ni el punto de
disparo, demostrando que agregar una cuarta reacción futura (por
ejemplo, un canal interno del área) sería igual de simple.

**Por qué no sirve aquí el patrón de la Necesidad 4 (State):** State
decide el comportamiento *propio* de un objeto según en qué estado se
encuentra —qué operaciones puede realizar *sobre sí mismo*—. Aquí la
`Solicitud` no decide nada: ya cambió de estado, y son objetos ajenos a
ella quienes deben enterarse y actuar. Modelar esto con State
significaría que `NotificadorCorreo`/`Dashboard`/`Auditoria` fueran
"estados" de la solicitud, lo cual no tiene sentido: no son formas
mutuamente excluyentes de comportarse la solicitud, son reacciones que
ocurren **todas a la vez**, disparadas por un objeto ajeno a ella.

### Necesidad 4 — Reglas de transición según el estado

**Patrón aplicado: State.**

Las reglas de qué operaciones son válidas en cada momento —aprobar,
rechazar, ejecutar, cancelar— dependían de `if/else` repetidos sobre
`getEstado()` en varios métodos (ver el fragmento dado en el
enunciado). En vez de eso, `EstadoSolicitud` representa el estado
actual como un objeto (`EstadoPendiente`, `EstadoEnAprobacion`,
`EstadoAprobada`, `EstadoRechazada`, `EstadoEjecutada`,
`EstadoCancelada`); `EstadoSolicitudBase` rechaza por defecto las
cuatro operaciones, y cada subclase concreta sobrescribe únicamente las
que sí puede resolver, transicionando al nuevo estado con
`ContextoSolicitud.transicionar(...)`. `ContextoSolicitud` recalcula el
estado activo en cada llamada leyendo `Solicitud.getEstado()`, así que
agregar un estado nuevo (por ejemplo, `EN_ESPERA_PROVEEDOR` el próximo
semestre) es agregar una clase nueva y una entrada al mapa de
`ContextoSolicitud`, sin tocar ningún `if/else` disperso en los métodos
existentes.

**Por qué se descartó Strategy (visto en la guía, con parecido
estructural):** en Strategy, un cliente externo *elige e inyecta*
explícitamente el comportamiento activo desde afuera (p. ej., un
carrito que activa la estrategia de descuento que desea usar en ese
momento) — las estrategias son intercambiables entre sí pero
independientes, y ninguna decide transicionar a otra. Aquí no hay un
cliente externo seleccionando qué comportamiento usar en cada llamada:
es la propia `Solicitud`, a través de `ContextoSolicitud`, la que
determina qué operaciones son válidas *según en qué estado se
encuentra en ese instante de su historia*, y que además debe poder
transicionar de un estado a otro como parte de resolver la operación
(`EstadoPendiente.aprobar()` deja a la solicitud en `EstadoAprobada`,
por ejemplo). Un conjunto de estrategias independientes entre sí no
hace eso por su cuenta: no hay ninguna estrategia de descuento que, al
aplicarse, decida que la siguiente vez debe usarse otra estrategia
distinta. Esa transición autónoma es exactamente lo que State agrega
sobre Strategy y lo que este problema exige.

### Reflexión — otros tres patrones (no rubricada)

1. **Recorrido de solicitudes de un centro de costo sin exponer su
   almacenamiento interno:** encaja **Iterator** — expone una forma
   uniforme de recorrer la colección (`hasNext()`/`next()`) sin que el
   cliente sepa si por dentro es una `List`, un `Map` o cualquier otra
   estructura.
2. **Comprobantes con el mismo esqueleto de impresión pero cuerpos
   distintos:** encaja **Template Method** — una clase abstracta fija el
   algoritmo general (encabezado → cuerpo → pie) y cada subclase
   (orden de compra, comprobante de reserva, acta de rechazo)
   sobrescribe solo el paso que llena el cuerpo.
3. **Snapshots completos y restaurables del estado de una solicitud,
   sin que el código que los guarda conozca los detalles internos de
   `Solicitud`:** el patrón más cercano es **Memento** — un objeto
   opaco que captura el estado interno de `Solicitud` en un instante
   dado y permite restaurarlo después, sin exponer su estructura. Se
   diferencia del `Command`/undo ya construido en la Necesidad 2 en que
   el `Command` deshace **una operación puntual** revirtiendo la acción
   que la causó (liberar presupuesto, cancelar una orden), mientras que
   Memento restaura **una fotografía completa** del objeto en cualquier
   punto arbitrario de su historia, independientemente de qué secuencia
   de operaciones lo llevó hasta ahí.

## Herramientas utilizadas

- Java 17, Spring Boot 3.2, Apache Maven, JUnit 5
- Visual Studio Code, Git, GitHub

## Conclusiones

Distinguir Chain of Responsibility de Command fue el punto más
revelador del laboratorio: ambos "pasan" un objeto de mano en mano,
pero uno modela una petición que busca quién tiene autoridad para
resolverla y el otro encapsula una acción que alguien ya decidió
ejecutar y podría revertir. Algo similar ocurrió entre Observer y
State: los dos reaccionan a cambios, pero Observer coordina reacciones
*externas* a un evento ya ocurrido, mientras que State define el
comportamiento *propio* de un objeto según su condición interna. La
comparación más sutil fue State contra Strategy, porque ambos delegan
comportamiento en un objeto intercambiable con la misma forma de
interfaz; la diferencia real está en quién decide el cambio (un cliente
externo en Strategy, el propio objeto en State) y en si ese objeto
transiciona de un comportamiento a otro como parte de resolver la
operación. En los cuatro casos, la señal más confiable para elegir el
patrón correcto no fue la forma del código sino qué actor toma la
decisión y qué relación tiene esa decisión con el tiempo: si delega
hacia adelante, si revierte hacia atrás, si reacciona a algo que ya
pasó, o si redefine su propio comportamiento futuro.
