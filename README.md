# PixelLote · Procesos e hilos (PSP UD1-UD2, ficha A)

PixelLote es una aplicación inventada que convierte lotes de fotos y tiene cuatro problemas.

| Problema | Solución | Lenguaje |
|---|---|---|
| 1. Lanza un programa por cada foto | Crear el proceso, esperarlo y mirar cómo terminó | C |
| 2. El contador no cuadra | Proteger el contador con un cerrojo (`Mutex`) | Rust |
| 3. Se queda sin memoria | Limitar las conversiones con un semáforo | Java |
| 4. La ventana se congela | Hacer el trabajo lento en otro hilo | Java |

## Carpetas

| Carpeta | Contenido |
|---|---|
| `Posibles_Soluciones/` | Un ejemplo corto por problema, con capturas de la salida |
| `Posibles_Casos_Reales/` | Cómo sería cada solución en una aplicación (Java) |
| `procesos/` | Programas de procesos en C y Java |
| `hilos/` | Programas de hilos en Java y Rust |
| `ejemplos_sencillos/` | Los ejemplos de la presentación |
| `presentacion/` | La presentación en PDF y PowerPoint |

## Cómo ejecutar los ejemplos

Desde `Posibles_Soluciones/`. C y Rust en Linux o WSL:

```sh
gcc -Wall -Wextra -o p1 Ejer1_Posible_Solucion.c && ./p1
rustc --edition 2021 -o p2 Ejer2_Posible_Solucion.rs && ./p2
javac -encoding UTF-8 Ejer3_Posible_Solucion.java && java Ejer3_Posible_Solucion
javac -encoding UTF-8 Ejer4_Posible_Solucion.java && java Ejer4_Posible_Solucion
```

El resto de programas se explica en [LEEME.txt](LEEME.txt).
