import java.util.concurrent.atomic.AtomicInteger;

/* PixelLote (problema 2): el contador de fotos convertidas no cuadra.
   Ficha A: N = 3 hilos suman 1 al mismo contador M = 500.000 veces cada uno. */
public class Carrera {
    static final int HILOS = 3;
    static final int VUELTAS = 500_000;

    static int normal = 0;                    // sin proteger
    static volatile int conVolatile = 0;      // volatile: visibilidad, NO atomicidad
    static int sincronizado = 0;              // protegido con synchronized
    static final Object cerrojo = new Object();
    static final AtomicInteger atomico = new AtomicInteger();   // java.util.concurrent

    static void lanzar(Runnable incremento) throws InterruptedException {
        Thread[] hilos = new Thread[HILOS];
        for (int i = 0; i < HILOS; i++) {
            hilos[i] = new Thread(() -> {
                for (int v = 0; v < VUELTAS; v++) incremento.run();
            });
            hilos[i].start();
        }
        for (Thread h : hilos) h.join();
    }

    public static void main(String[] args) throws InterruptedException {
        lanzar(() -> normal++);               // leer, sumar, escribir: 3 pasos
        lanzar(() -> conVolatile++);          // volatile NO lo hace atomico
        lanzar(() -> {
            synchronized (cerrojo) {          // seccion critica: un hilo a la vez
                sincronizado++;
            }
        });
        lanzar(atomico::incrementAndGet);     // operacion atomica

        System.out.println("Esperado:      " + HILOS * VUELTAS);
        System.out.println("Sin proteger:  " + normal);
        System.out.println("volatile:      " + conVolatile);
        System.out.println("synchronized:  " + sincronizado);
        System.out.println("AtomicInteger: " + atomico.get());
    }
}
