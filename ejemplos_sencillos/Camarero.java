/* Problema 4: la ventana se congela. Ejemplo: un camarero que no cocina.
   El camarero (hilo principal) sigue atendiendo mientras otro hilo cocina. */
public class Camarero {
    public static void main(String[] args) throws InterruptedException {
        Thread cocinero = new Thread(() -> {
            try {
                Thread.sleep(1000);                        // tarea lenta
            } catch (InterruptedException e) {
                return;
            }
            System.out.println("Cocinero: plato listo");
        });
        cocinero.start();

        while (cocinero.isAlive()) {
            System.out.println("Camarero: sigo atendiendo");
            Thread.sleep(300);
        }
        cocinero.join();
    }
}
