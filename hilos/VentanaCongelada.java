import java.awt.FlowLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/* PixelLote (problema 4): la ventana se congela mientras convierte.
   La interfaz tiene UN solo hilo. Si el boton hace el trabajo largo dentro de su
   manejador, ese hilo no puede repintar: el reloj se para.
   Prueba: pulsa los dos botones y mira si el reloj sigue avanzando. */
public class VentanaCongelada {

    static void convertirFotos() {                // simula una conversion lenta de 5 s
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {         // la interfaz se crea en SU hilo
            JFrame ventana = new JFrame("PixelLote - hilo de la interfaz");
            JLabel reloj = new JLabel();
            JLabel estado = new JLabel("Listo");
            JButton mal = new JButton("Convertir en el hilo de la interfaz (MAL)");
            JButton bien = new JButton("Convertir en otro hilo (BIEN)");

            // El reloj se refresca cada 100 ms... si el hilo de la interfaz esta libre
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm:ss.S");
            new Timer(100, e -> reloj.setText(LocalTime.now().format(formato))).start();

            mal.addActionListener(e -> {
                estado.setText("Convirtiendo (MAL)...");
                convertirFotos();                  // bloquea el hilo de la interfaz: ventana congelada
                estado.setText("Terminado (la ventana estuvo congelada)");
            });

            bien.addActionListener(e -> {
                estado.setText("Convirtiendo (BIEN)...");
                new Thread(() -> {                 // el trabajo va a OTRO hilo
                    convertirFotos();
                    // solo el hilo de la interfaz puede tocar la interfaz
                    SwingUtilities.invokeLater(() -> estado.setText("Terminado sin congelar"));
                }).start();
            });

            ventana.setLayout(new FlowLayout());
            ventana.add(reloj);
            ventana.add(mal);
            ventana.add(bien);
            ventana.add(estado);
            ventana.setSize(400, 170);
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setVisible(true);
        });
    }
}
