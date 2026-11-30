#include <stdio.h>
#include <unistd.h>     /* fork, execlp */
#include <sys/wait.h>   /* waitpid */

/* Problema 1: que hace el sistema cuando lanzamos un programa por foto */
int main(void) {
    pid_t pid = fork();                 /* se crea un proceso hijo */
    if (pid == 0) {                     /* HIJO: se convierte en otro programa */
        execlp("echo", "echo", "foto1.jpg convertida", (char *) NULL);
        return 127;                     /* solo llega aqui si exec falla */
    }
    int estado;
    waitpid(pid, &estado, 0);           /* PADRE: espera al hijo */
    printf("El hijo termino con codigo %d\n", WEXITSTATUS(estado));
    return 0;
}
