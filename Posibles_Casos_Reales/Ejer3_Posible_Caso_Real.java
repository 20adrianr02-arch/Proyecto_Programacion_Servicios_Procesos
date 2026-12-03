import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/* ============================================================================
   CASO REAL 3: UN POOL DE HILOS PARA NO QUEDARSE SIN MEMORIA
   ----------------------------------------------------------------------------
   CON 5000 FOTOS NO SE CREAN 5000 HILOS. SE USA UN POOL: UN GRUPO FIJO DE
   TRABAJADORES QUE VAN COGIENDO FOTOS DE UNA COLA.

   QUE SE HACE:
     - EL TAMAÑO DEL POOL SE CALCULA SEGUN LOS NUCLEOS DEL EQUIPO
     - LAS FOTOS ESPERAN EN LA COLA HASTA QUE LES TOCA
     - AL FINAL SE CIERRA EL POOL Y SE ESPERA

   COMPILAR Y EJECUTAR:
       javac -encoding UTF-8 -Xlint:all Ejer3_Posible_Caso_Real.java && java Ejer3_Posible_Caso_Real

   NOTA: LA CONVERSION ES SIMULADA CON UNA PAUSA. LA CLASE, EL MAIN, LA LISTA
   DE FOTOS Y CONVERTIR() SE HAN AÑADIDO AL ESQUEMA DEL PDF.
   ============================================================================ */
public class Ejer3_Posible_Caso_Real {

    // CONVERSION SIMULADA DE UNA FOTO
    static void convertir(String foto) {
        // EL NOMBRE DEL HILO PERMITE VER QUE SIEMPRE SON LOS MISMOS
        String hilo = Thread.currentThread().getName();
        System.out.println(hilo + " empieza " + foto);
        try {
            Thread.sleep(300);                      // LO QUE TARDA LA CONVERSION
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        System.out.println(hilo + " termina " + foto);
    }

    public static void main(String[] args) throws InterruptedException {

        String[] fotos = { "foto1.jpg", "foto2.jpg", "foto3.jpg", "foto4.jpg", "foto5.jpg" };

        // PASO 1: LA MITAD DE LOS NUCLEOS, Y COMO MINIMO 1
        int k = Math.max(1, Runtime.getRuntime().availableProcessors() / 2);
        System.out.println("Conversiones a la vez: " + k);

        // PASO 2: POOL CON K HILOS FIJOS
        ExecutorService pool = Executors.newFixedThreadPool(k);

        // PASO 3: CADA FOTO SE MANDA A LA COLA
        for (String foto : fotos) {
            pool.submit(() -> convertir(foto));
        }

        pool.shutdown();                            // YA NO ADMITE MAS TAREAS
        pool.awaitTermination(1, TimeUnit.HOURS);   // ESPERA A QUE ACABEN TODAS

        System.out.println("Lote terminado");
    }
}
