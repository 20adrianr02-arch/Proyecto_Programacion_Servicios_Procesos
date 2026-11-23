import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/* EXTRA (+1): un hilo reparte las fotos (productor) y varios las convierten (consumidores).
   Se usa BlockingQueue: put() espera si la cola esta llena y take() espera si esta vacia,
   sin wait() ni notifyAll() a mano. */
public class ProductorConsumidorFotos {
    static final String FIN = "FIN";          // "pildora venenosa": avisa de que no hay mas fotos
    static final int CONSUMIDORES = 3;

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> cola = new ArrayBlockingQueue<>(2);   // capacidad 2

        Thread productor = new Thread(() -> {
            try {
                for (int i = 1; i <= 8; i++) {
                    cola.put("foto" + i + ".jpg");                  // espera si esta llena
                    System.out.println("Repartidor pone foto" + i + ".jpg  (en cola: " + cola.size() + ")");
                }
                for (int c = 0; c < CONSUMIDORES; c++) cola.put(FIN);  // una pildora por consumidor
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Repartidor");

        Thread[] consumidores = new Thread[CONSUMIDORES];
        for (int c = 0; c < CONSUMIDORES; c++) {
            consumidores[c] = new Thread(() -> {
                try {
                    while (true) {
                        String foto = cola.take();                  // espera si esta vacia
                        if (foto.equals(FIN)) break;
                        System.out.println("      " + Thread.currentThread().getName() + " convierte " + foto);
                        Thread.sleep(200);                          // simula la conversion
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Conversor-" + (c + 1));
        }

        productor.start();
        for (Thread c : consumidores) c.start();
        productor.join();
        for (Thread c : consumidores) c.join();
        System.out.println("Fin: todas las fotos convertidas");
    }
}
