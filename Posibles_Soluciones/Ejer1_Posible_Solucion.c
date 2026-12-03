/* ============================================================================
   PROBLEMA 1: UN PROGRAMA EXTERNO POR CADA FOTO
   ----------------------------------------------------------------------------
   EL PROBLEMA: PIXELLOTE LANZA UN CONVERSOR POR CADA FOTO, PERO NO CONTROLA
   QUE PASA CON EL: SI TERMINA, SI FALLA O SI SE QUEDA COLGADO.

   LA SOLUCION: HACERSE CARGO DE CADA PROCESO -> CREARLO, ESPERARLO Y
   COMPROBAR SU RESULTADO.

   ============================================================================ */

   
//IMPORTS
#include <stdio.h>    
#include <unistd.h>    
#include <sys/wait.h>  

int main(void) {
    
    /* PASO 1: AL ARRANCAR HAY UN SOLO PROCESO (EL PADRE).

       PASO 2: FORK() LO DUPLICA. DESDE AQUI HAY DOS PROCESOS QUE CONTINUAN
       DESDE ESTA MISMA LINEA, CADA UNO CON SU PROPIA COPIA DE LA MEMORIA. */

    pid_t pid = fork();

    if (pid == 0) {                   
        /* PASO 4: EXECLP SUSTITUYE EL PROGRAMA DEL HIJO POR OTRO. AQUI "ECHO"
           HACE DE CONVERSOR DE FOTOS. EL PROCESO CONSERVA SU PID.
           ARGUMENTOS:
               "ECHO"                  PROGRAMA A BUSCAR EN EL PATH
               "ECHO"                  ARGV[0], EL NOMBRE DEL PROGRAMA
               "FOTO1.JPG CONVERTIDA"  EL TEXTO QUE VA A ESCRIBIR
               NULL                    MARCA EL FINAL DE LOS ARGUMENTOS   */
        execlp("echo", "echo", "foto1.jpg convertida", (char *) NULL);

        /* DE "ORDEN NO ENCONTRADA". */
        return 127;
    }

    /* A PARTIR DE AQUI SOLO SIGUE EL PADRE */

    int estado;                       

    /* PASO 5: EL PADRE SE BLOQUEA HASTA QUE EL HIJO TERMINA Y RECOGE SU ESTADO.
       SIRVE PARA DOS COSAS:
         - SABER SI LA CONVERSION FUE BIEN O MAL
         - QUE EL HIJO NO QUEDE ZOMBI */
    waitpid(pid, &estado, 0);

    /* PASO 6: WEXITSTATUS SACA DE "ESTADO" EL CODIGO DE SALIDA DEL HIJO.*/
    printf("El hijo termino con codigo %d\n", WEXITSTATUS(estado));

    return 0;                         
}
