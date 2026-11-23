// PixelLote (problema 2) en Rust, ficha A: 3 hilos suman 1 al mismo contador 500.000 veces.
// Este programa NO compila, y es a proposito: es la misma condicion de carrera de
// Carrera.java, pero Rust la detecta ANTES de ejecutar nada.
use std::thread;

fn main() {
    let mut contador = 0;

    thread::scope(|s| {
        for _ in 0..3 {
            s.spawn(|| {
                for _ in 0..500_000 {
                    contador += 1; // tres hilos modificando lo mismo sin proteccion
                }
            });
        }
    });

    println!("contador = {}", contador);
}
