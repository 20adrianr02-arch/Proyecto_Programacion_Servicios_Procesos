import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/* ============================================================================
   CASO REAL 2: CONTAR Y GUARDAR EL ESTADO DE CADA FOTO ENTRE VARIOS HILOS
   ----------------------------------------------------------------------------
   EN LA APLICACION REAL NO HAY UN SOLO CONTADOR: TAMBIEN SE GUARDA QUE FOTOS
   HAN IDO BIEN Y CUALES HAN FALLADO, Y VARIOS HILOS ESCRIBEN A LA VEZ.

   QUE SE HACE:
     - ATOMICINTEGER PARA CONTAR SIN CERROJO
     - CONCURRENTHASHMAP PARA GUARDAR EL ESTADO DE CADA FOTO

   COMPILAR Y EJECUTAR:
       javac -encoding UTF-8 -Xlint:all Ejer2_Posible_Caso_Real.java && java Ejer2_Posible_Caso_Real

   NOTA: LA CONVERSION ES SIMULADA (CADA DECIMA FOTO "FALLA"). LA CLASE, EL
   MAIN Y LOS HILOS SE HAN AÑADIDO AL ESQUEMA DEL PDF PARA PODER EJECUTARLO.
   ============================================================================ */
public class Ejer2_Posible_Caso_Real {
    public static void main(String[] args) throws InterruptedException {

        // CONTADOR DE FOTOS BIEN HECHAS (OPERACIONES ATOMICAS)
        AtomicInteger hechas = new AtomicInteger();

        // MAPA PREPARADO PARA HILOS: NOMBRE DE LA FOTO -> "OK" O "ERROR"
        ConcurrentHashMap<String, String> estado = new ConcurrentHashMap<>();

        // 3 HILOS QUE PROCESAN 1000 FOTOS CADA UNO
        Thread[] hilos = new Thread[3];
        for (int h = 0; h < hilos.length; h++) {
            int hilo = h;
            hilos[h] = new Thread(() -> {
                for (int i = 0; i < 1000; i++) {
                    String foto = "foto_" + hilo + "_" + i + ".jpg";

                    // CONVERSION SIMULADA: 0 = BIEN, 1 = MAL
                    int codigo = (i % 10 == 0) ? 1 : 0;

                    // AL TERMINAR UNA FOTO SE GUARDA SU ESTADO
                    estado.put(foto, codigo == 0 ? "OK" : "ERROR");

                    // SUMA 1 DE FORMA ATOMICA: NO SE PIERDE NINGUNA
                    if (codigo == 0) hechas.incrementAndGet();
                }
            });
            hilos[h].start();
        }

        // SE ESPERA A LOS HILOS ANTES DE LEER LOS RESULTADOS
        for (Thread t : hilos) t.join();

        System.out.println("Fotos registradas: " + estado.size());   // 3000
        System.out.println("Fotos correctas: " + hechas.get());      // 2700
    }
}
