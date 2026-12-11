# Trabajo final: refactorización con SOLID de un sistema de parqueadero

Sistema de parqueadero "El Parque" en Java 17 (sin frameworks ni librerías externas).

## Parte 1. Análisis de violaciones SOLID

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|---|---|---|---|
| **S** (SRP) | `ParqueaderoService` — `registrarEntrada`, `registrarSalida`, `cerrarCaja`, `generarReporteMensual`, `enviarCorreoPromocional` | Una sola clase acumula demasiadas responsabilidades: control de cupos, cálculo de tarifas y descuentos, cobro por medio de pago, impresión de tiquetes, acumulación de cierre de caja, reporte mensual y promociones. Tiene múltiples razones para cambiar. | Cambiar el formato de los tiquetes o del reporte obliga a tocar la lógica de cobro y caja; cada modificación pone en riesgo el cobro, que ya funciona. |
| **O** (OCP) | `ParqueaderoService.registrarEntrada` (switch de cupos por tipo) y `ParqueaderoService.registrarSalida` (if/else de tarifa por tipo y switch de medio de pago) | El código conoce explícitamente todos los tipos de vehículo (CARRO/MOTO/BICICLETA) y medios de pago (EFECTIVO/TARJETA/NEQUI). Agregar uno obliga a modificar métodos que ya funcionan. | Añadir la camioneta o el pago con Daviplata (ya anunciados por el parqueadero) exige modificar `registrarEntrada` y `registrarSalida`, con alto riesgo de romper el comportamiento actual. |
| **L** (LSP) | `Bicicleta.getPlaca()` y `ClienteMensualidad.pagar()` — ambos lanzan `UnsupportedOperationException` | Las subclases incumplen el contrato de su superclase: no se pueden usar donde el tipo base promete comportamiento. El cliente del código (`ParqueaderoService`) se defiende con `instanceof` para no llamarlos. | Ningún código nuevo puede confiar en `Vehiculo.getPlaca()` ni en `Cliente.pagar()`; hay que conocer todas las subclases de antemano y usar comprobaciones `instanceof`. |
| **I** (ISP) | `OperacionesParqueadero` — `Taquillero.cerrarCaja()` lanza excepción, `Administrador.registrarEntrada`/`registrarSalida` lanzan excepción, `Taquillero.generarReporteMensual()` queda vacío | Interfaz "gorda": obliga a cada rol a implementar operaciones que no le corresponden, y la violación se resuelve con excepciones en tiempo de ejecución o métodos vacíos. | Agregar una operación a la interfaz obliga a tocar todos los roles, aunque a ninguno le sirva; un rol puede "prometer" algo que lanza excepción al usarlo. |
| **D** (DIP) | `ParqueaderoService` — atributos `new RepositorioMemoria()` y `new NotificadorCorreo()` | La clase depende de clases concretas que crea internamente, no de abstracciones. | Cambiar el almacén a base de datos o enviar notificaciones por otro canal obliga a modificar `ParqueaderoService`, la clase que más cambia. |

## Parte 2. Refactorización

Cada etapa se ejecutó y comparó con `salida-esperada.txt` (diferencia cero) antes de pasar a la siguiente. Un commit por principio:

### SRP — `refactor: extraer impresion, caja, reporte y promociones del servicio`
`ParqueaderoService` acumulaba siete responsabilidades. Se separaron en clases con una sola razón para cambiar:
- **`tiquete.ImpresorTiquetes`**: única responsabilidad de formatear y mostrar tiquetes, cierre de caja y reporte.
- **`servicio.Caja`**: acumula totales por medio de pago y calcula el cierre.
- **`servicio.ReporteMensual`**: contabiliza registros y genera el reporte.
- **`servicio.PromocionService`**: envía los correos promocionales.
- `ParqueaderoService` quedó orquestando únicamente la entrada y salida de vehículos.

### OCP — `refactor: abstraer tarifas, cupos y medios de pago con polimorfismo`
- **`Vehiculo`** pasó a ser abstracto y declara `cuposPermitidos()`, `tarifaPorHora()` y `etiquetaReporte()`; cada tipo (`Carro`, `Moto`, `Bicicleta`) aporta sus valores. Desaparecieron el `switch` de cupos y la cadena `if/else` de tarifas.
- **`pago.MedioPago`** (interfaz) con `Efectivo`, `Tarjeta` y `Nequi`: cada medio define su nombre, su recargo (`monto`) y su `referencia()`. Desapareció el `switch` de medios de pago.
- **`Caja`** recibe los medios en el orden del cierre y acumula por estrategia.
- **`ReporteMensual`** cuenta por `etiquetaReporte()` en un `Map`, por lo que un tipo nuevo agrega su línea solo.
- El escenario en `Main` ahora pasa instancias de `MedioPago` en lugar de cadenas.

### LSP — `refactor: eliminar UnsupportedOperationException y comprobaciones instanceof`
- **`Vehiculo.getIdentificador()`**: por defecto devuelve la placa; `Bicicleta` lo sobreescribe con su ficha. Se eliminó el `getPlaca()` que lanzaba excepción y el `instanceof Bicicleta` del servicio.
- **`Cliente.aplicarBeneficio()`** (descuento de estudiante) y **`Cliente.etiquetaValor()`** (cómo se muestra el valor); `ClienteMensualidad` las sobreescribe: beneficio 0, etiqueta "Mensualidad" y `pagar()` sin efecto. Se eliminaron los `instanceof ClienteMensualidad` y el `UnsupportedOperationException` de `pagar()`.
- Ninguna clase incumple ya el contrato de su superclase.

### ISP — `refactor: dividir la interfaz de roles por responsabilidades`
`OperacionesParqueadero` (interfaz gorda) se dividió en:
- **`OperacionesEntradaSalida`** → `Taquillero`
- **`OperacionesCaja`** y **`OperacionesReporte`** → `Administrador`

Desaparecieron los métodos que lanzaban `UnsupportedOperationException` y los métodos vacíos: cada rol solo promete lo que realmente hace.

### DIP — `refactor: inyectar dependencias desde Main`
- Nuevas abstracciones **`repositorio.RepositorioRegistro`** y **`notificacion.Notificador`** (implementadas por `RepositorioMemoria` y `NotificadorCorreo`).
- `ParqueaderoService`, `ReporteMensual` y `PromocionService` reciben todas sus dependencias por constructor; **`Main` es el único lugar que crea instancias** (punto de composición).

## Parte 3. Extensión

`feat: agregar camioneta y pago con Daviplata (Parte 3)` — sin añadir un solo condicional sobre tipo de vehículo o medio de pago:

- **`modelo.Camioneta`**: placa, 1 cupo, tarifa $5.000/hora o fracción, etiqueta de reporte "Camionetas". Solo implementa los métodos que `Vehiculo` ya define.
- **`pago.Daviplata`**: sin recargo y referencia `DAVIPLATA-` + consecutivo desde 2001. Solo implementa la interfaz `MedioPago`.
- **`Main`**: registra la entrada de `JKL321` (Jorge Perez, 13:00) y su salida (15:30, Daviplata) después de las salidas y antes del cierre, y agrega Daviplata a la lista de medios de la `Caja`.

Verificación: tiquete de salida de la camioneta **$15.000** con referencia **DAVIPLATA-2001**; cierre de caja **Daviplata: $15.000** y total **$30.654**; reporte mensual **Camionetas: 1** e ingresos **$30.654**.

## Compilar y ejecutar

```powershell
javac -encoding UTF-8 -d bin (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp bin parqueadero.app.Main
```
