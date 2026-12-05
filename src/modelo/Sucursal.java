package modelo;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Sucursal {

    private int codigo;
    private String ciudad;
    private Queue<Envio> pendientesDeDespacho; // cola: el primero que llega es el primero que sale

    public Sucursal(int codigo, String ciudad) {
        this.codigo = codigo;
        this.ciudad = ciudad;
        this.pendientesDeDespacho = new LinkedList<>();
    }

    public void recibirEnvio(Envio envio) {
        envio.recibir(this);                   // el envio valida y registra el movimiento; si falla, lanza excepcion
        this.pendientesDeDespacho.offer(envio); // si se recibio bien, entra al final de la cola
    }

    // El camion tiene capacidad limitada: salen como maximo "cantidad" envios, en orden de llegada.
    public ArrayList<Envio> despachar(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a despachar debe ser mayor a cero.");
        }
        if (pendientesDeDespacho.isEmpty()) {
            throw new IllegalStateException("La " + this + " no tiene envios pendientes de despacho.");
        }
        ArrayList<Envio> despachados = new ArrayList<>();
        while (despachados.size() < cantidad && !pendientesDeDespacho.isEmpty()) { // hasta la capacidad o hasta vaciar la cola
            Envio envio = pendientesDeDespacho.peek(); // mira el primero sin sacarlo
            envio.despachar(this);                     // la accion la hace el envio
            pendientesDeDespacho.poll();               // recien ahora lo saca: si despachar fallara, no se pierde
            despachados.add(envio);
        }
        return despachados; // devuelve los que salieron; App decide como mostrarlos
    }

    public void entregarEnvio(Envio envio) {
        envio.entregar(this);
    }

    public int getCodigo() { // lo necesita RegistroCentral como clave del HashMap
        return this.codigo;
    }

    public String toString() {
        return "Sucursal " + this.ciudad;
    }
}
