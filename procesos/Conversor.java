import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/* El "conversor" de PixelLote: un programa nuestro que hace de conversor.
   Lee nombres de foto por su ENTRADA estandar (una por linea), escribe el
   resultado por su SALIDA estandar y los errores por la de ERROR.
   Codigo de salida: 0 si todo bien, 1 si alguna foto no era .jpg */
public class Conversor {
    public static void main(String[] args) throws IOException {
        BufferedReader entrada = new BufferedReader(new InputStreamReader(System.in));
        int fallos = 0;
        String foto;
        while ((foto = entrada.readLine()) != null) {   // termina cuando el padre cierra la entrada
            if (foto.endsWith(".jpg")) {
                System.out.println(foto + " -> " + foto.replace(".jpg", ".webp"));
            } else {
                System.err.println("formato no soportado: " + foto);
                fallos++;
            }
        }
        System.exit(fallos == 0 ? 0 : 1);
    }
}
