// PixelLote (problema 2) en Rust, ficha A: 3 hilos x 500.000 vueltas.
// La carrera no compila; la version correcta mete el dato DENTRO de un cerrojo.
// Dos arreglos, como en Java: Mutex (como synchronized) y atomico (como AtomicInteger).
use std::sync::atomic::{AtomicU64, Ordering};
use std::sync::{Arc, Mutex};
use std::thread;

const HILOS: u64 = 3;
const VUELTAS: u64 = 500_000;

fn main() {
    // Arreglo 1: Arc (el dato se comparte entre hilos) + Mutex (cerrojo).
    // El contador esta DENTRO del Mutex: sin lock() no se puede tocar.
    let contador = Arc::new(Mutex::new(0u64));
    let mut hilos = Vec::new();
    for _ in 0..HILOS {
        let c = Arc::clone(&contador);      // cada hilo recibe una referencia al mismo dato
        hilos.push(thread::spawn(move || {
            for _ in 0..VUELTAS {
                let mut valor = c.lock().unwrap();
                *valor += 1;
            }                               // el cerrojo se suelta solo al salir del ambito
        }));
    }
    for h in hilos {
        h.join().unwrap();
    }

    // Arreglo 2: tipo atomico (la suma es una sola operacion indivisible)
    let atomico = Arc::new(AtomicU64::new(0));
    let mut hilos = Vec::new();
    for _ in 0..HILOS {
        let a = Arc::clone(&atomico);
        hilos.push(thread::spawn(move || {
            for _ in 0..VUELTAS {
                a.fetch_add(1, Ordering::SeqCst);
            }
        }));
    }
    for h in hilos {
        h.join().unwrap();
    }

    println!("Esperado:  {}", HILOS * VUELTAS);
    println!("Mutex:     {}", *contador.lock().unwrap());
    println!("Atomico:   {}", atomico.load(Ordering::SeqCst));
}
