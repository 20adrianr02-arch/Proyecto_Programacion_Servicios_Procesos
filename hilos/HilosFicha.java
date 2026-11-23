/* Hilos (ficha A: N = 3): Thread y Runnable, join, start() frente a run(),
   estados con getState() y prioridades. */
public class HilosFicha {
    static final int N = 3;
    static volatile long sumidero;           // evita que el bucle de trabajo se optimice

    // Forma 1: heredar de Thread y sobrescribir run()
    static class Convertidor extends Thread {
        Convertidor(String nombre) { super(nombre); }
        @Override
        public void run() {
            System.out.println("  " + getName() + " convierte (lo ejecuta el hilo: "
                    + Thread.currentThread().getName() + ")");
        }
    }

    static void trabajar() {                 // trabajo que tarda un poco
        long x = 0;
        for (long i = 0; i < 200_000_000L; i++) x += i;
        sumidero = x;
    }

    public static void main(String[] args) throws InterruptedException {
        // ---- 1. Los N hilos de las dos formas, esperados con join() ----
        System.out.println("== 1. N = " + N + " hilos con Thread ==");
        Thread[] a = new Thread[N];
        for (int i = 0; i < N; i++) { a[i] = new Convertidor("Thread-" + (i + 1)); a[i].start(); }
        for (Thread h : a) h.join();         // main espera a que terminen

        System.out.println("== 1. N = " + N + " hilos con Runnable ==");
        Thread[] b = new Thread[N];
        for (int i = 0; i < N; i++) {
            Runnable tarea = () -> System.out.println("  " + Thread.currentThread().getName()
                    + " convierte");         // Forma 2: Runnable (lambda)
            b[i] = new Thread(tarea, "Runnable-" + (i + 1));
            b[i].start();
        }
        for (Thread h : b) h.join();

        // ---- 2. start() frente a run() ----
        System.out.println("\n== 2. start() frente a run() ==");
        System.out.println("con run():");
        new Convertidor("Hilo-run").run();   // NO crea hilo: lo ejecuta main
        System.out.println("con start():");
        Thread t = new Convertidor("Hilo-start");
        t.start();                           // crea un hilo nuevo
        t.join();

        // ---- 3. Estados reales con getState() ----
        System.out.println("\n== 3. Estados de un hilo ==");
        Object cerrojo = new Object();
        Thread h = new Thread(() -> {
            long fin = System.nanoTime() + 150_000_000L;
            while (System.nanoTime() < fin) { }               // trabaja: RUNNABLE
            try { Thread.sleep(300); } catch (InterruptedException e) { return; }  // TIMED_WAITING
            synchronized (cerrojo) {                          // main lo tiene: BLOCKED
                try { cerrojo.wait(); } catch (InterruptedException e) { return; } // WAITING
            }
        }, "Hilo-estados");
        System.out.println("antes de start():          " + h.getState());       // NEW
        synchronized (cerrojo) {                              // main coge el cerrojo primero
            h.start();
            Thread.sleep(50);
            System.out.println("trabajando:                " + h.getState());   // RUNNABLE
            Thread.sleep(200);
            System.out.println("durante sleep():           " + h.getState());   // TIMED_WAITING
            Thread.sleep(300);
            System.out.println("esperando el synchronized: " + h.getState());   // BLOCKED
        }
        Thread.sleep(100);
        System.out.println("dentro de wait():          " + h.getState());       // WAITING
        synchronized (cerrojo) { cerrojo.notifyAll(); }
        h.join();
        System.out.println("tras join():               " + h.getState());       // TERMINATED

        // ---- 4. Prioridades: son una pista, no una garantia ----
        System.out.println("\n== 4. Prioridades (el orden de llegada NO esta garantizado) ==");
        int[] prioridades = {Thread.MIN_PRIORITY, Thread.NORM_PRIORITY, Thread.MAX_PRIORITY};
        for (int ronda = 1; ronda <= 3; ronda++) {
            StringBuffer orden = new StringBuffer();
            Thread[] p = new Thread[3];
            for (int i = 0; i < 3; i++) {
                int prio = prioridades[i];
                p[i] = new Thread(() -> { trabajar(); orden.append("prioridad " + prio + "  "); });
                p[i].setPriority(prio);
            }
            for (Thread x : p) x.start();
            for (Thread x : p) x.join();
            System.out.println("ronda " + ronda + ", terminan en este orden: " + orden);
        }
    }
}
