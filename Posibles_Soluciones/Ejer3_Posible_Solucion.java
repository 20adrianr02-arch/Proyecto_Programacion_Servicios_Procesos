import java.util.concurrent.Semaphore;

/* ============================================================================
   PROBLEMA 3: EL ORDENADOR SE QUEDA SIN MEMORIA
   ----------------------------------------------------------------------------
   EL PROBLEMA: CON 500 FOTOS SE LANZARIAN 500 CONVERSIONES A LA VEZ, CADA UNA
   OCUPANDO RAM. NO HAY NINGUN LIMITE.

   LA SOLUCION: UN SEMAFORO QUE LIMITA CUANTAS SE EJECUTAN A LA VEZ.

   EJEMPLO: UN PARKING CON 2 PLAZAS Y 5 COCHES.
       PLAZAS = CONVERSIONES PERMITIDAS A LA VEZ (K = 2)
       COCHES = FOTOS

   COMPILAR Y EJECUTAR:
       javac -encoding UTF-8 -Xlint:all Ejer3_Posible_Solucion.java && java Ejer3_Posible_Solucion

   SALIDA: NUNCA HAY MAS DE 2 COCHES DENTRO. EL ORDEN CAMBIA ENTRE EJECUCIONES.

   DIFERENCIA CON UN MUTEX: EL MUTEX DEJA PASAR A UNO; EL SEMAFORO, A K.
   ============================================================================ */
public class Ejer3_Posible_Solucion {
    // "THROWS INTERRUPTEDEXCEPTION" ES NECESARIO PORQUE MAIN USA JOIN()
    public static void main(String[] args) throws InterruptedException {

        // PASO 1: SEMAFORO CON 2 PERMISOS DISPONIBLES
        Semaphore plazas = new Semaphore(2);

        // ARRAY PARA GUARDAR LOS 5 HILOS (UNO POR COCHE)
        Thread[] coches = new Thread[5];

        // PASO 2: SE CREAN Y ARRANCAN LOS 5 HILOS, CASI A LA VEZ
        for (int i = 0; i < coches.length; i++) {
            // NUMERO DEL COCHE (1 A 5). SE COPIA EN N PORQUE LA LAMBDA
            // NO PUEDE USAR I, QUE VA CAMBIANDO.
            int n = i + 1;

            // LO QUE VA ESCRITO DENTRO DE LA LAMBDA ES LO QUE HARA EL HILO
            coches[i] = new Thread(() -> {
                try {
                    // PASO 3: PIDE UN PERMISO. SI HAY, ENTRA; SI NO, SE QUEDA
                    // ESPERANDO AQUI. SOLO 2 PASAN A LA VEZ.
                    plazas.acquire();

                    System.out.println("Coche " + n + " entra");

                    // PASO 4: PAUSA DE 300 MS QUE SIMULA LO QUE TARDA LA CONVERSION
                    Thread.sleep(300);

                    System.out.println("Coche " + n + " sale");

                    // PASO 5: DEVUELVE EL PERMISO Y OTRO COCHE PUEDE ENTRAR.
                    // OJO: EN UN PROGRAMA REAL VA EN UN BLOQUE "FINALLY", PARA
                    // QUE SE LIBERE AUNQUE HAYA UN ERROR.
                    plazas.release();

                } catch (InterruptedException e) {
                    // SI INTERRUMPEN AL HILO MIENTRAS ESPERA O DUERME, SE VUELVE
                    // A MARCAR COMO INTERRUMPIDO PARA NO PERDER EL AVISO
                    Thread.currentThread().interrupt();
                }
            });

            // START() CREA UN HILO NUEVO Y LO PONE EN MARCHA
            coches[i].start();
        }

        // PASO 6: MAIN ESPERA A QUE TERMINEN LOS 5 HILOS
        for (Thread c : coches) c.join();
    }
}
