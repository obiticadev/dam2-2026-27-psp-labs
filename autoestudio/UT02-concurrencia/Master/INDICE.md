# Índice de las 30 sesiones

Tipos: **N** nuevo · **C** consolidación (no sube la dificultad) · **L** laboratorio
(reparar código defectuoso) · **I** integrador. El calentamiento de cada sesión recupera
la sesión indicada en la columna «Repasa» (repaso espaciado).

| Ses. | Tipo | Tema | Métodos | Mecanismo | Repasa |
|---|---|---|---|---|---|
| [S01](talleres/S01-contador-visitas/README.md) | N | Condición de carrera y `Semaphore(1)` | registrarVisita, leerVisitas | semáforo 1 | — |
| [S02](talleres/S02-marcador-record/README.md) | N | Comparar y asignar indivisible | leerRecord, proponerRecord | semáforo 1 | S01 |
| [S03](talleres/S03-taquilla/README.md) | N | Comprobar y actuar; enum de resultado | venderEntrada | semáforo 1 | S01 |
| [S04](talleres/S04-consolidacion-cierre/README.md) | C·L | Bandera de cierre; reparar comprobar-actuar | estaCerrado, cerrar, *inscribirSiAbierto* | semáforo 1 | S03 |
| [S05](talleres/S05-aparcamiento/README.md) | N | Semáforo como capacidad | entrar, salir, plazasLibres | semáforo K | S04 |
| [S06](talleres/S06-mesas-grupos/README.md) | N | `acquire(k)`/`release(k)` exactos | reservarMesa, liberarMesa | semáforo K | S03 |
| [S07](talleres/S07-ascensor-capacidad-exclusion/README.md) | N | Capacidad + exclusión; orden | subir, bajar | 2 semáforos | S05 |
| [S08](talleres/S08-laboratorio-permisos/README.md) | L | Sobreliberación y pérdida de permisos | *lavar*, *lavarEdredon* | semáforo K | S03 |
| [S09](talleres/S09-probador/README.md) | N | `tryAcquire` y reintentos limitados | intentarEntrar, salir, probarseConReintentos | semáforo K | S05/S06 |
| [S10](talleres/S10-pizarra-lectores/README.md) | N | Leer con 1, escribir con N | leerFase, cambiarFase | semáforo N | S09 |
| [S11](talleres/S11-dispensador/README.md) | N | **Leer con 1 y ampliar a N** | meter, sacar | semáforo N | S10 |
| [S12](talleres/S12-reintentos/README.md) | N | Reintentar: soltar, pausar, volver a leer | retirarConReintento | semáforo N | S11 |
| [S13](talleres/S13-laboratorio-reintentos/README.md) | L | Livelock, lectura antigua, `tryAcquire && cond` | *cogerConReintento*, *reponer*, *tirarCaducado* | semáforo N | S06 |
| [S14](talleres/S14-obtener-bici/README.md) | N | **Patrón central** con alternativa y cierre | obtenerBici | semáforo N | S12 |
| [S15](talleres/S15-biblioteca-auxiliares/README.md) | N | Mismo contrato, auxiliares propios | haCerrado, intentarRetirarPortatil, prestarTablet, obtenerPortatil | semáforo N | S14 |
| [S16](talleres/S16-cierre-durante-operacion/README.md) | N | Cierre durante la operación; `finally` anidado | obtenerOlla, devolverOlla | semáforo N | S15 |
| [S17](talleres/S17-dos-recursos-orden/README.md) | N | Dos recursos y orden de adquisición | obtenerEquipo, devolverEquipo | 2 semáforos | S07 |
| [S18](talleres/S18-mutex-frente-a-n/README.md) | C | Protocolo de N frente a mutex | meter, sacar | semáforo 1 | **reconstruir S11** |
| [S19](talleres/S19-synchronized-metodos-bloques/README.md) | N | Métodos, bloques y `Clase.class` | ingresar, registrarMovimiento, contarOperacion | monitor | S18 |
| [S20](talleres/S20-laboratorio-monitores/README.md) | L | `sleep` con monitor; monitores distintos | *llenarBotella*, *anotarBotella* | monitor | S19 |
| [S21](talleres/S21-bandeja-wait/README.md) | N | `wait`/`notifyAll` con `while` | meter, sacar | monitor | S14 |
| [S22](talleres/S22-terminacion-monitor/README.md) | N | Terminación sin hilos esperando | sacar, productorTermina, pararEmergencia | monitor | **S14** |
| [S23](talleres/S23-nevera-lock/README.md) | N | `lock`/`finally` ante excepción | meter, sacar | lock | S21 |
| [S24](talleres/S24-trylock-impresora/README.md) | N | `tryLock` y reintento fuera | intentarImprimir, imprimirConReintento | lock | S09 |
| [S25](talleres/S25-dos-cerrojos-transferir/README.md) | N | Dos cerrojos ordenados por id | transferir | lock | S17 |
| [S26](talleres/S26-lock-frente-a-monitor/README.md) | C | Mismo contrato con lock y monitor | vender ×2 | lock + monitor | **S16** |
| [S27](talleres/S27-integrador-esqui/README.md) | I | Integrador de semáforos (30Nov completo) | haCerrado, obtenerEquipo, registrarPuntuacion | semáforo N | 30Nov |
| [S28](talleres/S28-diagnostico-30nov/README.md) | L·I | Diagnóstico tipo 30Nov (seg/ms, monitor, unidad perdida) | *dormir*, *fabricarBola*, *obtenerBola* | semáforo N + monitor | — |
| [S29](talleres/S29-un-contrato-tres-mecanismos/README.md) | I | Un contrato, tres mecanismos | ocupar ×3 | los tres | S26 |
| [S30](talleres/S30-reconstruccion/README.md) | I | Reconstrucción sin plantilla | estaCerrado, cerrar, obtenerActividad, devolverCuerda | semáforo N | todo |

En cursiva, los métodos que se **reparan**. Total: 69 métodos (58 por implementar y 11
por reparar). En las sesiones de consolidación son cortos, para dejar tiempo a la
comparación.

## Laboratorio de errores: dónde está cada uno

| Error | Sesión |
|---|---|
| Reintentar conservando permisos | S12, S13, S14 (mutantes), S27 |
| Liberar sin adquirir / de más | S08, S09, S16 |
| Lectura antigua tras liberar | S04, S12, S13 |
| Operación compuesta no protegida | S02, S03, S04 |
| Confundir ocupado, vacío y cerrado | S11, S14, S15, S26, S29 |
| Orden incompatible de adquisición | S06, S07, S17, S25 |
| `sleep` reteniendo recursos | S12, S19, S20, S28 |
| `wait` con `if` | S21, S22 |
| Sincronizar sobre objetos distintos | S19, S20 |
| Segundos frente a milisegundos | S16, S28 |
| `tryAcquire(N-1) && condición` (aula) | S11, S13, S27 |
| `unlock` sin `finally` | S23 |

## Bloques y teoría

1. S01–S04 · [Estado compartido](teoria/01-estado-compartido.md)
2. S05–S08 · [Varios permisos](teoria/02-varios-permisos.md)
3. S09–S13 · [tryAcquire y N permisos](teoria/03-tryacquire-y-n-permisos.md)
4. S14–S18 · [Patrón central](teoria/04-patron-central.md)
5. S19–S22 · [synchronized y monitores](teoria/05-synchronized-y-monitores.md)
6. S23–S26 · [ReentrantLock](teoria/06-reentrantlock.md)
7. S27–S30 · [Comparativa y diagnóstico](teoria/07-comparativa.md) · [Ampliaciones fuera de examen](teoria/08-ampliaciones-java.md)
