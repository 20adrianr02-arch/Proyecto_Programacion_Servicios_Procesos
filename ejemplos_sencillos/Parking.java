import java.util.concurrent.Semaphore;

/* Problema 3: demasiadas cosas a la vez. Ejemplo: un parking con 2 plazas y 5 coches.
   En PixelLote las plazas son las conversiones permitidas y los coches son las fotos. */
public class Parking {
    public static void main(String[] args) throws InterruptedException {
        Semaphore plazas = new Semaphore(2);
        Thread[] coches = new Thread[5];

        for (int i = 0; i < coches.length; i++) {
            int n = i + 1;
            coches[i] = new Thread(() -> {
                try {
                    plazas.acquire();                      // sin plaza libre, espera
                    System.out.println("Coche " + n + " entra");
                    Thread.sleep(300);
                    System.out.println("Coche " + n + " sale");
                    plazas.release();                      // deja la plaza libre
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            coches[i].start();
        }
        for (Thread c : coches) c.join();
    }
}
