package modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;
import java.util.Objects;

// Guarda los clientes, las sucursales y los envios del sistema y los encuentra cuando se necesitan.
// Solo registra, busca y lista: las acciones del negocio (recibir, despachar, entregar) siguen en Envio y Sucursal.
// Existe una sola instancia, que se crea en el main.
public class RegistroCentral {

    private ArrayList<Cliente> clientes;              // lista: se busca recorriendola (busqueda secuencial)
    private HashMap<Integer, Sucursal> sucursales;    // clave: codigo de la sucursal
    private HashMap<Integer, Envio> envios;           // clave: codigo de seguimiento

    public RegistroCentral() {
        this.clientes = new ArrayList<>();
        this.sucursales = new HashMap<>();
        this.envios = new HashMap<>();
    }

    // ---------- Clientes ----------

    public void registrarCliente(Cliente cliente) {
        Objects.requireNonNull(cliente, "El cliente a registrar no puede ser nulo.");
        for (Cliente registrado : clientes) {
            if (registrado.tieneMismoDniQue(cliente)) { // no se registra dos veces el mismo DNI
                throw new IllegalArgumentException("Ya hay un cliente registrado con ese DNI: " + registrado + ".");
            }
        }
        this.clientes.add(cliente);
    }

    public ArrayList<Cliente> listarClientes() {
        return new ArrayList<>(this.clientes); // copia: desde afuera no se puede modificar la lista original
    }

    // Recorre la lista desde el principio hasta encontrar el cliente con ese DNI.
    public Cliente buscarClienteSecuencial(int dni) {
        for (Cliente cliente : clientes) {
            if (cliente.tieneDni(dni)) { // le pregunta al cliente, no le saca el DNI
                return cliente;
            }
        }
        throw new NoSuchElementException("No existe un cliente con DNI " + dni + ".");
    }

    // ---------- Sucursales ----------

    public void registrarSucursal(Sucursal sucursal) {
        Objects.requireNonNull(sucursal, "La sucursal a registrar no puede ser nula.");
        int codigo = sucursal.getCodigo();
        if (sucursales.containsKey(codigo)) { // put reemplazaria la anterior sin avisar
            throw new IllegalArgumentException("Ya existe una sucursal con codigo " + codigo + ".");
        }
        this.sucursales.put(codigo, sucursal);
    }

    public Sucursal buscarSucursal(int codigo) {
        Sucursal sucursal = sucursales.get(codigo); // acceso directo por la clave
        if (sucursal == null) {                     // get devuelve null si la clave no existe
            throw new NoSuchElementException("No existe una sucursal con codigo " + codigo + ".");
        }
        return sucursal;
    }

    // ---------- Envios ----------

    public void registrarEnvio(Envio envio) {
        Objects.requireNonNull(envio, "El envio a registrar no puede ser nulo.");
        int codigo = envio.getCodigo();
        if (envios.containsKey(codigo)) { // put reemplazaria el anterior sin avisar
            throw new IllegalArgumentException("Ya existe un envio con codigo " + codigo + ".");
        }
        this.envios.put(codigo, envio);
    }

    public Envio buscarEnvio(int codigo) {
        Envio envio = envios.get(codigo); // acceso directo por la clave, sin recorrer
        if (envio == null) {
            throw new NoSuchElementException("No existe un envio con codigo " + codigo + ".");
        }
        return envio; // es el mismo objeto guardado, no una copia
    }
}
