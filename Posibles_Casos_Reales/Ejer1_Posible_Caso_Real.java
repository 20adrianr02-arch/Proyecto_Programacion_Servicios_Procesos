import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/* ============================================================================
   CASO REAL 1: LANZAR UN CONVERSOR DE VERDAD DESDE JAVA
   ----------------------------------------------------------------------------
   EN LA APLICACION REAL EL CONVERSOR NO ES UN "ECHO": ES UNA HERRAMIENTA COMO
   IMAGEMAGICK (ORDEN "magick"). PUEDE TARDAR, FALLAR O QUEDARSE COLGADA.

   QUE SE HACE:
     - LANZARLA CON PROCESSBUILDER
     - MANDAR SALIDA Y ERRORES A UN FICHERO DE REGISTRO (LOG)
     - PONER UN TIEMPO MAXIMO
     - COMPROBAR EL CODIGO DE SALIDA

   COMPILAR Y EJECUTAR:
       javac -encoding UTF-8 -Xlint:all Ejer1_Posible_Caso_Real.java && java Ejer1_Posible_Caso_Real

   NOTA: SI IMAGEMAGICK NO ESTA INSTALADO, EL PROGRAMA AVISA DE QUE NO SE HA
   PODIDO LANZAR EL CONVERSOR. LA CLASE, EL MAIN, EL TRY/CATCH Y LOS MENSAJES
   SE HAN AÑADIDO AL ESQUEMA DEL PDF PARA QUE SE PUEDA EJECUTAR.
   ============================================================================ */
public class Ejer1_Posible_Caso_Real {
    // "THROWS INTERRUPTEDEXCEPTION" ES NECESARIO POR WAITFOR()
    public static void main(String[] args) throws InterruptedException {

        // FOTO QUE ENTRA Y FOTO QUE SALE
        String entrada = "foto1.jpg";
        String salida = "foto1.png";

        // PASO 1: SE PREPARA LA ORDEN: magick foto1.jpg foto1.png
        ProcessBuilder pb = new ProcessBuilder("magick", entrada, salida);

        // PASO 2: SE JUNTAN LA SALIDA NORMAL Y LA DE ERRORES
        pb.redirectErrorStream(true);

        // PASO 3: TODO SE ESCRIBE AL FINAL DE conversion.log
        // ASI LA TUBERIA NO SE LLENA Y EL HIJO NO SE QUEDA BLOQUEADO
        pb.redirectOutput(ProcessBuilder.Redirect.appendTo(new File("conversion.log")));

        try {
            // PASO 4: SE LANZA EL PROCESO
            Process p = pb.start();

            // PASO 5: SE ESPERA COMO MUCHO 60 SEGUNDOS
            if (!p.waitFor(60, TimeUnit.SECONDS)) {
                p.destroy();                          // SE HA COLGADO: SE PARA
                System.out.println(entrada + ": tiempo agotado");
            } else if (p.exitValue() != 0) {
                // TERMINO, PERO MAL: SE MARCA COMO FALLIDA Y EL LOTE SEGUIRIA
                System.out.println(entrada + ": fallida, codigo " + p.exitValue());
            } else {
                System.out.println(entrada + ": convertida");
            }
        } catch (IOException e) {
            // EL CONVERSOR NI SIQUIERA SE HA PODIDO LANZAR
            System.out.println("No se pudo lanzar el conversor: " + e.getMessage());
        }
    }
}
