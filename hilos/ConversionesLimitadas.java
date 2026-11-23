import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/* PixelLote (problema 3): si se lanzan todas las conversiones a la vez, se acaba la memoria.
   Un hilo por foto; cada uno lanza su conversion con ProcessBuilder.
   Un Semaphore deja como maximo K conversiones a la vez (ficha A: K = 2).
   Uso: java ConversionesLimitadas [fotos] [K]      (por defecto 3 fotos y K = 2) */
public class ConversionesLimitadas {
    static final String JAVA = ProcessHandle.current().info().command().orElse("java");

    static Semaphore plazas;                                  // permisos = K
    static final AtomicInteger activas = new AtomicInteger(); // conversiones en marcha ahora
    static final AtomicInteger maximo = new AtomicInteger();  // el mayor valor visto

    // Modo conversor: este mismo programa hace de conversor cuando se lanza con --conversor
    static void modoConversor() throws IOException, InterruptedException {
        BufferedReader in = new BufferedReader(new InputStreamReader(System.in));
        String foto = in.readLine();
        Thread.sleep(500);                                    // simula lo que tarda en convertir
        System.out.println(foto + " -> " + foto.replace(".jpg", ".webp"));
    }

    static void convertir(String foto) {
        try {
            plazas.acquire();                                 // si ya hay K, se bloquea aqui
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        try {
            int ahora = activas.incrementAndGet();
            maximo.updateAndGet(m -> Math.max(m, ahora));
            System.out.println(foto + " EMPIEZA   (conversiones activas: " + ahora + ")");

            Process p = new ProcessBuilder(JAVA, "-cp", System.getProperty("java.class.path"),
                    "ConversionesLimitadas", "--conversor").start();
            try (PrintWriter alHijo = new PrintWriter(p.getOutputStream())) {
                alHijo.println(foto);                         // dato al hijo; cerrar = fin
            }
            try (BufferedReader del = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String linea;
                while ((linea = del.readLine()) != null) {
                    System.out.println("   " + linea);
                }
            }
            int codigo = p.waitFor();
            int quedan = activas.decrementAndGet();
            System.out.println(foto + " TERMINA   (codigo " + codigo + ", quedan activas: " + quedan + ")");
        } catch (IOException e) {
            activas.decrementAndGet();
            System.out.println(foto + " ERROR: " + e.getMessage());
        } catch (InterruptedException e) {
            activas.decrementAndGet();
            Thread.currentThread().interrupt();
        } finally {
            plazas.release();                                 // libera el permiso SIEMPRE
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--conversor")) {
            modoConversor();
            return;
        }
        int fotos = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        int k = args.length > 1 ? Integer.parseInt(args[1]) : 2;
        plazas = new Semaphore(k);
        System.out.println(fotos + " fotos, un hilo por foto, K = " + k + " conversiones a la vez\n");

        Thread[] hilos = new Thread[fotos];
        for (int i = 0; i < fotos; i++) {
            String foto = "foto" + (i + 1) + ".jpg";
            hilos[i] = new Thread(() -> convertir(foto));
            hilos[i].start();
        }
        for (Thread h : hilos) h.join();

        System.out.println("\nMaximo de conversiones a la vez: " + maximo.get() + " (K = " + k + ")");
    }
}
