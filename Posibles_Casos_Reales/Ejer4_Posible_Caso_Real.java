import java.awt.GridLayout;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/* ============================================================================
   CASO REAL 4: UNA VENTANA QUE NO SE CONGELA (SWINGWORKER)
   ----------------------------------------------------------------------------
   EN UNA VENTANA REAL NO BASTA CON "OTRO HILO": EL USUARIO QUIERE VER EL
   PROGRESO. SWING TRAE SWINGWORKER, QUE SEPARA EL TRABAJO DEL HILO DE LA
   INTERFAZ (EDT).

   QUE SE HACE:
     - DOINBACKGROUND() CONVIERTE EN UN HILO APARTE
     - PUBLISH() ENVIA EL AVANCE
     - PROCESS() Y DONE() SE EJECUTAN EN EL EDT Y ACTUALIZAN LA VENTANA

   COMPILAR Y EJECUTAR:
       javac -encoding UTF-8 -Xlint:all Ejer4_Posible_Caso_Real.java && java Ejer4_Posible_Caso_Real

   NOTA: SE ABRE UNA VENTANA CON UNA BARRA DE PROGRESO. LA CONVERSION ES
   SIMULADA. LA CLASE, LA VENTANA, LA LISTA DE FOTOS Y CONVERTIR() SE HAN
   AÑADIDO AL ESQUEMA DEL PDF.
   ============================================================================ */
public class Ejer4_Posible_Caso_Real {

    // CONVERSION SIMULADA DE UNA FOTO
    static void convertir(String foto) {
        try {
            Thread.sleep(500);                      // LO QUE TARDA LA CONVERSION
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // CREA LA VENTANA Y ARRANCA EL TRABAJO. SE LLAMA DESDE EL EDT.
    static void crearVentana() {
        String[] fotos = { "1.jpg", "2.jpg", "3.jpg", "4.jpg", "5.jpg",
                           "6.jpg", "7.jpg", "8.jpg", "9.jpg", "10.jpg" };

        // VENTANA CON UN TEXTO Y UNA BARRA DE 0 A TOTAL DE FOTOS
        JFrame ventana = new JFrame("PixelLote");
        JLabel estado = new JLabel("Convirtiendo...", JLabel.CENTER);
        JProgressBar barra = new JProgressBar(0, fotos.length);
        ventana.setLayout(new GridLayout(2, 1));
        ventana.add(estado);
        ventana.add(barra);
        ventana.setSize(320, 120);
        ventana.setLocationRelativeTo(null);        // CENTRADA EN LA PANTALLA
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setVisible(true);

        // <RESULTADO FINAL, DATO DE AVANCE>
        new SwingWorker<Integer, Integer>() {
            @Override
            protected Integer doInBackground() {    // HILO APARTE
                int hechas = 0;
                for (String foto : fotos) {
                    convertir(foto);
                    publish(++hechas);              // ENVIA EL AVANCE
                }
                return hechas;
            }

            @Override
            protected void process(List<Integer> avance) {   // EN EL EDT
                // PUEDEN LLEGAR VARIOS AVANCES JUNTOS: SE USA EL ULTIMO
                barra.setValue(avance.get(avance.size() - 1));
            }

            @Override
            protected void done() {                          // EN EL EDT
                estado.setText("Terminado");
            }
        }.execute();                                // ARRANCA EL TRABAJO
    }

    public static void main(String[] args) {
        // LA INTERFAZ SE CREA SIEMPRE EN EL EDT
        SwingUtilities.invokeLater(Ejer4_Posible_Caso_Real::crearVentana);
    }
}
