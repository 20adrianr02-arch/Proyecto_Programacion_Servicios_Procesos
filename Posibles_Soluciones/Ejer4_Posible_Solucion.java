/* ============================================================================
   PROBLEMA 4: LA VENTANA SE CONGELA
   ----------------------------------------------------------------------------
   EL PROBLEMA: UN SOLO HILO DIBUJA LA VENTANA Y ATIENDE LOS CLICS. SI ESE HILO
   SE PONE A CONVERTIR FOTOS, NO PUEDE HACER NADA MAS.

   LA SOLUCION: MANDAR LA TAREA LENTA A OTRO HILO.

   EJEMPLO: UN CAMARERO QUE NO COCINA.
       CAMARERO = HILO PRINCIPAL (EN UNA VENTANA SWING SERIA EL EDT)
       COCINERO = HILO SECUNDARIO (LA CONVERSION)

   ES UN EJEMPLO DE CONSOLA: NO ABRE NINGUNA VENTANA.
   ============================================================================ */
public class Ejer4_Posible_Solucion {
    // "THROWS INTERRUPTEDEXCEPTION" ES NECESARIO POR SLEEP() Y JOIN()
    public static void main(String[] args) throws InterruptedException {

        // PASO 1: SE CREA EL HILO "COCINERO". TODAVIA NO HACE NADA;
        Thread cocinero = new Thread(() -> {
            try {
                Thread.sleep(1000);            // TAREA LENTA: 1 SEGUNDO (LA CONVERSION)
            } catch (InterruptedException e) {
                return;                        // SI LO INTERRUMPEN, TERMINA SIN SERVIR
            }
            System.out.println("Cocinero: plato listo");
        });

        // PASO 2: START() LO PONE EN MARCHA EN PARALELO.
        cocinero.start();

        // PASO 3: ISALIVE() ES TRUE MIENTRAS EL COCINERO SIGA TRABAJANDO.
        // EL CAMARERO NO ESTA BLOQUEADO: SIGUE ATENDIENDO.
        while (cocinero.isAlive()) {
            System.out.println("Camarero: sigo atendiendo");
            Thread.sleep(300);                 // ATIENDE CADA 300 MS
        }

        // PASOS 4 Y 5: AL SEGUNDO, EL COCINERO DICE "PLATO LISTO", TERMINA Y EL
        // BUCLE SE ACABA. JOIN() ASEGURA QUE HA TERMINADO DEL TODO.
        cocinero.join();
    }
}
