# PixelLote · PSP UD1-UD2 (Ficha A)

Ejemplos de código para la charla técnica de Programación de Servicios y Procesos.
Cada programa resuelve uno de los cuatro problemas de PixelLote y trae su salida real (`*_salida.txt`).

| Problema de PixelLote | Lenguaje | Qué pasa | Programa | Arreglo |
|---|---|---|---|---|
| 1. Lanza un programa por foto | **C** | Cada conversión es un **proceso** | `procesos/lanzador.c`, `acertijo.c`, `LanzaConversiones.java` | `fork`/`exec`/`wait`, `ProcessBuilder` |
| 2. El contador no cuadra | **Rust** (+ Java) | **Condición de carrera** | `hilos/rust/*.rs`, `hilos/Carrera.java`, `HilosFicha.java` | Rust: no compila → `Arc<Mutex>`; Java: `synchronized`, `AtomicInteger` |
| 3. Se queda sin memoria | **Java** | Demasiadas conversiones a la vez | `hilos/ConversionesLimitadas.java` | `Semaphore(K=2)` |
| 4. La ventana se congela | **Java** | Trabajo en el hilo de la interfaz | `hilos/VentanaCongelada.java` | otro hilo + `invokeLater` |

Ejemplos cortos (uno por problema): [`ejemplos_sencillos/`](ejemplos_sencillos).

Extra: `hilos/ProductorConsumidorFotos.java` (`BlockingQueue`).

Presentación: [`presentacion/PixelLote_presentacion.pdf`](presentacion/PixelLote_presentacion.pdf) (original en `.pptx`).

Cómo compilar y ejecutar: ver [LEEME.txt](LEEME.txt).
