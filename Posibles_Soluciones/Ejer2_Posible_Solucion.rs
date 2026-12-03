// ============================================================================
// PROBLEMA 2: EL CONTADOR DE FOTOS NO CUADRA (CONDICION DE CARRERA)
// ----------------------------------------------------------------------------
// EL PROBLEMA: CONTADOR++ PARECE UNA SOLA OPERACION, PERO SON TRES:
//     1) LEER    2) SUMAR    3) ESCRIBIR
// SI DOS HILOS LEEN UN 5 A LA VEZ, LOS DOS ESCRIBEN 6 Y SE PIERDE UNA FOTO.
//
// LA SOLUCION: EL DATO VA DENTRO DE UN CERROJO (MUTEX), ASI SOLO UN HILO
// PUEDE TOCARLO A LA VEZ.
// ============================================================================

// IMPORTS
use std::sync::{Arc, Mutex};
use std::thread;

fn main() {

    // PASO 1 Y 2: EL CONTADOR EMPIEZA EN 0.
    //   MUTEX::NEW(0) -> METE EL NUMERO DENTRO DE UN CERROJO
    //   ARC::NEW(...) -> PERMITE QUE VARIOS HILOS SEAN DUEÑOS DEL MISMO DATO
    let fotos = Arc::new(Mutex::new(0));

    // LISTA DONDE GUARDAMOS LOS HILOS PARA PODER ESPERARLOS DESPUES
    let mut hilos = Vec::new();

    // PASO 3: SE CREAN 3 HILOS (N = 3 EN LA FICHA A)
    for _ in 0..3 {
        // NUEVA REFERENCIA AL MISMO CONTADOR (NO SE COPIA EL NUMERO)
        let f = Arc::clone(&fotos);

        // THREAD::SPAWN CREA EL HILO Y LO ARRANCA.
        // "MOVE" HACE QUE EL HILO SE QUEDE CON LA PROPIEDAD DE F.
        hilos.push(thread::spawn(move || {
            // CADA HILO SUMA 500.000 VECES (M EN LA FICHA A)
            for _ in 0..500_000 {
                //   F.LOCK()  -> COGE EL CERROJO; SI OTRO LO TIENE, ESPERA
                //   .UNWRAP() -> SI EL CERROJO QUEDO DAÑADO PORQUE OTRO HILO FALLO TENIENDOLO, DETIENE EL PROGRAMA
                //   SUMA +1 SOBRE EL VALOR PROTEJIDO Y EL CERROJO SE SUELTA
                *f.lock().unwrap() += 1;
            }
        }));
    }
    // PASO 6: JOIN() HACE QUE EL HILO PRINCIPAL ESPERE A QUE ACABEN LOS 3.
    for h in hilos {
        h.join().unwrap();
    }

    // 3 HILOS X 500.000 = 1.500.000. NO SE PIERDE NINGUN INCREMENTO.
    println!("Fotos contadas: {}", *fotos.lock().unwrap());
}
