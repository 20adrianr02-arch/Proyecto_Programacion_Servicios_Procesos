# PixelLote · PSP UD1-UD2 (Ficha A)

Ejemplos de código para la charla técnica de Programación de Servicios y Procesos.
Cada programa resuelve uno de los cuatro problemas de PixelLote y trae su salida real (`*_salida.txt`).

| Problema de PixelLote | Qué pasa | Programa | Arreglo |
|---|---|---|---|
| 1. Lanza un programa por foto | Cada conversión es un **proceso** | `procesos/lanzador.c`, `acertijo.c`, `LanzaConversiones.java` | `fork`/`exec`/`wait`, `ProcessBuilder` |
| 2. El contador no cuadra | **Condición de carrera** | `hilos/Carrera.java`, `HilosFicha.java` | `synchronized`, `AtomicInteger` |
| 3. Se queda sin memoria | Demasiadas conversiones a la vez | `hilos/ConversionesLimitadas.java` | `Semaphore(K=2)` |
| 4. La ventana se congela | Trabajo en el hilo de la interfaz | `hilos/VentanaCongelada.java` | otro hilo + `invokeLater` |

Extra: `hilos/ProductorConsumidorFotos.java` (`BlockingQueue`).

Cómo compilar y ejecutar: ver [LEEME.txt](LEEME.txt).
