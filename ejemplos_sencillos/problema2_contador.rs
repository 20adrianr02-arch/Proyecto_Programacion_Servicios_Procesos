// Problema 2: el contador no cuadra. El dato va DENTRO de un cerrojo (Mutex).
use std::sync::{Arc, Mutex};
use std::thread;

fn main() {
    let fotos = Arc::new(Mutex::new(0));
    let mut hilos = Vec::new();

    for _ in 0..3 {
        let f = Arc::clone(&fotos);
        hilos.push(thread::spawn(move || {
            for _ in 0..500_000 {
                *f.lock().unwrap() += 1; // un hilo cada vez
            }
        }));
    }
    for h in hilos {
        h.join().unwrap();
    }
    println!("Fotos contadas: {}", *fotos.lock().unwrap());
}
