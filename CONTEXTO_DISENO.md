# CONTEXTO_DISENO.md — TPI DSI (UTN) — Grupo 8
## Caso de Uso 28: Registrar recepción de bolsín (Rediseño con Patrón State)

---

## 1. Stack Tecnológico y Arquitectura
- **Backend (`Grupo8-back`):** Java + Spring Boot + Spring Data JPA (Hibernate).
- **Base de Datos:** PostgreSQL ejecutado en Docker.
- **Frontend (`Grupo8-front`):** React + TypeScript (SPA Web).
- **Arquitectura en capas:**
  - `«boundary»`: Interfaz React (`PantallaRegBolsin`) + Controlador REST fino que solo recibe/devuelve DTOs y delega en `GestorRegBolsin`.
  - `«control»`: `GestorRegBolsin` (`@Service`), orquesta el caso de uso y la transacción (`@Transactional`).
  - `«entity»` y `«state»`: Modelo de dominio puro (sin lógica de BD ni repositorios inyectados).
  - Capa de persistencia: Interfaces `Repository` de Spring Data JPA (fabricación pura, desacopladas de las entidades, respetando SRP y DIP).

---

## 2. Reglas Estrictas (PROHIBICIONES ANTI-ATAJOS)
1. **PROHIBIDO usar `enum` o estructuras `if` / `switch` por nombre de estado** para decidir transiciones o comportamiento en `GestorRegBolsin`, `Bolsin`, `Remito` o `Documentacion`. Todo debe resolverse mediante herencia real de `Estado`, delegación y polimorfismo (`@Override`).
2. **PROHIBIDO renombrar las clases o métodos acordados en los diagramas.** Respetar exactamente: `GestorRegBolsin`, `Bolsin`, `CambioEstadoBolsin`, `Remito`, `DetalleRemito`, `Documentacion`, `CambioEstadoDoc`, `Estado`, `Empleado`, `ComisionMedica`, `TipoDocumento`, `Usuario`, `Sesion`.
3. **PROHIBIDO acoplar entidades o estados a la persistencia.** Ninguna clase `«entity»` o `«state»` puede inyectar `Repository` ni contener SQL/JDBC. Solo `GestorRegBolsin` interactúa con los repositorios.
4. **NO eliminar el puntero directo `estado` ni las colecciones históricas.** Tanto `Bolsin` como `Documentacion` deben mantener su referencia directa `estado: Estado` (para delegar) y su historial (`cambioEstado` / `cambioEstadoDoc`) con el empleado responsable (`responsableCE`).
5. **NO persistir clases transitorias.** `PantallaRegBolsin` y `GestorRegBolsin` no llevan `@Entity`.

---

## 3. Estructura del Patrón State (Opción B — Superclase Abstracta Única `Estado`)

### 3.1 Superclase Abstracta `Estado`
- Mapeo JPA obligatorio:
  - `@Entity`, `@Table(name = "estado")`
  - `@Inheritance(strategy = InheritanceType.SINGLE_TABLE)`
  - `@DiscriminatorColumn(name = "tipo_estado", discriminatorType = DiscriminatorType.STRING)`
- Atributos: `id: Long`, `ambito: String`, `descripcion: String`, `nombre: String`.
- Métodos polimórficos públicos con comportamiento por defecto (lanzan `UnsupportedOperationException` en `void` y retornan `false` en `boolean`):
  - `+ recibirEnCMDestino(LocalDateTime fechaHoraActual, Empleado empleado, Bolsin bolsin, List<CambioEstadoBolsin> cambioEstadoBolsin, List<Remito> remitos): void`
  - `+ marcarRecibidoYAceptado(Remito remito): void`
  - `+ marcarRecibidaYAceptada(LocalDateTime fechaHoraActual, Empleado empleado, Documentacion doc, List<CambioEstadoDoc> cambioEstadoDoc): void`
  - `+ esEnviado(): boolean`

### 3.2 Subclases Concretas (`«state»`, todas con `@Entity` y `@DiscriminatorValue(...)`)
**Ámbito Bolsín (`ambito = "Bolsin"`):**
- `Enviado` (`@DiscriminatorValue("ENVIADO")`):
  - Redefine `+ esEnviado(): boolean` -> `true`.
  - Redefine `+ recibirEnCMDestino(...)` ejecutando estrictamente el orden del diagrama de secuencia (ver sección 4).
  - Métodos privados auxiliares: `- buscarCambioEstadoActual(...)`, `- crearEstado(): RecibidoEnCMDestino`, `- crearCambioEstado(...)`, `- asignarEstadoRemito(...)`, `- asignarEstadoDocumentacion(...)`.
- `RecibidoEnCMDestino` (`@DiscriminatorValue("RECIBIDO_EN_CM_DESTINO")`).
- Otras clases del ciclo de vida (si existen en BD): `CreadoBolsin`, `Cerrado`, `DeBajaBolsin`.

**Ámbito Remito (`ambito = "Remito"`):**
- `EnBolsinEnviadoRemito` (`@DiscriminatorValue("EN_BOLSIN_ENVIADO_REMITO")`):
  - Redefine `+ marcarRecibidoYAceptado(Remito remito): void` llamando a `- crearEstado(): RecibidoYAceptado` y `remito.setEstado(nuevoEstado)`.
- `RecibidoYAceptado` (`@DiscriminatorValue("RECIBIDO_Y_ACEPTADO")`).
- Otras clases del ciclo de vida: `CreadoRemito`, `EnBolsinSalienteRemito`, `RecibidoYAceptadoParcial`, `Cancelado`.

**Ámbito Documentación (`ambito = "Documentacion"`):**
- `EnBolsinEnviadoDoc` (`@DiscriminatorValue("EN_BOLSIN_ENVIADO_DOC")`):
  - Redefine `+ marcarRecibidaYAceptada(...)` con sus privados `- buscarCambioEstadoActual(...)`, `- crearEstado(): RecibidaYAceptada`, `- crearCambioEstado(...)`.
- `RecibidaYAceptada` (`@DiscriminatorValue("RECIBIDA_Y_ACEPTADA")`).
- Otras clases del ciclo de vida: `Registrada`, `EnRemito`, `EnBolsinSalienteDoc`, `NoRecibida`, `RecibidaYRechazada`, `ParaRedirigir`, `DeBajaDoc`.

---

## 4. Entidades y Dinámica Exacta del Escenario Principal (CU 28 — Opción 1)

### 4.1 Entidades Principales
- **`Bolsin`:** `numeroBolsin: Integer`, `numeroPrecinto: Integer`, `peso: Float`, `fecha: LocalDate`, `origen: ComisionMedica`, `destino: ComisionMedica`, `estado: Estado`, `remito: List<Remito>`, `cambioEstado: List<CambioEstadoBolsin>`.
  - `+ recibirEnCMDestino(fechaHoraActual, empleado)` -> delega en `this.estado.recibirEnCMDestino(fechaHoraActual, empleado, this, this.cambioEstado, this.remito)`.
  - `+ setEstado(Estado estado)` y `+ setCambioEstado(CambioEstadoBolsin cambio)`.
- **`CambioEstadoBolsin`:** `fechaHoraInicio: LocalDateTime`, `fechaHoraFin: LocalDateTime`, `estado: Estado`, `responsableCE: Empleado`.
  - Constructor `(fechaHoraActual, empleado, estado)` con `fechaHoraFin = null`.
  - `+ sosActual(): boolean` (`this.fechaHoraFin == null`) y `+ setFechaHoraFin(LocalDateTime)`.
- **`Remito`:** `numero: Integer`, `fecha: LocalDateTime`, `estado: Estado`, `detalleRemito: List<DetalleRemito>`.
  - `+ marcarRecibidoYAceptado()` -> delega en `this.estado.marcarRecibidoYAceptado(this)`.
  - `+ setEstado(Estado estado)`.
  - `+ actualizarEstadoDoc(fechaHoraActual, empleado)` -> itera `detalleRemito` y llama `detalle.actualizarEstadoDoc(fechaHoraActual, empleado)`.
- **`DetalleRemito`:** `areaCMCDestino: String`, `documentacion: Documentacion`.
  - `+ actualizarEstadoDoc(fechaHoraActual, empleado)` -> llama `this.documentacion.marcarRecibidaYAceptada(fechaHoraActual, empleado)`.
- **`Documentacion`:** `asunto: String`, `fechaPase: LocalDate`, `numero: Integer`, `estado: Estado`, `cambioEstadoDoc: List<CambioEstadoDoc>`.
  - `+ marcarRecibidaYAceptada(fechaHoraActual, empleado)` -> delega en `this.estado.marcarRecibidaYAceptada(fechaHoraActual, empleado, this, this.cambioEstadoDoc)`.
  - `+ setEstado(Estado estado)` y `+ setCambioEstado(CambioEstadoDoc cambio)`.
- **`CambioEstadoDoc`:** `fechaHoraInicio: LocalDateTime`, `fechaHoraFin: LocalDateTime`, `estado: Estado`, `responsableCE: Empleado`.
  - Constructor `(fechaHoraActual, empleado, estado)` con `fechaHoraFin = null`.
  - `+ sosActual(): boolean` y `+ setFechaHoraFin(LocalDateTime)`.

### 4.2 Orden Obligatorio dentro de `Enviado.recibirEnCMDestino(...)`
1. Localizar `actual: CambioEstadoBolsin` mediante `buscarCambioEstadoActual(cambioEstadoBolsin)` (`sosActual() == true`) y cerrarlo con `actual.setFechaHoraFin(fechaHoraActual)`.
2. Instanciar `nuevoEstado = crearEstado()` (`new RecibidoEnCMDestino()`).
3. Instanciar `nuevoCE = crearCambioEstado(fechaHoraActual, empleado, nuevoEstado)` (`new CambioEstadoBolsin(...)`).
4. Ejecutar `asignarEstadoRemito(remitos)` -> por cada `Remito`, llamar `remito.marcarRecibidoYAceptado()`.
5. Ejecutar `asignarEstadoDocumentacion(remitos, fechaHoraActual, empleado)` -> por cada `Remito`, llamar `remito.actualizarEstadoDoc(fechaHoraActual, empleado)` (que propaga a `DetalleRemito` -> `Documentacion` -> `EnBolsinEnviadoDoc`, cerrando `actual: CambioEstadoDoc`, creando `RecibidaYAceptada` y `nuevo: CambioEstadoDoc`, y seteando estado e historial en `Documentacion`).
6. **Recién al finalizar toda la cascada**, actualizar el bolsín: `bolsin.setEstado(nuevoEstado)` y `bolsin.setCambioEstado(nuevoCE)`.

### 4.3 Reglas de Persistencia JPA / Hibernate
- En todas las relaciones `@ManyToOne` hacia `Estado` (`Bolsin`, `CambioEstadoBolsin`, `Remito`, `Documentacion`, `CambioEstadoDoc`): usar `fetch = FetchType.EAGER` y `cascade = {CascadeType.PERSIST, CascadeType.MERGE}` para que Hibernate materialice siempre la subclase concreta real y persista las instancias nuevas sin `TransientPropertyValueException`.
- En `@OneToMany` de `Bolsin.cambioEstado` y `Documentacion.cambioEstadoDoc`: usar `cascade = CascadeType.ALL`.
- En `GestorRegBolsin`: no guardar estado mutable de una petición como campo de instancia del bean singleton; pasar `bolsinId` en `tomarSeleccionConfirmacion(Long bolsinId)` (o anotar con `@RequestScope`) y ejecutar toda la transición dentro de `@Transactional`.
- Incluir un script semilla (`data.sql` o `CommandLineRunner`) con al menos 2 bolsines en estado `Enviado` hacia la CM del empleado logueado, con remitos (`EnBolsinEnviadoRemito`), detalles y documentación (`EnBolsinEnviadoDoc`) e historiales abiertos (`fechaHoraFin = NULL`) para demostrar el antes y el después en PostgreSQL.

---

## 5. Flujo Funcional, Alternativas y Patrones de GUI (Frontend React + TypeScript)
- **Flujo principal (Opción 1):**
  1. Mostrar la CM del empleado logueado.
  2. Listar bolsines en estado `Enviado` destinados a esa CM (mostrando CM Origen y Nro. de Precinto), con **filtros en vivo** por Nro. de Precinto y CM Origen.
  3. Vista **Maestro-Detalle**: al seleccionar un bolsín, mostrar sus remitos (número) y la documentación de cada remito (asunto y tipo de documento).
  4. Mostrar las 4 opciones de recepción con **Radio Buttons** (mutuamente excluyentes), con el botón "Confirmar recepción" deshabilitado hasta seleccionar bolsín y opción (prevención de errores).
  5. Al pulsar confirmar, abrir un **Modal de Confirmación** con resumen de lo que se va a registrar.
  6. Al confirmar, invocar al backend (`tomarSeleccionConfirmacion`), simular de forma visible el `«include»` del **CU 29 (Notificar recepción de bolsín)** mostrando el aviso enviado a la CM de origen, y exhibir confirmación de éxito actualizando la lista.
- **Flujos alternativos obligatorios (implementar al menos A1, A2, A6 y cancelación):**
  - **A1:** Sin bolsines que coincidan con el Nro. de Precinto filtrado -> mensaje claro orientado al usuario con botón para limpiar filtro.
  - **A2:** Sin bolsines que coincidan con la CM de Origen filtrada -> mensaje claro orientado al usuario con botón para limpiar filtro.
  - **A6:** El EB cancela en el modal de confirmación -> cerrar modal sin persistir cambios y conservar la selección actual.
  - **Observación 1:** Botón visible "Cancelar" en cualquier momento del flujo para volver al estado inicial sin modificar la BD.
  - *(Opcional para lucir el State — **A3**):* Si selecciona Opción 2 (*No se recibe toda la documentación*), permitir marcar los documentos faltantes, pasar esos documentos a `NoRecibida` (y los recibidos a `RecibidaYAceptada`), el remito afectado a `RecibidoYAceptadoParcial` y el bolsín a `RecibidoEnCMDestino`.
  
## 6. Regla de Control de Versiones (Git)
- **PROHIBIDO realizar commits o cambios directos sobre `main`.**
- Todo el desarrollo del rediseño (backend y frontend) debe realizarse exclusivamente sobre la rama nueva **`rediseño`**, creada a partir de `main` actualizada.
- Antes de modificar cualquier archivo, verificar la rama activa con `git branch` y confirmar que estás posicionado en `rediseño-patron-state`.
