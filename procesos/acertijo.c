#include <stdio.h>
#include <unistd.h>     /* fork, getpid, getppid */
#include <sys/wait.h>   /* wait */

/* Acertijo de fork() de la ficha A:
       fork(); if (fork() == 0) fork();
   Cada fork() duplica los procesos que existen en ese momento.
   Cada linea impresa es un proceso: contando lineas contamos procesos. */
int main(void) {
    fork();                         /* 1 -> 2 procesos */
    if (fork() == 0) {              /* 2 -> 4 procesos; solo los 2 HIJOS reciben 0 */
        fork();                     /* esos 2 crean uno mas cada uno: 6 procesos */
    }
    printf("Soy el PID %d, hijo de %d\n", getpid(), getppid());

    /* cada proceso espera a sus hijos antes de terminar (asi no quedan huerfanos) */
    while (wait(NULL) > 0) {
    }
    return 0;
}
