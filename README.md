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

(_Se documenta cada cambio por etapas; ver el historial de commits._)

## Parte 3. Extensión

(_Camioneta y Daviplata; ver el historial de commits._)
