import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.List;

/* PixelLote (problema 1) en Java: una "conversion" (proceso hijo) por foto.
   ProcessBuilder.start() hace fork + exec; waitFor() es el wait() de C. */
public class LanzaConversiones {

    // El mismo java con el que se esta ejecutando este programa
    static final String JAVA = ProcessHandle.current().info().command().orElse("java");
    static final String CLASES = System.getProperty("java.class.path");

    static void convertir(String foto) {
        System.out.println("\n== " + foto + " ==");
        try {
            Process p = new ProcessBuilder(JAVA, "-cp", CLASES, "Conversor").start();

            // DATOS AL HIJO: lo que escribimos aqui le llega por su entrada estandar
            try (PrintWriter alHijo = new PrintWriter(p.getOutputStream())) {
                alHijo.println(foto);
            }   // cerrar = fin de datos; si no, el hijo esperaria para siempre

            // DATOS DEL HIJO: su salida estandar y su salida de error (tuberias separadas)
            try (BufferedReader salida = new BufferedReader(new InputStreamReader(p.getInputStream()));
                 BufferedReader errores = new BufferedReader(new InputStreamReader(p.getErrorStream()))) {
                String linea;
                while ((linea = salida.readLine()) != null) {
                    System.out.println("  conversor> " + linea);
                }
                while ((linea = errores.readLine()) != null) {
                    System.out.println("  conversor (error)> " + linea);
                }
            }

            int codigo = p.waitFor();   // codigo de salida del hijo
            System.out.println("  PID del hijo: " + p.pid() + ", codigo de salida: " + codigo);
        } catch (IOException e) {
            // Si la orden no existe, start() lanza IOException (en C, exec falla en el hijo: 127)
            System.out.println("  No se pudo lanzar: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        System.out.println("Soy el proceso " + ProcessHandle.current().pid());
        for (String foto : List.of("foto1.jpg", "foto2.jpg", "documento.png")) {
            convertir(foto);          // documento.png: el conversor termina con codigo 1
        }

        System.out.println("\n== orden que no existe ==");
        try {
            new ProcessBuilder("orden_inventada").start();
        } catch (IOException e) {
            System.out.println("  No se pudo lanzar: " + e.getMessage());
        }
    }
}
