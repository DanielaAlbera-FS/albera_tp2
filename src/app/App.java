package app;

import modelo.Paquete;
import modelo.Envio;
import modelo.EnvioEstandar;
import modelo.EnvioExpress;
import modelo.EnvioInternacional;
import modelo.Movimiento;
import modelo.Cliente;
import modelo.Sucursal;
import modelo.RegistroCentral;
import java.util.ArrayList;
import java.util.NoSuchElementException;

public class App {
    public static void main(String[] args) {

        RegistroCentral registro = new RegistroCentral(); // unica instancia del registro en todo el sistema

        // ---------- Parte 1: registro central ----------
        Cliente daniela = new Cliente(30111222, "Daniela", "Albera", "daniela@mail.com");
        registro.registrarCliente(daniela);
        registro.registrarCliente(new Cliente(28555666, "Maria", "Lopez", "maria@mail.com"));
        registro.registrarCliente(new Cliente(35999888, "Carlos", "Ruiz", "carlos@mail.com"));

        registro.registrarSucursal(new Sucursal(1, "Viedma"));
        registro.registrarSucursal(new Sucursal(2, "Bahia Blanca"));

        Envio envioDeDaniela = new EnvioEstandar(1001, new Paquete[]{
            new Paquete("PKG001", 2.5, "Daniela Albera", "Av. Roca 506")
        });
        daniela.registrarEnvio(envioDeDaniela);
        registro.registrarEnvio(envioDeDaniela);
        registro.registrarEnvio(new EnvioExpress(1002, new Paquete[]{
            new Paquete("PKG002", 3.0, "Maria Lopez", "Av. San Martin 456")
        }));
        registro.registrarEnvio(new EnvioInternacional(1003, new Paquete[]{
            new Paquete("PKG003", 4.0, "Carlos Ruiz", "Av. Belgrano 789")
        }));
        registro.registrarEnvio(new EnvioEstandar(1004, new Paquete[]{
            new Paquete("PKG004", 1.5, "Maria Lopez", "Av. San Martin 456")
        }));

        System.out.println("Clientes registrados:");
        for (Cliente cliente : registro.listarClientes()) {
            System.out.println("  " + cliente);
        }

        // ---------- Parte 2: HashMap de envios ----------
        System.out.println("\nBusqueda del envio 1002: " + registro.buscarEnvio(1002));

        try { // registrar dos veces el mismo codigo
            registro.registrarEnvio(new EnvioEstandar(1002, new Paquete[]{
                new Paquete("PKG099", 1.0, "Otro Cliente", "Calle Falsa 123")
            }));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // buscar un codigo que no existe
            registro.buscarEnvio(9999);
        } catch (NoSuchElementException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // registrar dos veces el mismo codigo de sucursal
            registro.registrarSucursal(new Sucursal(1, "Carmen de Patagones"));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- Parte 3: cola de despacho ----------
        Sucursal viedma = registro.buscarSucursal(1);
        Sucursal bahiaBlanca = registro.buscarSucursal(2);

        viedma.recibirEnvio(registro.buscarEnvio(1001)); // llegan en este orden: 1001, 1002, 1003, 1004
        viedma.recibirEnvio(registro.buscarEnvio(1002));
        viedma.recibirEnvio(registro.buscarEnvio(1003));
        viedma.recibirEnvio(registro.buscarEnvio(1004));

        System.out.println("\nCamion con capacidad 3 sale de Viedma:");
        mostrarDespachados(viedma.despachar(3));

        System.out.println("Segundo camion con capacidad 3 sale de Viedma:");
        mostrarDespachados(viedma.despachar(3)); // queda uno solo: sale ese

        try { // la cola ya esta vacia
            viedma.despachar(3);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // cantidad invalida
            viedma.despachar(0);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- Recorrido completo del envio de Daniela ----------
        // Busca el envio en el registro y lo usa: como es el mismo objeto, no hace falta volver a guardarlo.
        Envio envio1001 = registro.buscarEnvio(1001);
        bahiaBlanca.recibirEnvio(envio1001);
        bahiaBlanca.despachar(1);
        bahiaBlanca.entregarEnvio(envio1001);

        System.out.println("\nHistorial del envio 1001:");
        for (Movimiento movimiento : registro.buscarEnvio(1001).obtenerHistorial()) {
            System.out.println("  " + movimiento);
        }

        System.out.println("Sucursales recorridas:");
        for (Sucursal sucursal : envio1001.obtenerSucursalesRecorridas()) {
            System.out.println("  " + sucursal);
        }

        System.out.println("Ultimo movimiento: " + envio1001.obtenerUltimoMovimiento());

        // ---------- Parte 4.a: busqueda secuencial ----------
        System.out.println("\nBusqueda del DNI 28555666: " + registro.buscarClienteSecuencial(28555666));

        try { // DNI que no esta registrado
            registro.buscarClienteSecuencial(11111111);
        } catch (NoSuchElementException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // registrar dos veces el mismo DNI
            registro.registrarCliente(new Cliente(30111222, "Daniela", "Albera", "otro@mail.com"));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        // ---------- Casos invalidos del TP 2.1 que siguen vigentes ----------
        System.out.println("\nCasos invalidos:");

        Envio envioNuevo = new EnvioExpress(1005, new Paquete[]{
            new Paquete("PKG005", 2.0, "Carlos Ruiz", "Av. Belgrano 789")
        });
        registro.registrarEnvio(envioNuevo);

        try { // entregar un envio que no fue despachado
            bahiaBlanca.entregarEnvio(envioNuevo);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // recibir un envio que ya fue entregado
            viedma.recibirEnvio(envio1001);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // registrar un envio sin paquetes
            new EnvioEstandar(1006, new Paquete[]{});
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }

        try { // recibir un envio que esta en otra etapa (ya esta en una sucursal)
            viedma.recibirEnvio(envioNuevo);
            bahiaBlanca.recibirEnvio(envioNuevo);
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Muestra los envios que salieron en un despacho. Mostrar es tarea de App, no del modelo.
    private static void mostrarDespachados(ArrayList<Envio> despachados) {
        for (Envio envio : despachados) {
            System.out.println("  " + envio);
        }
    }
}
