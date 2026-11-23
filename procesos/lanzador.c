#include <stdio.h>
#include <stdlib.h>
#include <unistd.h>     /* fork, execvp, getpid */
#include <sys/wait.h>   /* waitpid, WEXITSTATUS */

/* PixelLote (problema 1): cada conversion es un proceso nuevo.
   fork() crea el hijo, execvp() lo convierte en otro programa y
   waitpid() recoge su codigo de salida. */

int fotos = 10;   /* variable para demostrar que el hijo trabaja con una COPIA */

/* Lanza 'orden' en un hijo, espera y devuelve su codigo de salida */
int lanzar(char *orden[]) {
    printf("\n== %s ==\n", orden[0]);
    fflush(stdout);                  /* vaciar el buffer ANTES del fork: si no, se duplica */

    pid_t pid = fork();
    if (pid == -1) {
        perror("fork");
        return -1;
    }
    if (pid == 0) {
        /* HIJO: fork() le devuelve 0 */
        fotos++;                                   /* cambia SU copia */
        printf("[hijo  %d] fotos = %d (mi copia)\n", getpid(), fotos);
        fflush(stdout);
        execvp(orden[0], orden);                   /* se convierte en otro programa */
        perror(orden[0]);                          /* solo llega aqui si exec falla */
        exit(127);                                 /* mismo codigo que usa la shell */
    }

    /* PADRE: fork() le devuelve el PID del hijo */
    printf("[padre %d] el hijo %d ejecuta %s\n", getpid(), pid, orden[0]);
    fflush(stdout);
    int status;
    waitpid(pid, &status, 0);                      /* espera al hijo */
    printf("[padre %d] fotos = %d (la mia no ha cambiado)\n", getpid(), fotos);
    return WIFEXITED(status) ? WEXITSTATUS(status) : -1;
}

int main(void) {
    char *convertir[] = {"echo", "convirtiendo foto1.jpg", NULL};
    char *inventada[] = {"orden_inventada", NULL};

    printf("Antes de lanzar nada: fotos = %d\n", fotos);
    printf("-> codigo de salida %d\n", lanzar(convertir));   /* 0: todo bien */
    printf("-> codigo de salida %d\n", lanzar(inventada));   /* 127: orden no encontrada */
    return 0;
}
